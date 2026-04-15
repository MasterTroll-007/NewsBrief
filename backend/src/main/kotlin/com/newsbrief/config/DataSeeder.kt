package com.newsbrief.config

import com.newsbrief.model.NewsSource
import com.newsbrief.repository.NewsSourceRepository
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component

@Component
class DataSeeder(private val sourceRepo: NewsSourceRepository) : ApplicationRunner {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun run(args: ApplicationArguments) {
        if (sourceRepo.count() > 0) return

        val defaults = listOf(
            NewsSource(name = "Seznam Zprávy", url = "https://www.seznamzpravy.cz/rss", country = "CZ", region = "czech", language = "cs"),
            NewsSource(name = "ČT24", url = "https://ct24.ceskatelevize.cz/rss/hlavni-zpravy", country = "CZ", region = "czech", language = "cs"),
            NewsSource(name = "iDNES", url = "https://servis.idnes.cz/rss.aspx?c=zpravodaj", country = "CZ", region = "czech", language = "cs"),
            NewsSource(name = "BBC World", url = "https://feeds.bbci.co.uk/news/world/rss.xml", country = "GB", region = "europe", language = "en"),
            NewsSource(name = "Deutsche Welle", url = "https://rss.dw.com/rdf/rss-en-all", country = "DE", region = "europe", language = "en"),
            NewsSource(name = "The Guardian World", url = "https://www.theguardian.com/world/rss", country = "GB", region = "europe", language = "en"),
            NewsSource(name = "Reuters", url = "https://www.reutersagency.com/feed/", country = "INT", region = "world", language = "en"),
        )

        sourceRepo.saveAll(defaults)
        log.info("Seeded {} default news sources", defaults.size)
    }
}
