package com.veltix.praktikum10

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    @SerializedName("password_confirmation")
    val passwordConfirmation: String,
    @SerializedName("service_token")
    val serviceToken: String
)

data class LoginData(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("token_type")
    val tokenType: String,
    @SerializedName("expires_in_seconds")
    val expiresInSeconds: Int?,
    val member: Member
)

data class Member(
    val id: String,
    val name: String,
    val email: String
)