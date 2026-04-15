package com.newsbrief.controller

import com.newsbrief.model.Article
import com.newsbrief.repository.ArticleRepository
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/articles")
class ArticleController(private val articleRepo: ArticleRepository) {

    @GetMapping
    fun list(): List<Article> = articleRepo.findTop100ByOrderByPublishedAtDesc()
}
