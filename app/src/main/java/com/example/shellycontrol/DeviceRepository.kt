package com.example.shellycontrol

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.shellycontrol.models.ShellyDevice

class DeviceRepository(private val context: Context) {

    private val dbName: String = "devices.db"

    fun dbInit() {
        val conn: SQLiteDatabase = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)

        conn.execSQL("""
            CREATE TABLE IF NOT EXISTS devices (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                ip TEXT NOT NULL,
                port TEXT NOT NULL,
                isOn BOOLEAN DEFAULT false
            );
        """)

        conn.close()
    }

    fun getDevices(): List<ShellyDevice> {
        val conn: SQLiteDatabase = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)
        val devices = mutableListOf<ShellyDevice>()

        val cursor = conn.rawQuery("SELECT * FROM devices", null)

        cursor.use { c ->
            while (c.moveToNext()) {
                devices.add(ShellyDevice(
                    id = c.getString(c.getColumnIndexOrThrow("id")),
                    name = c.getString(c.getColumnIndexOrThrow("name")),
                    ipAddress = c.getString(c.getColumnIndexOrThrow("ip")),
                    port = c.getInt(c.getColumnIndexOrThrow("port")),
                    isOn = c.getInt(c.getColumnIndexOrThrow("isOn")) == 1,
                ))
            }
        }
        conn.close()
        return devices
    }

    fun addDevice(device: ShellyDevice): Boolean {
        val conn: SQLiteDatabase = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)

        val cursor = conn.rawQuery("SELECT 1 FROM devices WHERE ip = ?", arrayOf(device.ipAddress))
        val exists = cursor.moveToFirst()
        cursor.close()

        if (exists) {
            conn.close()
            return false
        }

        val values = ContentValues().apply {
            put("name", device.name)
            put("ip", device.ipAddress)
            put("port", device.port)
        }

        conn.insert("devices", null, values)
        conn.close()
        return true
    }

    fun updateDevice(device: ShellyDevice) {
        val conn: SQLiteDatabase = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)

        val values = ContentValues().apply {
            put("isOn", if (device.isOn) 1 else 0)
        }

        conn.update("devices", values, "id = ?", arrayOf(device.id))
        conn.close()
    }

    fun deleteDevice(device: ShellyDevice): Boolean {
        val conn: SQLiteDatabase = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)
        val rowsDeleted = conn.delete("devices", "id = ?", arrayOf(device.id))
        conn.close()
        return rowsDeleted > 0
    }
}
