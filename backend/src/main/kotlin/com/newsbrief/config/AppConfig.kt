package com.newsbrief.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "newsbrief")
data class AppConfig(
    val claude: ClaudeConfig = ClaudeConfig(),
    val schedule: ScheduleConfig = ScheduleConfig()
)

data class ClaudeConfig(
    val path: String = "claude",
    val model: String = "sonnet",
    val timeoutSeconds: Long = 120,
    val maxArticlesPerBatch: Int = 50
)

data class ScheduleConfig(
    val fetchCron: String = "0 0 */2 * * *",
    val summarizeCron: String = "0 30 */4 * * *"
)
