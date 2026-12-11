package com.app.swnl.domain.model

data class UserProfile(
    val name: String,
    val age: Int,
    val heightCm: Double,
    val weightKg: Double,
    val goal: Goal,
    val sport: SportType
)