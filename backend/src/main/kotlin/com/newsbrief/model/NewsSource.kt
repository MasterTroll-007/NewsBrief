package com.newsbrief.model

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "news_sources")
data class NewsSource(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val name: String = "",
    val url: String = "",
    val country: String = "",
    val region: String = "",
    val language: String = "",
    var enabled: Boolean = true,
    var lastFetchedAt: Instant? = null
)
