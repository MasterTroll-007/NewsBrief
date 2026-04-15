package com.newsbrief.controller

import com.newsbrief.model.NewsSource
import com.newsbrief.service.NewsSourceService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/sources")
class SourceController(private val newsSourceService: NewsSourceService) {

    @GetMapping
    fun list(): List<NewsSource> = newsSourceService.findAll()

    @PostMapping
    fun create(@RequestBody source: NewsSource): ResponseEntity<NewsSource> {
        return ResponseEntity.ok(newsSourceService.create(source))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody source: NewsSource): ResponseEntity<NewsSource> {
        val updated = newsSourceService.update(id, source)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(updated)
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        if (!newsSourceService.delete(id)) return ResponseEntity.notFound().build()
        return ResponseEntity.noContent().build()
    }
}
