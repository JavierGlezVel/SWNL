package com.app.swnl.data.profile

import com.app.swnl.core.auth.SecureAuthStorage
import com.app.swnl.domain.model.Goal
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.UserProfile
import com.app.swnl.domain.validation.ProfileValidation
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

interface ProfileRepository {

    fun load(userId: String): UserProfile?

    fun save(
        userId: String,
        profile: UserProfile
    )
}

class LocalProfileRepository(
    private val storageFactory:
        (String) -> SecureAuthStorage
) : ProfileRepository {

    override fun load(
        userId: String
    ): UserProfile? {

        val storage =
            storageFactory(
                storageName(userId)
            )

        val savedData =
            storage.read() ?: return null

        val data =
            Json.parseToJsonElement(
                savedData
            ).jsonObject

        require(
            data.getValue("version")
                .jsonPrimitive.int == 1
        ) {
            "Versión de perfil no compatible."
        }

        val name =
            data.getValue("name")
                .jsonPrimitive

        require(name.isString)

        val profile = UserProfile(

            name =
                name.content,

            age =
                data.getValue("age")
                    .jsonPrimitive.int,

            heightCm =
                data.getValue("heightCm")
                    .jsonPrimitive.double,

            weightKg =
                data.getValue("weightKg")
                    .jsonPrimitive.double,

            goal =
                Goal.valueOf(
                    data.getValue("goal")
                        .jsonPrimitive.contentOrNull
                        ?: error("Objetivo no válido.")
                ),

            sport =
                SportType.valueOf(
                    data.getValue("sport")
                        .jsonPrimitive.contentOrNull
                        ?: error("Deporte no válido.")
                )
        )

        validateProfile(profile)

        return profile
    }

    override fun save(
        userId: String,
        profile: UserProfile
    ) {

        val name =
            storageName(userId)

        validateProfile(profile)

        val data = buildJsonObject {

            put("version", 1)

            put("name", profile.name)

            put("age", profile.age)

            put("heightCm", profile.heightCm)

            put("weightKg", profile.weightKg)

            put("goal", profile.goal.name)

            put("sport", profile.sport.name)
        }

        storageFactory(name)
            .write(data.toString())
    }

    private fun storageName(
        userId: String
    ): String {

        val normalized =
            userId.lowercase()

        require(
            Regex(
                "[0-9a-f]{8}-[0-9a-f]{4}-" +
                        "[0-9a-f]{4}-[0-9a-f]{4}-" +
                        "[0-9a-f]{12}"
            ).matches(normalized)
        ) {
            "Identificador de usuario no válido."
        }

        return "profile-$normalized"
    }

    private fun validateProfile(
        profile: UserProfile
    ) {

        require(
            ProfileValidation.name(
                profile.name
            ) == null
        )

        require(
            ProfileValidation.age(
                profile.age.toString()
            ) == null
        )

        require(
            ProfileValidation.height(
                profile.heightCm.toString()
            ) == null
        )

        require(
            ProfileValidation.weight(
                profile.weightKg.toString()
            ) == null
        )
    }
}