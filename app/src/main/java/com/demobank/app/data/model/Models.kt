package com.demobank.app.data.model

import com.google.gson.annotations.SerializedName

/** Request body for ReqRes login — generates BrowserStack network traffic. */
data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

/** Response from ReqRes login (token may be null on failure — we ignore it). */
data class LoginResponse(
    @SerializedName("token") val token: String? = null,
    @SerializedName("error") val error: String? = null
)

/** JSONPlaceholder post — mapped to mock transaction titles on the Dashboard. */
data class PostDto(
    @SerializedName("userId") val userId: Int,
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String
)

data class Transaction(
    val id: Int,
    val title: String,
    val amount: Double,
    val isCredit: Boolean
)

data class UserProfile(
    val username: String = "",
    val password: String = "",
    val phone: String = "",
    val profileImageUri: String = "",
    val aadhaarImageUri: String = "",
    val kycVideoUri: String = "",
    val balance: Double = 0.0,
    val isRegistered: Boolean = false,
    val isOnboardingComplete: Boolean = false,
    val selectedDomainId: String = ""
)
