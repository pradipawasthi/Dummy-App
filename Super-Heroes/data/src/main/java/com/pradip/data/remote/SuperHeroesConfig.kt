package com.pradip.data.remote

object SuperHeroesConfig {
    const val BASE_URL = "http://10.0.2.2:1337/"

    // Network Configuration
    const val CONNECT_TIMEOUT_SECONDS = 30L
    const val READ_TIMEOUT_SECONDS = 30L
    const val WRITE_TIMEOUT_SECONDS = 30L
    const val RETRY_ATTEMPTS = 3
    const val RETRY_DELAY_MS = 1_000L

    // Cache Configuration
    const val CACHE_EXPIRY_HOURS = 24L
    const val CACHE_EXPIRY_MS = CACHE_EXPIRY_HOURS * 60 * 60 * 1000L
    const val MAX_CACHE_SIZE = 10_000

    // Validation Configuration
    const val MAX_SEARCH_QUERY_LENGTH = 100

}