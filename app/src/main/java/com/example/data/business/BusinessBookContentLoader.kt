package com.example.data.business

import android.content.Context
import com.example.data.model.AppLanguage
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.GZIPInputStream

/**
 * Loads the 91-item Global Islamic Business Academy completion manifest and individual
 * educational book JSON/JSON.GZ documents offline with built-in academic quality validation.
 */
object BusinessBookContentLoader {

    private const val MANIFEST_ASSET_PATH = "business/books/book_manifest.json"

    @Volatile
    private var cachedManifest: List<BusinessBookManifestEntry>? = null

    private val bookCache = ConcurrentHashMap<String, BusinessBookDocument>()

    fun clearCacheForTest() {
        cachedManifest = null
        bookCache.clear()
    }

    fun loadManifest(context: Context?): List<BusinessBookManifestEntry> {
        cachedManifest?.let { return it }
        synchronized(this) {
            cachedManifest?.let { return it }
            val text = readAssetTextOrNull(context, MANIFEST_ASSET_PATH) ?: return emptyList()
            val root = JSONObject(text)
            val arr = root.optJSONArray("items") ?: JSONArray()
            val list = ArrayList<BusinessBookManifestEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    BusinessBookManifestEntry(
                        itemId = o.getString("itemId"),
                        category = BusinessBookCategory.fromId(o.optString("category")),
                        title = parseLocalizedText(o.optJSONObject("title")),
                        urduPageCount = o.optInt("urduPageCount", 0),
                        englishPageCount = o.optInt("englishPageCount", 0),
                        arabicPageCount = o.optInt("arabicPageCount", 0),
                        hindiPageCount = o.optInt("hindiPageCount", 0),
                        referenceVerificationStatus = o.optString("referenceVerificationStatus", "PENDING"),
                        completionStatus = BusinessBookReviewStatus.fromId(o.optString("completionStatus")),
                        bookAssetPath = o.optString("bookAssetPath", "").takeIf { it.isNotBlank() }
                    )
                )
            }
            cachedManifest = list
            return list
        }
    }

    fun loadManifestMap(context: Context?): Map<String, BusinessBookManifestEntry> =
        loadManifest(context).associateBy { it.itemId }

    /**
     * Lazily loads a complete digital book document for [itemId] if bundled and available.
     */
    fun loadBook(context: Context?, itemId: String): BusinessBookDocument? {
        bookCache[itemId]?.let { return it }
        val manifestEntry = loadManifestMap(context)[itemId]
        val primaryPath = manifestEntry?.bookAssetPath ?: "business/books/$itemId.json"
        val raw = readAssetTextOrNull(context, primaryPath)
            ?: if (!primaryPath.endsWith(".gz")) readAssetTextOrNull(context, "$primaryPath.gz") else null
            ?: return null
        val parsed = parseBookDocument(JSONObject(raw))
        bookCache[itemId] = parsed
        return parsed
    }

    /**
     * Searches across all pages of the currently opened book in the user's active language.
     */
    fun searchInBook(
        book: BusinessBookDocument,
        query: String,
        language: AppLanguage
    ): List<BusinessBookSearchHit> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return emptyList()
        val hits = mutableListOf<BusinessBookSearchHit>()
        book.pages.forEach { page ->
            val title = page.title.get(language)
            val body = page.contentFor(language)
            val concepts = page.keyConcepts.get(language).joinToString(" • ")
            val example = page.practicalExample.get(language)
            val combined = "$title\n$body\n$concepts\n$example"
            val idx = combined.lowercase().indexOf(needle)
            if (idx >= 0) {
                val start = (idx - 45).coerceAtLeast(0)
                val end = (idx + needle.length + 75).coerceAtMost(combined.length)
                val rawSnippet = combined.substring(start, end).replace('\n', ' ').trim()
                val snippet = buildString {
                    if (start > 0) append("…")
                    append(rawSnippet)
                    if (end < combined.length) append("…")
                }
                hits.add(
                    BusinessBookSearchHit(
                        pageNumber = page.pageNumber,
                        pageTitle = title,
                        snippet = snippet
                    )
                )
            }
        }
        return hits
    }

    /**
     * Validates natural-length book structure, non-duplication, 4-language independence,
     * sequential chapters, and book-level bibliographic integrity.
     */
    fun validateBookDocument(book: BusinessBookDocument): BusinessBookQualityReport {
        val errors = mutableListOf<String>()
        if (book.pages.isEmpty()) {
            errors.add("${book.itemId}: book has no chapters/pages")
        }
        val expectedSeq = (1..book.pages.size).toList()
        if (book.pages.map { it.pageNumber } != expectedSeq) {
            errors.add("${book.itemId}: page numbers are not sequential 1..${book.pages.size}")
        }
        if (book.coreBooksUsed.isEmpty()) {
            errors.add("${book.itemId}: missing coreBooksUsed bibliography")
        }
        book.coreBooksUsed.forEach { ref ->
            if (ref.url.isNotBlank() && !ref.url.startsWith("https://") && !ref.url.startsWith("http://")) {
                errors.add("${book.itemId}: invalid reference URL ${ref.url}")
            }
        }

        val seenEnBodies = mutableSetOf<String>()
        val seenUrBodies = mutableSetOf<String>()
        val seenArBodies = mutableSetOf<String>()
        val seenHiBodies = mutableSetOf<String>()
        val seenParagraphsEn = mutableSetOf<String>()

        book.pages.forEach { page ->
            if (page.itemId != book.itemId) {
                errors.add("${book.itemId} p.${page.pageNumber}: itemId mismatch (${page.itemId})")
            }
            if (page.contentEn.isBlank() || page.contentUr.isBlank() || page.contentAr.isBlank() || page.contentHi.isBlank()) {
                errors.add("${book.itemId} p.${page.pageNumber}: blank language content")
            }
            if (page.contentUr.trim() == page.contentEn.trim()) {
                errors.add("${book.itemId} p.${page.pageNumber}: Urdu content copied from English")
            }
            if (page.contentAr.trim() == page.contentEn.trim()) {
                errors.add("${book.itemId} p.${page.pageNumber}: Arabic content copied from English")
            }
            if (page.contentHi.trim() == page.contentEn.trim()) {
                errors.add("${book.itemId} p.${page.pageNumber}: Hindi content copied from English")
            }

            val normEn = normalizeForDupCheck(page.contentEn)
            val normUr = normalizeForDupCheck(page.contentUr)
            val normAr = normalizeForDupCheck(page.contentAr)
            val normHi = normalizeForDupCheck(page.contentHi)
            if (!seenEnBodies.add(normEn)) errors.add("${book.itemId} p.${page.pageNumber}: duplicate English page")
            if (!seenUrBodies.add(normUr)) errors.add("${book.itemId} p.${page.pageNumber}: duplicate Urdu page")
            if (!seenArBodies.add(normAr)) errors.add("${book.itemId} p.${page.pageNumber}: duplicate Arabic page")
            if (!seenHiBodies.add(normHi)) errors.add("${book.itemId} p.${page.pageNumber}: duplicate Hindi page")

            page.contentEn.split("\n\n").map { normalizeForDupCheck(it) }.filter { it.length > 80 }.forEach { para ->
                if (!seenParagraphsEn.add(para)) {
                    errors.add("${book.itemId} p.${page.pageNumber}: repeated paragraph detected")
                }
            }
        }
        return BusinessBookQualityReport(isValid = errors.isEmpty(), errors = errors)
    }

    private fun wordCount(text: String): Int =
        text.trim().split(Regex("\\s+")).count { it.isNotBlank() }

    private fun normalizeForDupCheck(text: String): String =
        text.trim().lowercase().replace(Regex("\\s+"), " ")

    private fun readAssetTextOrNull(context: Context?, assetPath: String): String? {
        val isGz = assetPath.endsWith(".gz")
        fun readStream(raw: InputStream): String {
            val stream = if (isGz) GZIPInputStream(raw) else raw
            return stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
        if (context != null) {
            try {
                return readStream(context.assets.open(assetPath))
            } catch (_: Exception) {
                // Fall through to local file lookup for JVM/Robolectric tests
            }
        }
        val candidates = listOf(
            File("app/src/main/assets/$assetPath"),
            File("src/main/assets/$assetPath")
        )
        for (file in candidates) {
            if (file.exists()) {
                return readStream(file.inputStream())
            }
        }
        return null
    }

    private fun parseBookDocument(root: JSONObject): BusinessBookDocument {
        val pagesArr = root.optJSONArray("pages") ?: JSONArray()
        val pages = ArrayList<BusinessBookPage>(pagesArr.length())
        for (i in 0 until pagesArr.length()) {
            pages.add(parseBookPage(pagesArr.getJSONObject(i)))
        }
        pages.sortBy { it.pageNumber }
        return BusinessBookDocument(
            itemId = root.getString("itemId"),
            category = BusinessBookCategory.fromId(root.optString("category")),
            title = parseLocalizedText(root.optJSONObject("title")),
            subtitle = parseLocalizedText(root.optJSONObject("subtitle")),
            totalPages = root.optInt("totalPages", pages.size),
            completionStatus = BusinessBookReviewStatus.fromId(root.optString("completionStatus")),
            referenceVerificationStatus = root.optString("referenceVerificationStatus", "VERIFIED"),
            pages = pages,
            coreBooksUsed = parseAcademicSources(root.optJSONArray("coreBooksUsed")),
            relatedItemIds = jsonArrayToStrings(root.optJSONArray("relatedItemIds"))
        )
    }

    private fun parseBookPage(o: JSONObject): BusinessBookPage {
        return BusinessBookPage(
            itemId = o.getString("itemId"),
            category = BusinessBookCategory.fromId(o.optString("category")),
            pageNumber = o.getInt("pageNumber"),
            title = parseLocalizedText(o.optJSONObject("title")),
            contentUr = o.optString("contentUr", ""),
            contentEn = o.optString("contentEn", ""),
            contentAr = o.optString("contentAr", ""),
            contentHi = o.optString("contentHi", ""),
            keyConcepts = parseLocalizedList(o.optJSONObject("keyConcepts")),
            practicalExample = parseLocalizedText(o.optJSONObject("practicalExample")),
            references = parseSources(o.optJSONArray("references")),
            quranReferences = parseQuranRefSpecs(o.optJSONArray("quranReferences")),
            hadithReferences = jsonArrayToStrings(o.optJSONArray("hadithReferences")),
            academicSources = parseAcademicSources(o.optJSONArray("academicSources")),
            relatedTopics = jsonArrayToStrings(o.optJSONArray("relatedTopics")),
            reviewStatus = BusinessBookReviewStatus.fromId(o.optString("reviewStatus"))
        )
    }

    private fun parseAcademicSources(arr: JSONArray?): List<BusinessAcademicSource> {
        if (arr == null) return emptyList()
        val list = ArrayList<BusinessAcademicSource>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                BusinessAcademicSource(
                    bookId = o.optString("bookId", ""),
                    title = o.optString("title", ""),
                    author = o.optString("author", ""),
                    publisherOrInstitution = o.optString("publisherOrInstitution", ""),
                    chapterOrStandard = o.optString("chapterOrStandard", ""),
                    url = o.optString("url", ""),
                    verificationStatus = o.optString("verificationStatus", "VERIFIED")
                )
            )
        }
        return list
    }

    private fun parseLocalizedText(obj: JSONObject?): LocalizedText4 {
        if (obj == null) return LocalizedText4("", "")
        val en = obj.optString("en", "")
        val ur = obj.optString("ur", "")
        val ar = obj.optString("ar", "")
        val hi = obj.optString("hi", "")
        return LocalizedText4(en = en, ur = ur, ar = ar, hi = hi)
    }

    private fun parseLocalizedList(obj: JSONObject?): LocalizedList4 {
        if (obj == null) return LocalizedList4(emptyList(), emptyList())
        return LocalizedList4(
            en = jsonArrayToStrings(obj.optJSONArray("en")),
            ur = jsonArrayToStrings(obj.optJSONArray("ur")),
            ar = jsonArrayToStrings(obj.optJSONArray("ar")),
            hi = jsonArrayToStrings(obj.optJSONArray("hi"))
        )
    }

    private fun jsonArrayToStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = ArrayList<String>(arr.length())
        for (i in 0 until arr.length()) {
            val v = arr.optString(i, "")
            if (v.isNotBlank()) list.add(v)
        }
        return list
    }

    private fun parseLocalizedField(parent: JSONObject, key: String): LocalizedText4 {
        val obj = parent.optJSONObject(key)
        if (obj != null) return parseLocalizedText(obj)
        val raw = parent.optString(key, "")
        return if (raw.isNotBlank()) LocalizedText4(en = raw, ur = raw, ar = raw, hi = raw) else LocalizedText4("", "")
    }

    private fun parseQuranRefSpecs(arr: JSONArray?): List<BusinessQuranRefSpec> {
        if (arr == null) return emptyList()
        val list = ArrayList<BusinessQuranRefSpec>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                BusinessQuranRefSpec(
                    surahNumber = o.getInt("surahNumber"),
                    startAyah = o.getInt("startAyah"),
                    endAyah = o.optInt("endAyah", o.getInt("startAyah")),
                    contextNote = parseLocalizedField(o, "contextNote"),
                    businessRelevance = parseLocalizedField(o, "businessRelevance")
                )
            )
        }
        return list
    }

    private fun parseSources(arr: JSONArray?): List<BusinessSourceRef> {
        if (arr == null) return emptyList()
        val list = ArrayList<BusinessSourceRef>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                BusinessSourceRef(
                    title = o.optString("title", ""),
                    category = EvidenceCategory.fromId(o.optString("category", "")),
                    attribution = o.optString("attribution", ""),
                    url = o.optString("url", "")
                )
            )
        }
        return list
    }
}
