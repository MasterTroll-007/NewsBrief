package com.newsbrief.service

import com.newsbrief.config.AppConfig
import com.newsbrief.model.Article
import jakarta.annotation.PreDestroy
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@Service
class ClaudeSummarizerService(private val config: AppConfig) {

    private val log = LoggerFactory.getLogger(javaClass)
    private val readerExecutor = Executors.newFixedThreadPool(2) { r ->
        Thread(r, "claude-reader").apply { isDaemon = true }
    }

    @PreDestroy
    fun shutdown() {
        readerExecutor.shutdown()
        readerExecutor.awaitTermination(5, TimeUnit.SECONDS)
    }

    fun summarize(articles: List<Article>, language: String): String {
        val prompt = buildPrompt(articles, language)
        log.info("Calling Claude CLI to summarize {} articles in {}", articles.size, language)

        val process = ProcessBuilder(config.claude.path, "-p", "--model", config.claude.model)
            .redirectErrorStream(true)
            .start()

        process.outputStream.bufferedWriter().use { it.write(prompt) }

        val outputFuture = CompletableFuture.supplyAsync(
            { process.inputStream.bufferedReader().readText() },
            readerExecutor
        )

        val finished = process.waitFor(config.claude.timeoutSeconds, TimeUnit.SECONDS)
        if (!finished) {
            process.destroyForcibly()
            outputFuture.cancel(true)
            throw RuntimeException("Claude CLI timed out")
        }

        val output = outputFuture.get(5, TimeUnit.SECONDS)

        if (process.exitValue() != 0) {
            throw RuntimeException("Claude CLI failed (exit ${process.exitValue()}): ${output.take(500)}")
        }

        log.info("Claude summarization complete ({} chars)", output.length)
        return output.trim()
    }

    private fun buildPrompt(articles: List<Article>, language: String): String {
        val langInstruction = if (language == "cs") {
            "Piš celý briefing v češtině. Zahraniční články přelož a shrň česky."
        } else {
            "Write the entire briefing in English. Translate Czech articles into English."
        }

        val articleList = articles.take(config.claude.maxArticlesPerBatch).joinToString("\n") { article ->
            val country = article.source?.country ?: "?"
            val sourceName = article.source?.name ?: "Unknown"
            val desc = (article.description?.take(200) ?: "").replace(NEWLINE_REGEX, " ")
            "[$country] $sourceName: \"${article.title}\" - $desc"
        }

        return """
You are a news editor creating a concise daily briefing.
$langInstruction

Organize the briefing by topics:
- World Politics
- Economy & Business
- Technology & Science
- Czech Republic (if applicable)
- Other notable news

Be concise - max 600 words total. Use markdown formatting with headers (##).
Each section should have 2-4 bullet points summarizing the key stories.

ARTICLES:
$articleList
        """.trimIndent()
    }

    companion object {
        private val NEWLINE_REGEX = Regex("[\\r\\n]+")
    }
}
