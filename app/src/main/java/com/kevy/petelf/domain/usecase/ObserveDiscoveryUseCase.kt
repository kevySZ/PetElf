package com.kevy.petelf.domain.usecase

import com.kevy.petelf.domain.repository.DiscoveryRepository

class ObserveDiscoveryUseCase(
    private val discoveryRepository: DiscoveryRepository,
) {
    operator fun invoke() = discoveryRepository.observeActiveDiscovery()
}
