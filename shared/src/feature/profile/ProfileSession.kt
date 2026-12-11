package com.app.swnl.feature.profile

import com.app.swnl.data.profile.ProfileRepository
import com.app.swnl.domain.model.UserProfile
import kotlinx.coroutines.CancellationException

sealed interface ProfileAccessState {

    data object Loading : ProfileAccessState

    data object NeedsOnboarding : ProfileAccessState

    data class Saving(
        val profile: UserProfile
    ) : ProfileAccessState

    data class Ready(
        val profile: UserProfile
    ) : ProfileAccessState

    data object LoadFailed : ProfileAccessState

    data class SaveFailed(
        val profile: UserProfile
    ) : ProfileAccessState
}

class ProfileSession(
    private val repository: ProfileRepository,
    private val userId: String
) {

    fun load(): ProfileAccessState {

        return try {

            val profile = repository.load(userId)

            if (profile == null) {

                ProfileAccessState.NeedsOnboarding

            } else {

                ProfileAccessState.Ready(profile)
            }

        } catch (error: CancellationException) {

            throw error

        } catch (error: Exception) {

            ProfileAccessState.LoadFailed
        }
    }

    fun save(
        profile: UserProfile
    ): ProfileAccessState {

        return try {

            repository.save(
                userId,
                profile
            )

            ProfileAccessState.Ready(profile)

        } catch (error: CancellationException) {

            throw error

        } catch (error: Exception) {

            ProfileAccessState.SaveFailed(profile)
        }
    }
}