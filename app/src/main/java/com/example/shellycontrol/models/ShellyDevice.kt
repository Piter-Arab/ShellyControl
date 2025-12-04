package com.example.shellycontrol.models

data class ShellyDevice(
    val id: String,
    val name: String,
    val ipAddress: String,
    val port: Int,
    var isOn: Boolean = false
)
