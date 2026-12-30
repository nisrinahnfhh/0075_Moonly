package com.example.moonly.model

import com.google.gson.annotations.SerializedName

data class Symptom(
    val id: Int,
    @SerializedName("user_id") val userId: Int?,
    val name: String,
    @SerializedName("is_default") val isDefault: Boolean = false
)

data class SymptomRequest(
    val name: String
)