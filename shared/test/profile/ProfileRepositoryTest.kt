package com.app.swnl.profile

import com.app.swnl.core.auth.SecureAuthStorage
import com.app.swnl.data.profile.LocalProfileRepository
import com.app.swnl.domain.model.Goal
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.UserProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ProfileRepositoryTest {

    private val userA =
        "11111111-1111-1111-1111-111111111111"

    private val userB =
        "22222222-2222-2222-2222-222222222222"

    private val profileA = UserProfile(

        name = "Alex",

        age = 22,

        heightCm = 178.0,

        weightKg = 74.5,

        goal = Goal.GAIN_MUSCLE,

        sport = SportType.GYM
    )

    private val profileB = UserProfile(

        name = "Maria",

        age = 24,

        heightCm = 165.0,

        weightKg = 60.0,

        goal = Goal.IMPROVE_ENDURANCE,

        sport = SportType.RUNNING
    )

    @Test
    fun missingProfileReturnsNull() {

        val storage = FakeStorageFactory()

        val repository =
            LocalProfileRepository(
                storage::open
            )

        assertNull(
            repository.load(userA)
        )
    }

    @Test
    fun profileCanBeSavedAndRecovered() {

        val storage = FakeStorageFactory()

        val repository =
            LocalProfileRepository(
                storage::open
            )

        repository.save(
            userA,
            profileA
        )

        assertEquals(
            profileA,
            repository.load(userA)
        )
    }

    @Test
    fun newRepositoryRecoversExistingProfile() {

        val storage = FakeStorageFactory()

        val firstRepository =
            LocalProfileRepository(
                storage::open
            )

        firstRepository.save(
            userA,
            profileA
        )

        val secondRepository =
            LocalProfileRepository(
                storage::open
            )

        assertEquals(
            profileA,
            secondRepository.load(userA)
        )
    }

    @Test
    fun differentAccountsHaveSeparateProfiles() {

        val storage = FakeStorageFactory()

        val repository =
            LocalProfileRepository(
                storage::open
            )

        repository.save(
            userA,
            profileA
        )

        assertNull(
            repository.load(userB)
        )

        repository.save(
            userB,
            profileB
        )

        assertEquals(
            profileA,
            repository.load(userA)
        )

        assertEquals(
            profileB,
            repository.load(userB)
        )
    }

    @Test
    fun profileCanBeUpdated() {

        val storage = FakeStorageFactory()

        val repository =
            LocalProfileRepository(
                storage::open
            )

        repository.save(
            userA,
            profileA
        )

        val updatedProfile =
            profileA.copy(
                weightKg = 76.0,
                sport = SportType.FOOTBALL
            )

        repository.save(
            userA,
            updatedProfile
        )

        assertEquals(
            updatedProfile,
            repository.load(userA)
        )
    }

    @Test
    fun invalidUserIdIsRejected() {

        val storage = FakeStorageFactory()

        val repository =
            LocalProfileRepository(
                storage::open
            )

        assertFailsWith<IllegalArgumentException> {

            repository.save(
                "",
                profileA
            )
        }

        assertFailsWith<IllegalArgumentException> {

            repository.load(
                "../auth-session"
            )
        }

        assertEquals(
            0,
            storage.values.size
        )
    }

    @Test
    fun invalidProfileCannotReplaceValidData() {

        val storage = FakeStorageFactory()

        val repository =
            LocalProfileRepository(
                storage::open
            )

        repository.save(
            userA,
            profileA
        )

        assertFailsWith<IllegalArgumentException> {

            repository.save(
                userA,
                profileA.copy(
                    weightKg = -30.0
                )
            )
        }

        assertEquals(
            profileA,
            repository.load(userA)
        )
    }

    @Test
    fun corruptedProfileIsNotTreatedAsMissing() {

        val storage = FakeStorageFactory()

        storage.values["profile-$userA"] =
            "invalid-json"

        val repository =
            LocalProfileRepository(
                storage::open
            )

        assertFails {

            repository.load(userA)
        }
    }
}

private class FakeStorageFactory {

    val values =
        mutableMapOf<String, String>()

    fun open(
        storageName: String
    ): SecureAuthStorage {

        return object : SecureAuthStorage {

            override fun read(): String? {

                return values[storageName]
            }

            override fun write(value: String) {

                values[storageName] = value
            }

            override fun clear() {

                values.remove(storageName)
            }
        }
    }
}