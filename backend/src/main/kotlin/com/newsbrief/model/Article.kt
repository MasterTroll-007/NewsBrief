package com.newsbrief.model

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "articles", uniqueConstraints = [UniqueConstraint(columnNames = ["link"])])
data class Article(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "source_id")
    val source: NewsSource? = null,
    val title: String = "",
    @Column(length = 2048)
    val link: String = "",
    @Column(length = 4096)
    val description: String? = null,
    val publishedAt: Instant? = null,
    val fetchedAt: Instant = Instant.now()
)
