package com.luxray.widget

import android.content.Context

private const val PREFS = "luxray_widget_prefs"
private const val DEFAULT_TRANSPARENCY = 70
private const val SNAPSHOT = "snapshot"

/** Ajustes por widget y última instantánea de datos mostrada. */
class WidgetPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun transparency(appWidgetId: Int): Int =
        prefs.getInt("transparency_$appWidgetId", DEFAULT_TRANSPARENCY).coerceIn(0, 100)

    fun saveTransparency(appWidgetId: Int, value: Int) {
        prefs.edit().putInt("transparency_$appWidgetId", value.coerceIn(0, 100)).apply()
    }

    /** 0 = totalmente transparente, 10 = totalmente opaco. */
    fun backgroundLevel(appWidgetId: Int): Int =
        Math.round(transparency(appWidgetId) / 10f).coerceIn(0, 10)

    fun backgroundRes(appWidgetId: Int): Int {
        val names = arrayOf(
            R.drawable.widget_bg_0, R.drawable.widget_bg_1, R.drawable.widget_bg_2,
            R.drawable.widget_bg_3, R.drawable.widget_bg_4, R.drawable.widget_bg_5,
            R.drawable.widget_bg_6, R.drawable.widget_bg_7, R.drawable.widget_bg_8,
            R.drawable.widget_bg_9, R.drawable.widget_bg_10
        )
        return names[backgroundLevel(appWidgetId)]
    }

    fun alpha(appWidgetId: Int): Int = (transparency(appWidgetId) * 255 / 100f).toInt()

    fun saveSnapshot(json: String) = prefs.edit().putString(SNAPSHOT, json).apply()

    fun snapshot(): String? = prefs.getString(SNAPSHOT, null)

    fun delete(appWidgetId: Int) {
        prefs.edit().remove("transparency_$appWidgetId").apply()
    }
}
