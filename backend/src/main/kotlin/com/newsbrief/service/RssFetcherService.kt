package com.newsbrief.service

import com.newsbrief.model.Article
import com.newsbrief.model.NewsSource
import com.newsbrief.repository.ArticleRepository
import com.newsbrief.repository.NewsSourceRepository
import com.newsbrief.util.UrlValidator
import com.rometools.rome.io.SyndFeedInput
import com.rometools.rome.io.XmlReader
import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Service
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.URI
import java.net.URL
import java.time.Instant
import java.util.concurrent.atomic.AtomicBoolean

@Service
class RssFetcherService(
    private val articleRepo: ArticleRepository,
    private val sourceRepo: NewsSourceRepository
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val fetching = AtomicBoolean(false)

    fun fetchAll(): Int {
        if (!fetching.compareAndSet(false, true)) {
            log.info("Fetch already in progress, skipping")
            return 0
        }
        try {
            val sources = sourceRepo.findByEnabledTrue()
            var totalNew = 0
            for (source in sources) {
                try {
                    totalNew += fetchSource(source)
                } catch (e: Exception) {
                    log.error("Failed to fetch source {}: {}", source.name, e.message)
                }
            }
            return totalNew
        } finally {
            fetching.set(false)
        }
    }

    fun fetchSource(source: NewsSource): Int {
        log.info("Fetching RSS from {}", source.name)

        // Resolve DNS and validate against private IPs at fetch time
        val resolvedAddr = UrlValidator.resolveAndValidate(source.url)
        val uri = URI(source.url)
        val port = if (uri.port > 0) uri.port else if (uri.scheme == "https") 443 else 80

        // Connect to the resolved IP directly to prevent DNS rebinding
        val targetUrl = URL(uri.scheme, resolvedAddr.hostAddress, port, uri.rawPath ?: "")
        val connection = targetUrl.openConnection()
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000
        connection.setRequestProperty("User-Agent", "NewsBrief/1.0")
        connection.setRequestProperty("Host", uri.host)

        val fetchedAt = Instant.now()
        val newArticles = mutableListOf<Article>()

        XmlReader(connection.getInputStream()).use { reader ->
            val feed = SyndFeedInput().build(reader)
            val links = feed.entries.mapNotNull { it.link }
            val existingLinks = if (links.isNotEmpty()) {
                articleRepo.findExistingLinks(links)
            } else {
                emptySet()
            }

            for (entry in feed.entries) {
                val link = entry.link ?: continue
                if (link in existingLinks) continue

                newArticles.add(
                    Article(
                        source = source,
                        title = (entry.title ?: "No title").take(500),
                        link = link,
                        description = entry.description?.value?.take(4000),
                        publishedAt = entry.publishedDate?.toInstant(),
                        fetchedAt = fetchedAt
                    )
                )
            }
        }

        var savedCount = 0
        for (article in newArticles) {
            try {
                articleRepo.save(article)
                savedCount++
            } catch (e: DataIntegrityViolationException) {
                log.debug("Duplicate article skipped: {}", article.link)
            }
        }

        source.lastFetchedAt = fetchedAt
        sourceRepo.save(source)
        log.info("Fetched {} new articles from {}", savedCount, source.name)
        return savedCount
    }
}
