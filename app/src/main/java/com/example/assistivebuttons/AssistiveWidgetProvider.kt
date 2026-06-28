package com.example.assistivebuttons

import android.app.PendingIntent
import android.app.admin.DevicePolicyManager
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.widget.RemoteViews
import android.widget.Toast

class AssistiveWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach { appWidgetId ->
            appWidgetManager.updateAppWidget(appWidgetId, buildRemoteViews(context))
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val devicePolicyManager =
            context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val adminComponent = ComponentName(context, LockDeviceAdminReceiver::class.java)

        when (intent.action) {
            ACTION_VOLUME_UP -> {
                audioManager.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_RAISE,
                    AudioManager.FLAG_SHOW_UI,
                )
            }

            ACTION_VOLUME_DOWN -> {
                audioManager.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_LOWER,
                    AudioManager.FLAG_SHOW_UI,
                )
            }

            ACTION_LOCK_SCREEN -> {
                if (devicePolicyManager.isAdminActive(adminComponent)) {
                    devicePolicyManager.lockNow()
                } else {
                    Toast.makeText(
                        context,
                        context.getString(R.string.widget_lock_permission_missing),
                        Toast.LENGTH_SHORT,
                    ).show()
                    openApp(context)
                }
            }

            ACTION_OPEN_APP -> {
                openApp(context)
            }
        }

        val manager = AppWidgetManager.getInstance(context)
        val widgetComponent = ComponentName(context, AssistiveWidgetProvider::class.java)
        val widgetIds = manager.getAppWidgetIds(widgetComponent)
        widgetIds.forEach { widgetId ->
            manager.updateAppWidget(widgetId, buildRemoteViews(context))
        }
    }

    private fun buildRemoteViews(context: Context): RemoteViews {
        return RemoteViews(context.packageName, R.layout.widget_assistive_controls).apply {
            setOnClickPendingIntent(
                R.id.widget_volume_down,
                createBroadcastPendingIntent(context, ACTION_VOLUME_DOWN, 1),
            )
            setOnClickPendingIntent(
                R.id.widget_volume_up,
                createBroadcastPendingIntent(context, ACTION_VOLUME_UP, 2),
            )
            setOnClickPendingIntent(
                R.id.widget_lock,
                createBroadcastPendingIntent(context, ACTION_LOCK_SCREEN, 3),
            )
            setOnClickPendingIntent(
                R.id.widget_open_app,
                createBroadcastPendingIntent(context, ACTION_OPEN_APP, 4),
            )
        }
    }

    private fun createBroadcastPendingIntent(
        context: Context,
        action: String,
        requestCode: Int,
    ): PendingIntent {
        val intent = Intent(context, AssistiveWidgetProvider::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun openApp(context: Context) {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(launchIntent)
    }

    companion object {
        const val ACTION_VOLUME_UP = "com.example.assistivebuttons.ACTION_VOLUME_UP"
        const val ACTION_VOLUME_DOWN = "com.example.assistivebuttons.ACTION_VOLUME_DOWN"
        const val ACTION_LOCK_SCREEN = "com.example.assistivebuttons.ACTION_LOCK_SCREEN"
        const val ACTION_OPEN_APP = "com.example.assistivebuttons.ACTION_OPEN_APP"
    }
}
