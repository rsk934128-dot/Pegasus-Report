package com.example

import com.example.data.PegasusReportData
import com.example.data.QuizCategory
import com.example.data.QuizDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizModuleTest {

    @Test
    fun quizBank_hasTwelveUniqueQuestionsBalancedAcrossThreeTopics() {
        val questions = PegasusReportData.quizQuestions
        assertEquals(12, questions.size)
        assertEquals(12, questions.map { it.id }.toSet().size)

        assertEquals(4, questions.count { it.category == QuizCategory.Pegasus })
        assertEquals(4, questions.count { it.category == QuizCategory.ZeroClick })
        assertEquals(4, questions.count { it.category == QuizCategory.Defense })

        // Confirm all difficulty levels are represented
        QuizDifficulty.entries.forEach { diff ->
            assertTrue("Expected at least one $diff question", questions.any { it.difficulty == diff })
        }
    }

    @Test
    fun quizQuestions_haveValidAnswersExplanationsAndHints() {
        PegasusReportData.quizQuestions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in q.options.indices)
            assertTrue("Missing explanation for ${q.id}", q.explanation.isNotBlank())
            assertTrue("Missing hint for ${q.id}", q.hint.isNotBlank())
        }
    }
}
