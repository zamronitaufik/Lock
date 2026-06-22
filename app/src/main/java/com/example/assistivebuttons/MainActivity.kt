package com.example.assistivebuttons

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {

    private lateinit var overlayStatusText: TextView
    private lateinit var adminStatusText: TextView
    private lateinit var serviceStatusText: TextView

    private lateinit var devicePolicyManager: DevicePolicyManager
    private lateinit var adminComponent: ComponentName

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        overlayStatusText = findViewById(R.id.text_overlay_status)
        adminStatusText = findViewById(R.id.text_admin_status)
        serviceStatusText = findViewById(R.id.text_service_status)

        devicePolicyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        adminComponent = ComponentName(this, LockDeviceAdminReceiver::class.java)

        findViewById<Button>(R.id.button_overlay_permission).setOnClickListener {
            requestOverlayPermission()
        }

        findViewById<Button>(R.id.button_admin_permission).setOnClickListener {
            requestDeviceAdmin()
        }

        findViewById<Button>(R.id.button_start_floating).setOnClickListener {
            startFloatingService()
        }

        findViewById<Button>(R.id.button_stop_floating).setOnClickListener {
            stopService(Intent(this, FloatingControlService::class.java))
            updateStatus()
        }

        requestNotificationPermissionIfNeeded()
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun requestOverlayPermission() {
        if (Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Izin tampilan mengambang sudah aktif", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName"),
        )
        startActivity(intent)
    }

    private fun requestDeviceAdmin() {
        if (devicePolicyManager.isAdminActive(adminComponent)) {
            Toast.makeText(this, "Izin lock screen sudah aktif", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                getString(R.string.device_admin_explanation),
            )
        }
        startActivity(intent)
    }

    private fun startFloatingService() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Aktifkan izin tampilan mengambang dulu", Toast.LENGTH_SHORT).show()
            requestOverlayPermission()
            return
        }

        val intent = Intent(this, FloatingControlService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }

        Toast.makeText(this, "Tombol mengambang aktif", Toast.LENGTH_SHORT).show()
        updateStatus()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
                android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    REQUEST_NOTIFICATION_PERMISSION,
                )
            }
        }
    }

    private fun updateStatus() {
        val overlayGranted = Settings.canDrawOverlays(this)
        val adminGranted = devicePolicyManager.isAdminActive(adminComponent)
        val serviceRunning = FloatingControlService.isRunning

        overlayStatusText.text = getString(
            R.string.overlay_status_format,
            if (overlayGranted) "Aktif" else "Belum aktif",
        )
        adminStatusText.text = getString(
            R.string.lock_status_format,
            if (adminGranted) "Aktif" else "Belum aktif",
        )
        serviceStatusText.text = getString(
            R.string.service_status_format,
            if (serviceRunning) "Sedang berjalan" else "Berhenti",
        )
    }

    companion object {
        private const val REQUEST_NOTIFICATION_PERMISSION = 1001
    }
}
