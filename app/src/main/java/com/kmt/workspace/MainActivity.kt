package com.kmt.workspace

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.Typeface
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var dpm: DevicePolicyManager
    private lateinit var admin: ComponentName
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        admin = ComponentName(this, KmtAdminReceiver::class.java)
        render()
    }

    private fun render() {
        val scroll = ScrollView(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 48, 36, 36)
            setBackgroundColor(0xFFF5F2F8.toInt())
        }
        scroll.addView(root)
        setContentView(scroll)

        text("KMT WORKSPACE", 28, true, 0xFF242038.toInt())
        text("Work Profile Manager", 15, false, 0xFF686477.toInt())
        gap(24)

        val isOwner = dpm.isProfileOwnerApp(packageName)
        val status = if (isOwner) "ACTIVE · This app manages this Work Profile" else "NOT SET UP · Work Profile is not connected"
        panel(status)
        gap(16)

        if (!isOwner) {
            button("ONE-TAP WORK PROFILE SETUP") { startProvisioning() }
            text("Android will show its official confirmation/setup screens. KMT cannot skip those security steps. If a Work Profile already exists, Android may block creating another one.", 13, false, 0xFF686477.toInt())
            button("OPEN ANDROID ACCOUNTS SETTINGS") {
                runCatching { startActivity(Intent(Settings.ACTION_SYNC_SETTINGS)) }
                    .onFailure { toast("Settings could not be opened") }
            }
        } else {
            button("REFRESH WORK APPS") { render() }
            button("OPEN WORK PROFILE SETTINGS") {
                runCatching { startActivity(Intent(Settings.ACTION_MANAGED_PROFILE_SETTINGS)) }
                    .onFailure { toast("Work Profile settings unavailable on this device") }
            }
            gap(10)
            text("APPS IN THIS WORK PROFILE", 17, true, 0xFF242038.toInt())
            listWorkApps()
        }
        gap(24)
        text("KMT Workspace only manages apps inside the profile where it is installed. It cannot create a second managed profile or bypass Android/OPPO setup restrictions.", 12, false, 0xFF777386.toInt())
    }

    private fun startProvisioning() {
        if (dpm.isProfileOwnerApp(packageName)) {
            toast("KMT is already the Work Profile manager")
            render()
            return
        }
        val action = "android.app.action.PROVISION_MANAGED_PROFILE"
        if (android.os.Build.VERSION.SDK_INT >= 24 && !dpm.isProvisioningAllowed(action)) {
            toast("Android says Work Profile setup is not currently allowed. Check whether a Work Profile already exists.")
            return
        }
        val intent = Intent(action).apply {
            putExtra("android.app.extra.PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME", admin)
            putExtra("android.app.extra.PROVISIONING_DEVICE_ADMIN_PACKAGE_NAME", packageName)
            putExtra("android.app.extra.PROVISIONING_SKIP_ENCRYPTION", false)
        }
        runCatching { startActivity(intent) }
            .onFailure { toast("This Android version or device does not allow setup from this screen: ${it.message ?: "unknown error"}") }
    }

    private fun listWorkApps() {
        val apps = packageManager.getInstalledApplications(0)
            .filter { it.packageName != packageName && packageManager.getLaunchIntentForPackage(it.packageName) != null }
            .sortedBy { packageManager.getApplicationLabel(it).toString().lowercase() }
        if (apps.isEmpty()) {
            text("No launchable apps found in this profile yet. Install apps from the Work tab in Play Store.", 14, false, 0xFF686477.toInt())
            return
        }
        apps.forEach { app ->
            val name = packageManager.getApplicationLabel(app).toString()
            val suspended = runCatching { dpm.isPackageSuspended(admin, app.packageName) }.getOrDefault(false)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(14, 12, 14, 12)
                setBackgroundColor(0xFFFFFFFF.toInt())
            }
            val label = TextView(this).apply {
                text = "$name\n${if (suspended) "Paused" else "Active"}"
                textSize = 14f
                setTextColor(0xFF292638.toInt())
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            val action = Button(this).apply {
                text = if (suspended) "RESUME" else "PAUSE"
                setOnClickListener { setSuspended(app, !suspended) }
            }
            row.addView(label)
            row.addView(action)
            root.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 8 })
        }
    }

    private fun setSuspended(app: ApplicationInfo, suspend: Boolean) {
        runCatching {
            val failed = dpm.setPackagesSuspended(admin, arrayOf(app.packageName), suspend)
            if (failed.isNotEmpty()) toast("Android could not change: ${app.packageName}")
            else toast(if (suspend) "App paused" else "App resumed")
        }.onFailure { toast("Not permitted by Android: ${it.message ?: "unknown error"}") }
        render()
    }

    private fun text(value: String, size: Int, bold: Boolean, color: Int) {
        root.addView(TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 8 })
    }

    private fun panel(value: String) {
        root.addView(TextView(this).apply {
            text = value
            textSize = 14f
            setTextColor(0xFF292638.toInt())
            setPadding(18, 18, 18, 18)
            setBackgroundColor(0xFFE8E2F2.toInt())
        }, LinearLayout.LayoutParams(-1, -2))
    }

    private fun button(value: String, click: () -> Unit) {
        root.addView(Button(this).apply {
            text = value
            setOnClickListener { click() }
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 10 })
    }

    private fun gap(px: Int) {
        root.addView(TextView(this), LinearLayout.LayoutParams(1, px))
    }

    private fun toast(value: String) = Toast.makeText(this, value, Toast.LENGTH_LONG).show()
}
