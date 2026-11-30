package com.semenova.vkandroidproject.domain.usecase

import com.semenova.vkandroidproject.domain.repository.AppRepository
import javax.inject.Inject

class LoadRatingSequentially @Inject constructor(
    private val repository: AppRepository
) {
    suspend operator fun invoke(ids: List<String>) = repository.loadRatingsSequentially(ids)
}