package com.systemset.applocker

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.systemset.applocker.databinding.ActivityMainBinding

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.ViewGroup
import com.systemset.applocker.databinding.ItemLockedAppBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var pinManager: PinManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pinManager = PinManager(this)

        setupUI()
    }

    override fun onResume() {
        super.onResume()
        updateLockToggle()
        updateLockedAppsList()
    }

    private fun setupUI() {
        binding.btnSelectApps.setOnClickListener {
            startActivity(Intent(this, AppSelectionActivity::class.java))
        }

        binding.btnChangePin.setOnClickListener {
            startActivity(Intent(this, PinSetupActivity::class.java))
        }

        binding.switchLock.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (!pinManager.isPinSet()) {
                    Toast.makeText(this, "Please set a PIN first", Toast.LENGTH_SHORT).show()
                    binding.switchLock.isChecked = false
                    return@setOnCheckedChangeListener
                }
                if (!hasOverlayPermission()) {
                    requestOverlayPermission()
                    binding.switchLock.isChecked = false
                    return@setOnCheckedChangeListener
                }
                if (!isAccessibilityServiceEnabled()) {
                    requestAccessibilityPermission()
                    binding.switchLock.isChecked = false
                    return@setOnCheckedChangeListener
                }
            }
            pinManager.setLockEnabled(isChecked)
            updateStatusText(isChecked)
        }
    }

    private fun updateLockedAppsList() {
        val lockedPackages = pinManager.getLockedApps()
        if (lockedPackages.isEmpty()) {
            binding.tvLockedAppsHeader.visibility = View.GONE
            binding.rvLockedApps.visibility = View.GONE
        } else {
            binding.tvLockedAppsHeader.visibility = View.VISIBLE
            binding.rvLockedApps.visibility = View.VISIBLE
            
            val pm = packageManager
            val apps = lockedPackages.mapNotNull { pkg ->
                try {
                    val info = pm.getApplicationInfo(pkg, 0)
                    AppInfo(info.loadLabel(pm).toString(), pkg, info.loadIcon(pm))
                } catch (e: Exception) {
                    null
                }
            }.sortedBy { it.name }

            binding.rvLockedApps.layoutManager = LinearLayoutManager(this)
            binding.rvLockedApps.adapter = LockedAppAdapter(apps)
        }
    }

    private fun updateLockToggle() {
        val enabled = pinManager.isLockEnabled()
        binding.switchLock.isChecked = enabled
        updateStatusText(enabled)
    }

    private fun updateStatusText(enabled: Boolean) {
        if (enabled) {
            binding.tvStatus.text = "Loky is Active"
            binding.tvStatus.setTextColor(getColor(R.color.primary))
        } else {
            binding.tvStatus.text = "Protection Paused"
            binding.tvStatus.setTextColor(getColor(android.R.color.darker_gray))
        }
    }

    inner class LockedAppAdapter(private val apps: List<AppInfo>) : RecyclerView.Adapter<LockedAppAdapter.ViewHolder>() {
        inner class ViewHolder(val binding: ItemLockedAppBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemLockedAppBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val app = apps[position]
            holder.binding.appName.text = app.name
            holder.binding.appIcon.setImageDrawable(app.icon)
        }

        override fun getItemCount() = apps.size
    }

    private fun hasOverlayPermission(): Boolean {
        return Settings.canDrawOverlays(this)
    }

    private fun requestOverlayPermission() {
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
        startActivity(intent)
        Toast.makeText(this, "Please grant Overlay permission", Toast.LENGTH_LONG).show()
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expectedComponentName = android.content.ComponentName(this, AppLockService::class.java)
        val enabledServices = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        return enabledServices?.contains(expectedComponentName.flattenToString()) ?: false
    }

    private fun requestAccessibilityPermission() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
        Toast.makeText(this, "Please enable AppLocker Accessibility Service", Toast.LENGTH_LONG).show()
    }
}
