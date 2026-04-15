package com.newsbrief.repository

import com.newsbrief.model.Article
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.Instant

interface ArticleRepository : JpaRepository<Article, Long> {
    fun findByFetchedAtAfterOrderByPublishedAtDesc(since: Instant): List<Article>
    fun existsByLink(link: String): Boolean
    fun findTop100ByOrderByPublishedAtDesc(): List<Article>

    @Query("SELECT a.link FROM Article a WHERE a.link IN :links")
    fun findExistingLinks(links: Collection<String>): Set<String>
}
