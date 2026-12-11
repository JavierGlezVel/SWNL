package com.app.swnl.feature.profile

import com.app.swnl.domain.model.*
import com.app.swnl.domain.validation.ProfileValidation

internal data class ProfileEditForm(
    val name: String, val age: String, val height: String, val weight: String,
    val goal: Goal, val sport: SportType,
) {
    fun toProfile(): UserProfile {
        val errors = listOf(ProfileValidation.name(name), ProfileValidation.age(age),
            ProfileValidation.height(height), ProfileValidation.weight(weight))
        errors.firstOrNull { it != null }?.let { throw IllegalArgumentException(it) }
        return UserProfile(name.trim(), age.trim().toInt(), requireNotNull(ProfileValidation.parseDecimal(height)),
            requireNotNull(ProfileValidation.parseDecimal(weight)), goal, sport)
    }
}

internal fun UserProfile.editForm() = ProfileEditForm(name, age.toString(), heightCm.toString(), weightKg.toString(), goal, sport)
