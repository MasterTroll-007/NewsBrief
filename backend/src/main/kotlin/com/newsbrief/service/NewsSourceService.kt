package com.newsbrief.service

import com.newsbrief.model.NewsSource
import com.newsbrief.repository.NewsSourceRepository
import com.newsbrief.util.UrlValidator
import org.springframework.stereotype.Service

@Service
class NewsSourceService(private val newsSourceRepo: NewsSourceRepository) {

    fun findAll(): List<NewsSource> = newsSourceRepo.findAll()

    fun create(source: NewsSource): NewsSource {
        validateFields(source)
        UrlValidator.validate(source.url)
        return newsSourceRepo.save(source.copy(id = 0))
    }

    fun update(id: Long, source: NewsSource): NewsSource? {
        val existing = newsSourceRepo.findById(id).orElse(null) ?: return null
        validateFields(source)
        UrlValidator.validate(source.url)
        return newsSourceRepo.save(source.copy(id = existing.id, lastFetchedAt = existing.lastFetchedAt))
    }

    fun delete(id: Long): Boolean {
        val existing = newsSourceRepo.findById(id).orElse(null) ?: return false
        newsSourceRepo.delete(existing)
        return true
    }

    private fun validateFields(source: NewsSource) {
        require(source.name.isNotBlank() && source.name.length <= 200) { "Name must be 1-200 characters" }
        require(source.country.isNotBlank() && source.country.length <= 10) { "Country code must be 1-10 characters" }
        require(source.region.isNotBlank() && source.region.length <= 50) { "Region must be 1-50 characters" }
        require(source.language.isNotBlank() && source.language.length <= 10) { "Language must be 1-10 characters" }
    }
}
