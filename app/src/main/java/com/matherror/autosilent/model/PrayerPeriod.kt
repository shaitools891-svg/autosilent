package com.matherror.autosilent.model

import java.time.LocalTime

data class PrayerPeriod(
    val id: Int,
    val name: String,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val enabled: Boolean
)