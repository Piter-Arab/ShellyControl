package com.example.shellycontrol

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.shellycontrol.models.ShellyDevice

class DeviceAdapter(
    private var devices: MutableList<ShellyDevice>,
    private val onDeviceClick: (ShellyDevice) -> Unit
) : RecyclerView.Adapter<DeviceAdapter.DeviceViewHolder>() {

    inner class DeviceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDeviceName: TextView = itemView.findViewById(R.id.tvDeviceName)
        private val tvDeviceInfo: TextView = itemView.findViewById(R.id.tvDeviceInfo)
        private val ivPower: ImageView = itemView.findViewById(R.id.ivPower)
        private val container: View = itemView.findViewById(R.id.container)

        fun bind(device: ShellyDevice) {
            tvDeviceName.text = device.name
            tvDeviceInfo.text = "${device.ipAddress}:${device.port}"

            if (device.isOn) {
                ivPower.setColorFilter(itemView.context.getColor(R.color.white))
            } else {
                ivPower.setColorFilter(itemView.context.getColor(R.color.mid_gray))
            }

            container.setOnClickListener {
                onDeviceClick(device)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeviceViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_device, parent, false)
        return DeviceViewHolder(view)
    }

    override fun onBindViewHolder(holder: DeviceViewHolder, position: Int) {
        holder.bind(devices[position])
    }

    override fun getItemCount(): Int = devices.size

    fun updateData(newDevices: List<ShellyDevice>) {
        devices = newDevices.toMutableList()
        notifyDataSetChanged()
    }

    fun getDeviceAt(position: Int): ShellyDevice {
        return devices[position]
    }

    fun removeAt(position: Int) {
        if (position < devices.size) {
            devices.removeAt(position)
            notifyItemRemoved(position)
        }
    }
}