package ch.cluf.boilmyegg.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.widget.RemoteViews
import ch.cluf.boilmyegg.R
import ch.cluf.boilmyegg.core.TimerPlanner
import ch.cluf.boilmyegg.data.AppLocale
import ch.cluf.boilmyegg.timer.EggTimerService
import ch.cluf.boilmyegg.timer.LastTimerLauncher

/**
 * Widget écran d'accueil 2x1 : affiche le dernier type de cuisson (et sa durée)
 * et démarre le minuteur en un tap sans ouvrir l'application. Sans dernier
 * minuteur, le tap ouvre l'application.
 */
class EggTimerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val views = buildRemoteViews(context)
        for (appWidgetId in appWidgetIds) {
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    companion object {
        private const val REQUEST_CODE_START = 10

        fun updateAll(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext) ?: return
            val ids = manager.getAppWidgetIds(
                ComponentName(appContext, EggTimerWidgetProvider::class.java),
            )
            if (ids.isEmpty()) return
            val views = buildRemoteViews(appContext)
            for (id in ids) {
                manager.updateAppWidget(id, views)
            }
        }

        private fun buildRemoteViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_egg_timer)
            val localized = AppLocale.localizedContext(context)
            val plan = LastTimerLauncher.plan(localized)
            if (plan != null) {
                views.setTextViewText(
                    R.id.widget_title,
                    localized.getString(plan.doneness.labelRes),
                )
                views.setTextViewText(
                    R.id.widget_subtitle,
                    TimerPlanner.formatTime(plan.durationSeconds),
                )
                views.setTextViewText(R.id.widget_action, localized.getString(R.string.widget_start))
                val startPendingIntent = PendingIntent.getForegroundService(
                    context,
                    REQUEST_CODE_START,
                    EggTimerService.startIntent(
                        context,
                        plan.durationSeconds * 1000L,
                        plan.label,
                    ),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                views.setOnClickPendingIntent(R.id.widget_action, startPendingIntent)
                views.setOnClickPendingIntent(
                    R.id.widget_root,
                    LastTimerLauncher.openAppPendingIntent(context),
                )
            } else {
                views.setTextViewText(R.id.widget_title, localized.getString(R.string.app_name))
                views.setTextViewText(
                    R.id.widget_subtitle,
                    localized.getString(R.string.widget_no_last_timer),
                )
                views.setTextViewText(R.id.widget_action, localized.getString(R.string.widget_open_app))
                val openPendingIntent = LastTimerLauncher.openAppPendingIntent(context)
                views.setOnClickPendingIntent(R.id.widget_action, openPendingIntent)
                views.setOnClickPendingIntent(R.id.widget_root, openPendingIntent)
            }
            return views
        }
    }
}
