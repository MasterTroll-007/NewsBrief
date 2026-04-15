package com.newsbrief.service

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component

@Component
class BriefingGenerationRunner(private val briefingService: BriefingService) {

    private val log = LoggerFactory.getLogger(javaClass)

    @Async
    fun runAsync() {
        try {
            briefingService.generateBriefing()
        } catch (e: Exception) {
            log.error("Briefing generation failed", e)
        }
    }
}
