package com.ducati.dashboard.obd

data class ObdData(
    val rpm: Int = 0,
    val engineTemp: Int = 0,
    val torque: Double = 0.0,
    val battery: Double = 0.0,
    val speed: Int = 0
)