package com.baskar.remotecam

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var codeView: TextView
    private lateinit var statusView: TextView

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { afterPermissions() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        codeView = findViewById(R.id.code)
        statusView = findViewById(R.id.status)
        codeView.text = CodeStore.getCode(this)

        findViewById<Button>(R.id.overlayBtn).setOnClickListener { requestOverlay() }
        findViewById<Button>(R.id.batteryBtn).setOnClickListener { requestIgnoreBattery() }
        findViewById<Button>(R.id.startBtn).setOnClickListener { StreamService.start(this); refresh() }
        findViewById<Button>(R.id.stopBtn).setOnClickListener { StreamService.stop(this); refresh() }

        requestRuntimePermissions()
    }

    private fun requestRuntimePermissions() {
        val perms = mutableListOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val missing = perms.any { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (missing) permLauncher.launch(perms.toTypedArray()) else afterPermissions()
    }

    private fun afterPermissions() {
        if (!Settings.canDrawOverlays(this)) {
            statusView.text = "Tap \"Allow background streaming\" and enable it for RemoteCam, " +
                    "then come back and tap Start."
        } else {
            StreamService.start(this)
        }
        refresh()
    }

    private fun requestOverlay() {
        startActivity(
            Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
        )
    }

    private fun requestIgnoreBattery() {
        try {
            startActivity(
                Intent(
                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:$packageName")
                )
            )
        } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
    }

    private fun refresh() {
        val overlay = if (Settings.canDrawOverlays(this)) "on" else "OFF — tap the button above"
        statusView.text = "Background permission: $overlay\n" +
                "On your Mac, open the viewer and enter the code above."
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }
}
