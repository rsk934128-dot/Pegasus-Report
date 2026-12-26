package com.example

import com.example.data.EducationalLabData
import com.example.security.LinkRiskAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EducationalLabDataTest {

    @Test
    fun urlAnatomyExamples_matchRealLinkRiskAnalyzerVerdicts() {
        EducationalLabData.urlAnatomyExamples.forEach { example ->
            val report = LinkRiskAnalyzer.analyze(example.fullUrl)
            assertEquals(
                "Example ${example.id} (${example.fullUrl}) verdict mismatch: expected ${example.expectedLevel} but got ${report.riskLevel} (score=${report.riskScore})",
                example.expectedLevel,
                report.riskLevel,
            )
            assertTrue("Example ${example.id} should include segment explanations", example.segments.isNotEmpty())
        }
    }

    @Test
    fun verifiedResearchSources_useHttpsAndNonEmptyDescriptions() {
        assertTrue(EducationalLabData.verifiedResearchSources.size >= 4)
        EducationalLabData.verifiedResearchSources.forEach { src ->
            assertTrue("Source ${src.id} must use HTTPS", src.url.startsWith("https://"))
            assertTrue(src.title.isNotBlank())
            assertTrue(src.summary.isNotBlank())
            assertTrue(src.organization.isNotBlank())
        }
    }

    @Test
    fun transparencyMatrix_distinguishesRealToolsAndEducationalDemos() {
        assertTrue(EducationalLabData.transparencyMatrix.any { it.isRealDeviceTool })
        assertTrue(EducationalLabData.transparencyMatrix.any { !it.isRealDeviceTool })
    }
}
