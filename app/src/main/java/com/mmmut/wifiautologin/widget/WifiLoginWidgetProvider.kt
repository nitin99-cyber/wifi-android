package com.mmmut.wifiautologin.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.mmmut.wifiautologin.R
import com.mmmut.wifiautologin.core.LoginStatus
import com.mmmut.wifiautologin.data.AppStateStore
import com.mmmut.wifiautologin.ui.MainActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Compact single-row Material 3 Home Screen Widget.
 * - Shows ONLY the relevant action: "Sign out" when Connected, "Sign in" otherwise
 * - Reads lightweight non-sensitive state from [AppStateStore] (never touches Keystore on main thread)
 * - Routes button clicks to non-exported [WifiWidgetActionReceiver]
 */
class WifiLoginWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val stateStore = AppStateStore(context.applicationContext)
        for (appWidgetId in appWidgetIds) {
            updateWidget(context.applicationContext, appWidgetManager, appWidgetId, stateStore)
        }
    }

    companion object {
        fun updateAllWidgets(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val component = ComponentName(appContext, WifiLoginWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return
            val stateStore = AppStateStore(appContext)
            for (id in ids) {
                updateWidget(appContext, manager, id, stateStore)
            }
        }

        private fun updateWidget(
            context: Context,
            manager: AppWidgetManager,
            widgetId: Int,
            stateStore: AppStateStore
        ) {
            val status = stateStore.getLastStatus()
            val updatedMs = stateStore.getLastUpdatedMs()
            val timeText = if (updatedMs > 0L) {
                SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(updatedMs))
            } else {
                "Tap Sign in"
            }
            val maskedUser = stateStore.getMaskedUsername()
            val isConnected = status == LoginStatus.CONNECTED

            val actionText = when (status) {
                LoginStatus.CONNECTED -> "Sign out"
                LoginStatus.LOGGING_IN -> "…"
                LoginStatus.LOGGING_OUT -> "…"
                else -> "Sign in"
            }
            val actionBroadcast = if (isConnected) {
                WifiWidgetActionReceiver.ACTION_LOGOUT
            } else {
                WifiWidgetActionReceiver.ACTION_LOGIN
            }
            val actionBg = if (isConnected) {
                R.drawable.bg_widget_button_secondary
            } else {
                R.drawable.bg_widget_button_primary
            }
            val actionTextColor = ContextCompat.getColor(
                context,
                if (isConnected) R.color.widget_on_secondary_container else R.color.widget_on_primary
            )

            val views = RemoteViews(context.packageName, R.layout.widget_wifi_login).apply {
                setTextViewText(R.id.widgetStatusText, status.label)
                setTextViewText(R.id.widgetSubtitleText, "$maskedUser • $timeText")
                setImageViewResource(R.id.widgetStatusDot, statusDotDrawable(status))

                setTextViewText(R.id.widgetBtnAction, actionText)
                setTextColor(R.id.widgetBtnAction, actionTextColor)
                setInt(R.id.widgetBtnAction, "setBackgroundResource", actionBg)
                setOnClickPendingIntent(
                    R.id.widgetBtnAction,
                    actionIntent(context, actionBroadcast, if (isConnected) 12 else 11)
                )

                val openAppIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                setOnClickPendingIntent(
                    R.id.widgetRoot,
                    PendingIntent.getActivity(
                        context,
                        10,
                        openAppIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )

                setOnClickPendingIntent(
                    R.id.widgetBtnRefresh,
                    actionIntent(context, WifiWidgetActionReceiver.ACTION_REFRESH, 13)
                )
            }

            manager.updateAppWidget(widgetId, views)
        }

        private fun actionIntent(context: Context, action: String, requestCode: Int): PendingIntent {
            val intent = Intent(context, WifiWidgetActionReceiver::class.java).apply {
                this.action = action
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun statusDotDrawable(status: LoginStatus): Int = when (status) {
            LoginStatus.CONNECTED -> R.drawable.bg_status_dot_connected
            LoginStatus.LOGGING_IN, LoginStatus.LOGGING_OUT, LoginStatus.PORTAL_DETECTED ->
                R.drawable.bg_status_dot_busy
            LoginStatus.AUTH_ERROR, LoginStatus.ERROR -> R.drawable.bg_status_dot_error
            else -> R.drawable.bg_status_dot_idle
        }
    }
}
