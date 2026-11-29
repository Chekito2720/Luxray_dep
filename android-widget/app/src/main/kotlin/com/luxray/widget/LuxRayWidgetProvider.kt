package com.luxray.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class LuxRayWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_REFRESH, ACTION_CONFIG_SAVED -> {
                val id = intent.getIntExtra(EXTRA_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                if (id != AppWidgetManager.INVALID_APPWIDGET_ID) refresh(context, intArrayOf(id))
            }
            else -> super.onReceive(context, intent)
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        refresh(context, appWidgetIds)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val prefs = WidgetPreferences(context)
        appWidgetIds.forEach(prefs::delete)
        super.onDeleted(context, appWidgetIds)
    }

    private fun refresh(context: Context, ids: IntArray) {
        val pendingResult = goAsync()
        scope.launch {
            try {
                val snapshot = WidgetRepository.refresh(context)
                WidgetPreferences(context).saveSnapshot(WidgetRepository.toJson(snapshot))
                val manager = AppWidgetManager.getInstance(context)
                ids.forEach { updateWidget(context, manager, it, snapshot) }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun updateWidget(
        context: Context,
        manager: AppWidgetManager,
        id: Int,
        snapshot: WidgetSnapshot
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget)
        val prefs = WidgetPreferences(context)

        try {
            views.setInt(R.id.widget_root, "setBackgroundResource", prefs.backgroundRes(id))
        } catch (ex: Exception) {
            views.setInt(R.id.widget_root, "setBackgroundColor",
                Color.argb(prefs.alpha(id), 0x12, 0x18, 0x20))
        }

        val hora = SimpleDateFormat("HH:mm", Locale.getDefault()).format(snapshot.updatedAt)
        views.setTextViewText(R.id.widget_title, context.getString(R.string.widget_label))
        views.setTextViewText(
            R.id.widget_subtitle,
            if (snapshot.error == null) "Actualizado $hora" else snapshot.error
        )

        views.setOnClickPendingIntent(R.id.widget_refresh, broadcastIntent(context, id, ACTION_REFRESH))
        views.setOnClickPendingIntent(R.id.widget_settings, settingsIntent(context, id))

        views.removeAllViews(R.id.widget_items)
        if (snapshot.items.isEmpty()) {
            views.setViewVisibility(R.id.widget_empty, View.VISIBLE)
            views.setTextViewText(
                R.id.widget_empty,
                snapshot.error ?: context.getString(R.string.empty_widget)
            )
        } else {
            views.setViewVisibility(R.id.widget_empty, View.GONE)
            snapshot.items.forEachIndexed { index, item ->
                val fila = RemoteViews(context.packageName, R.layout.widget_item)
                fila.setTextViewText(R.id.item_title, item.leccionTitulo)
                fila.setTextViewText(R.id.item_meta, "${item.cursoTitulo} · ${item.estado}")
                fila.setOnClickPendingIntent(R.id.item_root, lessonIntent(context, id, index, item))
                views.addView(R.id.widget_items, fila)
            }
        }
        manager.updateAppWidget(id, views)
    }

    private fun broadcastIntent(context: Context, id: Int, action: String): PendingIntent {
        val intent = Intent(context, LuxRayWidgetProvider::class.java)
            .setAction(action)
            .putExtra(EXTRA_WIDGET_ID, id)
        return PendingIntent.getBroadcast(
            context, id + 1000, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun settingsIntent(context: Context, id: Int): PendingIntent {
        val intent = Intent(context, WidgetConfigActivity::class.java)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        return PendingIntent.getActivity(
            context, id + 2000, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun lessonIntent(
        context: Context,
        widgetId: Int,
        index: Int,
        item: PendingActivity
    ): PendingIntent {
        val intent = Intent(context, LessonActivity::class.java)
            .putExtra(EXTRA_LECCION_ID, item.leccionId)
            .putExtra(EXTRA_CURSO_ID, item.cursoId)
            .putExtra(EXTRA_TITULO, item.leccionTitulo)
            .putExtra(EXTRA_ESTADO, item.estado)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(
            context, widgetId * 100 + index, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val ACTION_REFRESH = "com.luxray.widget.REFRESH"
        const val ACTION_CONFIG_SAVED = "com.luxray.widget.CONFIG_SAVED"
        const val EXTRA_WIDGET_ID = "com.luxray.widget.WIDGET_ID"
        const val EXTRA_LECCION_ID = "leccionId"
        const val EXTRA_CURSO_ID = "cursoId"
        const val EXTRA_TITULO = "titulo"
        const val EXTRA_ESTADO = "estado"

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}
