package com.newsbrief.model

import com.fasterxml.jackson.annotation.JsonIgnore
import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "briefings")
data class Briefing(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val title: String = "",
    @Column(columnDefinition = "TEXT")
    val summaryCz: String = "",
    @Column(columnDefinition = "TEXT")
    val summaryEn: String = "",
    val region: String? = null,
    val createdAt: Instant = Instant.now(),
    @JsonIgnore
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "briefing_articles",
        joinColumns = [JoinColumn(name = "briefing_id")],
        inverseJoinColumns = [JoinColumn(name = "article_id")]
    )
    val articles: MutableList<Article> = mutableListOf()
)
