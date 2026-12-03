package com.example.ui.screens

import androidx.annotation.DrawableRes
import com.example.data.model.AcademyLesson
import com.example.data.model.AcademyStage
import com.example.ui.components.LessonArtworkRegistry

/**
 * Explicit ID-based 3D artwork resolver for Quran Learning Academy.
 * Delegates all 11 stages and all 47 lessons to LessonArtworkRegistry.
 */
object LearningVisualThemeResolver {

    @DrawableRes
    fun forStage(stage: AcademyStage): Int = forStageNumber(stage.stageNumber)

    @DrawableRes
    fun forStageNumber(stageNumber: Int): Int =
        LessonArtworkRegistry.forQuranLearningStage(stageNumber)

    @DrawableRes
    fun forLesson(lesson: AcademyLesson): Int =
        LessonArtworkRegistry.forQuranLearningLesson(lesson.id)

    @DrawableRes
    fun forLessonId(lessonId: String): Int =
        LessonArtworkRegistry.forQuranLearningLesson(lessonId)
}
