package com.example.shellycontrol

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.shellycontrol.models.ShellyDevice
import java.util.UUID

class AddDeviceActivity : AppCompatActivity() {

    private lateinit var etDeviceName: EditText
    private lateinit var etIpAddress: EditText
    private lateinit var etPort: EditText
    private lateinit var btnAdd: Button
    private lateinit var btnCancel: Button
    private lateinit var repository: DeviceRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_device)

        repository = DeviceRepository(this)

        etDeviceName = findViewById(R.id.etDeviceName)
        etIpAddress = findViewById(R.id.etIpAddress)
        etPort = findViewById(R.id.etPort)
        btnAdd = findViewById(R.id.btnAdd)
        btnCancel = findViewById(R.id.btnCancel)

        btnAdd.setOnClickListener {
            addDevice()
        }

        btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun addDevice() {
        val name = etDeviceName.text.toString().trim()
        val ip = etIpAddress.text.toString().trim()
        val portStr = etPort.text.toString().trim()

        if (name.isEmpty() || ip.isEmpty() || portStr.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show()
            return
        }

        val port = try {
            portStr.toInt()
        } catch (e: NumberFormatException) {
            80 // Default
        }

        val device = ShellyDevice(
            id = UUID.randomUUID().toString(),
            name = name,
            ipAddress = ip,
            port = port,
            isOn = false
        )

        val isCreated = repository.addDevice(device)
        if (isCreated) {
            Toast.makeText(this, R.string.device_added, Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, R.string.device_conflict, Toast.LENGTH_LONG).show()
        }
    }
}
