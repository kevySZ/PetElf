package com.kevy.petelf.core.random

interface RandomSource {
    fun nextInt(bound: Int): Int
    fun nextDouble(): Double
}
