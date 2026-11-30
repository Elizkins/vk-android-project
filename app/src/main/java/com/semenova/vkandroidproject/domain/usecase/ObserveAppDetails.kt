package com.semenova.vkandroidproject.domain.usecase

import com.semenova.vkandroidproject.domain.repository.AppRepository
import jakarta.inject.Inject

class ObserveAppDetails @Inject constructor(
    private val repository: AppRepository
) {
    operator fun invoke(appId: String) = repository.observeAppDetails(appId)
}