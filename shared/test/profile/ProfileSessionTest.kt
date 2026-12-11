package com.app.swnl.profile

import com.app.swnl.data.profile.ProfileRepository
import com.app.swnl.domain.model.Goal
import com.app.swnl.domain.model.SportType
import com.app.swnl.domain.model.UserProfile
import com.app.swnl.feature.profile.ProfileAccessState
import com.app.swnl.feature.profile.ProfileSession
import kotlinx.coroutines.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ProfileSessionTest {

    private val userId =
        "11111111-1111-1111-1111-111111111111"

    private val profile = UserProfile(
        name = "Alex",
        age = 22,
        heightCm = 178.0,
        weightKg = 74.5,
        goal = Goal.GAIN_MUSCLE,
        sport = SportType.GYM
    )

    @Test
    fun newUserNeedsOnboarding() {

        val repository = FakeProfileRepository()

        val session = ProfileSession(
            repository,
            userId
        )

        assertEquals(
            ProfileAccessState.NeedsOnboarding,
            session.load()
        )
    }

    @Test
    fun existingUserRecoversProfile() {

        val repository = FakeProfileRepository()

        repository.save(
            userId,
            profile
        )

        val session = ProfileSession(
            repository,
            userId
        )

        assertEquals(
            ProfileAccessState.Ready(profile),
            session.load()
        )
    }

    @Test
    fun loadFailureDoesNotOpenOnboarding() {

        val repository = FakeProfileRepository()

        repository.loadFailure =
            IllegalStateException(
                "Error de lectura"
            )

        val session = ProfileSession(
            repository,
            userId
        )

        assertEquals(
            ProfileAccessState.LoadFailed,
            session.load()
        )
    }

    @Test
    fun successfulSaveGrantsAccess() {

        val repository = FakeProfileRepository()

        val session = ProfileSession(
            repository,
            userId
        )

        assertEquals(
            ProfileAccessState.Ready(profile),
            session.save(profile)
        )

        assertEquals(
            profile,
            repository.load(userId)
        )
    }

    @Test
    fun failedSavePreservesEnteredProfile() {

        val repository = FakeProfileRepository()

        repository.saveFailure =
            IllegalStateException(
                "Error de escritura"
            )

        val session = ProfileSession(
            repository,
            userId
        )

        assertEquals(
            ProfileAccessState.SaveFailed(profile),
            session.save(profile)
        )

        assertNull(
            repository.load(userId)
        )
    }

    @Test
    fun failedSaveCanBeRetried() {

        val repository = FakeProfileRepository()

        repository.saveFailure =
            IllegalStateException(
                "Error temporal"
            )

        val session = ProfileSession(
            repository,
            userId
        )

        assertEquals(
            ProfileAccessState.SaveFailed(profile),
            session.save(profile)
        )

        repository.saveFailure = null

        assertEquals(
            ProfileAccessState.Ready(profile),
            session.save(profile)
        )

        assertEquals(
            profile,
            repository.load(userId)
        )
    }

    @Test
    fun cancellationIsNotTreatedAsStorageFailure() {

        val repository = FakeProfileRepository()

        val session = ProfileSession(
            repository,
            userId
        )

        repository.loadFailure =
            CancellationException(
                "Lectura cancelada"
            )

        assertFailsWith<CancellationException> {

            session.load()
        }

        repository.saveFailure =
            CancellationException(
                "Escritura cancelada"
            )

        assertFailsWith<CancellationException> {

            session.save(profile)
        }
    }
}

private class FakeProfileRepository :
    ProfileRepository {

    private val profiles =
        mutableMapOf<String, UserProfile>()

    var loadFailure: Exception? = null

    var saveFailure: Exception? = null

    override fun load(
        userId: String
    ): UserProfile? {

        loadFailure?.let {
            throw it
        }

        return profiles[userId]
    }

    override fun save(
        userId: String,
        profile: UserProfile
    ) {

        saveFailure?.let {
            throw it
        }

        profiles[userId] = profile
    }
}