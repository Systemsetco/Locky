package com.systemset.applocker

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.systemset.applocker.databinding.ActivityAppSelectionBinding
import com.systemset.applocker.databinding.ItemAppBinding

data class AppInfo(val name: String, val packageName: String, val icon: android.graphics.drawable.Drawable)

class AppSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAppSelectionBinding
    private lateinit var pinManager: PinManager
    private val lockedApps = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        pinManager = PinManager(this)
        lockedApps.addAll(pinManager.getLockedApps())

        val apps = getInstalledApps()
        binding.rvApps.layoutManager = LinearLayoutManager(this)
        binding.rvApps.adapter = AppAdapter(apps)
    }

    private fun getInstalledApps(): List<AppInfo> {
        val pm = packageManager
        val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
        return packages.filter { (it.flags and ApplicationInfo.FLAG_SYSTEM == 0) || (it.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP != 0) }
            .filter { it.packageName != packageName } // Don't allow locking Loky itself
            .map { AppInfo(it.loadLabel(pm).toString(), it.packageName, it.loadIcon(pm)) }
            .sortedBy { it.name }
    }

    inner class AppAdapter(private val apps: List<AppInfo>) : RecyclerView.Adapter<AppAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemAppBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemAppBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val app = apps[position]
            holder.binding.appName.text = app.name
            holder.binding.appIcon.setImageDrawable(app.icon)
            holder.binding.cbLock.isChecked = lockedApps.contains(app.packageName)

            holder.binding.root.setOnClickListener {
                if (lockedApps.contains(app.packageName)) {
                    lockedApps.remove(app.packageName)
                } else {
                    lockedApps.add(app.packageName)
                }
                pinManager.setLockedApps(lockedApps)
                notifyItemChanged(position)
            }
        }

        override fun getItemCount() = apps.size
    }
}
