package com.newsbrief.repository

import com.newsbrief.model.Briefing
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

interface BriefingRepository : JpaRepository<Briefing, Long> {
    fun findFirstByOrderByCreatedAtDesc(): Briefing?
    fun findAllByOrderByCreatedAtDesc(pageable: Pageable): Page<Briefing>
}
