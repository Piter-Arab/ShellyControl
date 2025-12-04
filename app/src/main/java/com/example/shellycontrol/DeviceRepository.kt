package com.example.shellycontrol

import android.content.Context
import com.example.shellycontrol.models.ShellyDevice
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileReader
import java.io.FileWriter

class DeviceRepository(private val context: Context) {

    private val gson = Gson()
    private val fileName = "shelly_devices.json"

    fun getDevices(): List<ShellyDevice> {
        val file = File(context.filesDir, fileName)
        if (!file.exists()) {
            return emptyList()
        }
        return try {
            val type = object : TypeToken<List<ShellyDevice>>() {}.type
            val reader = FileReader(file)
            val devices: List<ShellyDevice> = gson.fromJson(reader, type)
            reader.close()
            devices
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun addDevice(device: ShellyDevice) {
        val devices = getDevices().toMutableList()
        devices.add(device)
        saveDevices(devices)
    }

    fun updateDevice(device: ShellyDevice) {
        val devices = getDevices().toMutableList()
        val index = devices.indexOfFirst { it.id == device.id }
        if (index != -1) {
            devices[index] = device
            saveDevices(devices)
        }
    }

    fun deleteDevice(deviceId: String) {
        val devices = getDevices().toMutableList()
        devices.removeAll { it.id == deviceId }
        saveDevices(devices)
    }

    private fun saveDevices(devices: List<ShellyDevice>) {
        val file = File(context.filesDir, fileName)
        try {
            val writer = FileWriter(file)
            gson.toJson(devices, writer)
            writer.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
