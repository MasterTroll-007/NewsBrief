package com.newsbrief.service

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service

@Service
class NewsSchedulerService(
    private val fetcher: RssFetcherService,
    private val briefingService: BriefingService
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(cron = "\${newsbrief.schedule.fetch-cron}")
    fun scheduledFetch() {
        log.info("Scheduled fetch starting...")
        try {
            val count = fetcher.fetchAll()
            log.info("Scheduled fetch complete: {} new articles", count)
        } catch (e: Exception) {
            log.error("Scheduled fetch failed", e)
        }
    }

    @Scheduled(cron = "\${newsbrief.schedule.summarize-cron}")
    fun scheduledSummarize() {
        log.info("Scheduled summarization starting...")
        try {
            val briefing = briefingService.generateBriefing()
            log.info("Scheduled briefing generated: {}", briefing.title)
        } catch (e: Exception) {
            log.error("Scheduled summarization failed", e)
        }
    }
}
