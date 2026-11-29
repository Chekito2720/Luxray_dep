package com.luxray.widget

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.luxray.widget.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        actualizarEstado()

        binding.buttonOpenWeb.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(LuxRayApi.FRONTEND)))
        }
        binding.buttonSignOut.setOnClickListener {
            TokenStore.clear(this)
            actualizarEstado()
        }
    }

    private fun actualizarEstado() {
        val activo = TokenStore.get(this) != null
        binding.mainStatus.text = if (activo) {
            "Sesión activa. Añade el widget «${getString(R.string.widget_label)}» desde la pantalla de inicio."
        } else {
            "Sin sesión. Vuelve a iniciar sesión para que el widget pueda consultar tus actividades."
        }
    }
}
