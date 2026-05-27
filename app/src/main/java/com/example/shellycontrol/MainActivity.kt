package com.example.shellycontrol

import SwipeToDeleteCallback
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.shellycontrol.models.ShellyDevice
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var rvDevices: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var fabAddBluetooth: FloatingActionButton
    private lateinit var tvEmpty: TextView
    private lateinit var adapter: DeviceAdapter
    private lateinit var repository: DeviceRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = DeviceRepository(this)
        repository.dbInit()

        rvDevices = findViewById(R.id.rvDevices)
        fabAdd = findViewById(R.id.fabAdd)
        fabAddBluetooth = findViewById(R.id.fabAddBluetooth)
        tvEmpty = findViewById(R.id.tvEmpty)

        adapter = DeviceAdapter(mutableListOf()) { device ->
            onDeviceClick(device)
        }

        rvDevices.layoutManager = LinearLayoutManager(this)
        rvDevices.adapter = adapter

        setupSwipeToDelete()

        fabAdd.setOnClickListener {
            val intent = Intent(this, AddDeviceActivity::class.java)
            startActivity(intent)
        }

        fabAddBluetooth.setOnClickListener {
            val intent = Intent(this, BluetoothAddDeviceActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupSwipeToDelete() {
        val swipeHandler = object : SwipeToDeleteCallback(this) {
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition

                val deviceToDelete = adapter.getDeviceAt(position)

                repository.deleteDevice(deviceToDelete)

                adapter.removeAt(position)

                if (adapter.itemCount == 0) {
                    tvEmpty.visibility = View.VISIBLE
                    rvDevices.visibility = View.GONE
                }

                Toast.makeText(this@MainActivity, "${deviceToDelete.name} deleted", Toast.LENGTH_SHORT).show()
            }
        }

        val itemTouchHelper = ItemTouchHelper(swipeHandler)
        itemTouchHelper.attachToRecyclerView(rvDevices)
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
            // Ensure updateData converts list to MutableList if needed
            adapter.updateData(devices.toMutableList())
        }
    }

    private fun onDeviceClick(device: ShellyDevice) {
        // Toggle the boolean
        device.isOn = !device.isOn

        // Update DB
        repository.updateDevice(device) // Ensure this function uses SQLite update

        // Notify Adapter
        adapter.notifyDataSetChanged()

        val message = if (device.isOn) getString(R.string.state_changed_on) else getString(R.string.state_changed_off)
        Toast.makeText(this, "${device.name}: $message", Toast.LENGTH_SHORT).show()
    }
}