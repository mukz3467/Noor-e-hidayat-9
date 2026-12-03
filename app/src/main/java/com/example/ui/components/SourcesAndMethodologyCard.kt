package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.localization.AppLocalization

data class MethodologyReference(
    val id: String,
    val titleKey: String,
    val descKey: String,
    val url: String
)

object MethodologyReferences {
    val HIJRI_CALENDAR_REFS = listOf(
        MethodologyReference(
            id = "pk_mora",
            titleKey = "src_pk_ruet_title",
            descKey = "src_pk_ruet_desc",
            url = "https://www.mora.gov.pk/Detail/ZTNhOGU5YjEtZTBmMy00OWQ2LWJlNmMtNWUxNzBkNGJmY2Nl"
        ),
        MethodologyReference(
            id = "umm_alqura",
            titleKey = "src_umm_alqura_title",
            descKey = "src_umm_alqura_desc",
            url = "https://www.ummulqura.org.sa/en"
        )
    )

    // Technical Android alarm/notification scheduling documentation is intentionally kept out of
    // user-facing Islamic methodology panels and maintained in code documentation only.
    val PRAYER_AND_ALARM_REFS = listOf(
        MethodologyReference(
            id = "aladhan_methods",
            titleKey = "src_aladhan_methods_title",
            descKey = "src_aladhan_methods_desc",
            url = "https://aladhan.com/calculation-methods"
        ),
        MethodologyReference(
            id = "aladhan_api",
            titleKey = "src_aladhan_api_title",
            descKey = "src_aladhan_api_desc",
            url = "https://aladhan.com/prayer-times-api"
        ),
        MethodologyReference(
            id = "praytimes",
            titleKey = "src_praytimes_title",
            descKey = "src_praytimes_desc",
            url = "https://praytimes.org/docs/methods"
        ),
        MethodologyReference(
            id = "iana_tz",
            titleKey = "src_iana_title",
            descKey = "src_iana_desc",
            url = "https://www.iana.org/time-zones"
        )
    )

    val ALL_REFS = HIJRI_CALENDAR_REFS + PRAYER_AND_ALARM_REFS
}

@Composable
fun SourcesAndMethodologyCard(
    language: AppLanguage,
    references: List<MethodologyReference> = MethodologyReferences.ALL_REFS,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val openLabel = bookOpenSourceLabel(language)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("sources_methodology_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = AppLocalization.get("sources_section_title", language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = AppLocalization.get("sources_section_subtitle", language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            references.forEachIndexed { index, ref ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable {
                            try {
                                uriHandler.openUri(ref.url)
                            } catch (_: Exception) {
                                Toast.makeText(context, openLabel, Toast.LENGTH_SHORT).show()
                            }
                        }
                        .padding(vertical = 8.dp)
                        .testTag("source_link_${ref.id}")
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppLocalization.get(ref.titleKey, language),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = AppLocalization.get(ref.descKey, language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = openLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = openLabel,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
