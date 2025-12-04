package com.example.shellycontrol

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.shellycontrol.models.ShellyDevice
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var rvDevices: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var tvEmpty: TextView
    private lateinit var adapter: DeviceAdapter
    private lateinit var repository: DeviceRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = DeviceRepository(this)

        rvDevices = findViewById(R.id.rvDevices)
        fabAdd = findViewById(R.id.fabAdd)
        tvEmpty = findViewById(R.id.tvEmpty)

        rvDevices.layoutManager = LinearLayoutManager(this)
        adapter = DeviceAdapter(emptyList()) { device ->
            onDeviceClick(device)
        }
        rvDevices.adapter = adapter

        fabAdd.setOnClickListener {
            val intent = Intent(this, AddDeviceActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadDevices()
    }

    private fun loadDevices() {
        val devices = repository.getDevices()
        if (devices.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            rvDevices.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            rvDevices.visibility = View.VISIBLE
            adapter.updateData(devices)
        }
    }

    private fun onDeviceClick(device: ShellyDevice) {
        device.isOn = !device.isOn
        repository.updateDevice(device)
        adapter.notifyDataSetChanged() // Refresh UI

        val message = if (device.isOn) getString(R.string.state_changed_on) else getString(R.string.state_changed_off)
        Toast.makeText(this, "${device.name}: $message", Toast.LENGTH_SHORT).show()
    }
}
