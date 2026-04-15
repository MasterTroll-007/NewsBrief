package com.newsbrief.service

import com.newsbrief.model.Briefing
import com.newsbrief.repository.ArticleRepository
import com.newsbrief.repository.BriefingRepository
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.support.TransactionTemplate
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@Service
class BriefingService(
    private val articleRepo: ArticleRepository,
    private val briefingRepo: BriefingRepository,
    private val summarizer: ClaudeSummarizerService,
    private val transactionTemplate: TransactionTemplate
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val generating = AtomicBoolean(false)
    private val summarizeExecutor = Executors.newFixedThreadPool(2) { r ->
        Thread(r, "briefing-summarize").apply { isDaemon = true }
    }

    fun listBriefings(page: Int, size: Int): Page<Briefing> {
        val clampedPage = page.coerceAtLeast(0)
        val clampedSize = size.coerceIn(1, 100)
        return briefingRepo.findAllByOrderByCreatedAtDesc(PageRequest.of(clampedPage, clampedSize))
    }

    fun getLatest(): Briefing? = briefingRepo.findFirstByOrderByCreatedAtDesc()

    fun getById(id: Long): Briefing? = briefingRepo.findById(id).orElse(null)

    fun generateBriefing(): Briefing {
        if (!generating.compareAndSet(false, true)) {
            throw IllegalStateException("Generování briefingu již probíhá")
        }
        try {
            return doGenerate()
        } finally {
            generating.set(false)
        }
    }

    private fun doGenerate(): Briefing {
        log.info("Starting briefing generation...")

        val lastBriefing = briefingRepo.findFirstByOrderByCreatedAtDesc()
        val since = lastBriefing?.createdAt ?: Instant.now().minus(Duration.ofDays(1))
        val articles = articleRepo.findByFetchedAtAfterOrderByPublishedAtDesc(since)

        if (articles.isEmpty()) {
            log.info("No new articles to summarize")
            throw IllegalStateException("No new articles available for briefing")
        }

        log.info("Summarizing {} articles in parallel...", articles.size)

        // Run both language summaries concurrently on a dedicated executor
        val czFuture = CompletableFuture.supplyAsync({ summarizer.summarize(articles, "cs") }, summarizeExecutor)
        val enFuture = CompletableFuture.supplyAsync({ summarizer.summarize(articles, "en") }, summarizeExecutor)

        val summaryCz = czFuture.join()
        val summaryEn = enFuture.join()

        val now = Instant.now()
        val dateStr = TITLE_DATE_FORMATTER.format(now)

        // Save in a narrow transaction (not holding DB connection during Claude calls)
        return transactionTemplate.execute {
            briefingRepo.save(
                Briefing(
                    title = "Briefing $dateStr",
                    summaryCz = summaryCz,
                    summaryEn = summaryEn,
                    createdAt = now,
                    articles = articles.toMutableList()
                )
            )
        }!!
    }

    companion object {
        private val TITLE_DATE_FORMATTER = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm")
            .withZone(ZoneId.of("Europe/Prague"))
    }
}
