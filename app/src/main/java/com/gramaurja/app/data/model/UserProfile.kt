package com.gramaurja.app.data.model

/**
 * Village resident profile stored under Firebase Realtime Database `users/{uid}`.
 */
data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val phone: String = "",
    val village: String = "",
    val zoneId: String = "",
    val zoneName: String = "",
    val admin: Boolean = false,
    val fcmToken: String? = null,
)
