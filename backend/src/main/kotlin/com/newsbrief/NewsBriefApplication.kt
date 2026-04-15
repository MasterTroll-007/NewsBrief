package com.newsbrief

import com.newsbrief.config.AppConfig
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(AppConfig::class)
class NewsBriefApplication

fun main(args: Array<String>) {
    runApplication<NewsBriefApplication>(*args)
}
