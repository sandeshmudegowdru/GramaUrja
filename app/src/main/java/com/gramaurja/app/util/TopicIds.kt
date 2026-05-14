package com.gramaurja.app.util

/**
 * FCM topic ids must be short alphanumerics — sanitize transformer ids safely.
 */
object TopicIds {
    fun zoneTopic(zoneId: String): String =
        "zone_" +
            zoneId.lowercase()
                .replace(Regex("[^a-z0-9_-]"), "_")
                .take(180)
}
