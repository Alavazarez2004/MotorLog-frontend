package com.universidad.motorlog.data.remote

object ApiConfig {
    const val BASE_URL: String = "http://54.90.220.51" +
            ":8080/"

    fun buildImageUrl(rawPath: String?): String? {
        if (rawPath.isNullOrBlank()) return null
        if (rawPath.startsWith("http://") || rawPath.startsWith("https://")) {
            return rawPath
        }
        val cleanBase = BASE_URL.trimEnd('/')
        val cleanPath = if (rawPath.startsWith("/")) rawPath else "/$rawPath"
        return "$cleanBase$cleanPath"
    }
}