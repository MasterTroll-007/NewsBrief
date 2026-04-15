package com.newsbrief.repository

import com.newsbrief.model.NewsSource
import org.springframework.data.jpa.repository.JpaRepository

interface NewsSourceRepository : JpaRepository<NewsSource, Long> {
    fun findByEnabledTrue(): List<NewsSource>
    fun findByCountry(country: String): List<NewsSource>
}
