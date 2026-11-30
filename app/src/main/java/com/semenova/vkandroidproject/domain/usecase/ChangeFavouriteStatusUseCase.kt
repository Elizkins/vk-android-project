package com.semenova.vkandroidproject.domain.usecase

import com.semenova.vkandroidproject.domain.repository.AppRepository
import jakarta.inject.Inject

class ChangeFavouriteStatusUseCase @Inject constructor(
    private val repository: AppRepository
) {
    suspend operator fun invoke(appId: String) =
        repository.changeFavouriteStatus(appId)
}