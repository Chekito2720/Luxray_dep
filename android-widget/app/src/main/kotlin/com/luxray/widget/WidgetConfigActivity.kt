package com.luxray.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.luxray.widget.databinding.ActivityWidgetConfigBinding

class WidgetConfigActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWidgetConfigBinding
    private var widgetId = AppWidgetManager.INVALID_APPWIDGET_ID
    private lateinit var prefs: WidgetPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWidgetConfigBinding.inflate(layoutInflater)
        setContentView(binding.root)

        widgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        setResult(Activity.RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
        prefs = WidgetPreferences(this)
        binding.configSeekbar.progress = prefs.transparency(widgetId)
        updatePreview(binding.configSeekbar.progress)

        binding.configSeekbar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                updatePreview(progress)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })

        binding.buttonSave.setOnClickListener {
            prefs.saveTransparency(widgetId, binding.configSeekbar.progress)
            val intent = Intent(this, LuxRayWidgetProvider::class.java)
                .setAction(LuxRayWidgetProvider.ACTION_CONFIG_SAVED)
                .putExtra(LuxRayWidgetProvider.EXTRA_WIDGET_ID, widgetId)
            sendBroadcast(intent)
            setResult(Activity.RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
            finish()
        }
    }

    private fun updatePreview(value: Int) {
        binding.configValue.text = getString(R.string.config_title) + ": $value%"
        val level = Math.round(value / 10f).coerceIn(0, 10)
        val backgrounds = arrayOf(
            R.drawable.widget_bg_0, R.drawable.widget_bg_1, R.drawable.widget_bg_2,
            R.drawable.widget_bg_3, R.drawable.widget_bg_4, R.drawable.widget_bg_5,
            R.drawable.widget_bg_6, R.drawable.widget_bg_7, R.drawable.widget_bg_8,
            R.drawable.widget_bg_9, R.drawable.widget_bg_10
        )
        binding.configPreview.setBackgroundResource(backgrounds[level])
    }
}
