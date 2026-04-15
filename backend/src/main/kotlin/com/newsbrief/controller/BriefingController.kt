package com.newsbrief.controller

import com.newsbrief.model.Briefing
import com.newsbrief.service.BriefingGenerationRunner
import com.newsbrief.service.BriefingService
import org.springframework.data.domain.Page
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/briefings")
class BriefingController(
    private val briefingService: BriefingService,
    private val generationRunner: BriefingGenerationRunner
) {

    @GetMapping
    fun list(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int
    ): Page<Briefing> {
        return briefingService.listBriefings(page, size)
    }

    @GetMapping("/latest")
    fun latest(): ResponseEntity<Briefing> {
        val briefing = briefingService.getLatest()
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(briefing)
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): ResponseEntity<Briefing> {
        val briefing = briefingService.getById(id)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(briefing)
    }

    @PostMapping("/generate")
    fun generate(): ResponseEntity<Map<String, String>> {
        generationRunner.runAsync()
        return ResponseEntity.accepted()
            .body(mapOf("message" to "Generování briefingu zahájeno"))
    }
}
