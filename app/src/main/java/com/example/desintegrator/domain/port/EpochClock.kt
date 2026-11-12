package com.example.desintegrator.domain.port

fun interface EpochClock {
    fun now(): Long
}
