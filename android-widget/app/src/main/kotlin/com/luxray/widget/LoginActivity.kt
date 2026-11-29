package com.luxray.widget

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.luxray.widget.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (TokenStore.get(this) != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        binding.buttonLogin.setOnClickListener {
            val email = binding.inputEmail.text?.toString().orEmpty()
            val password = binding.inputPassword.text?.toString().orEmpty()
            if (email.isBlank() || password.isBlank()) {
                binding.loginStatus.text = "Escribe correo y contraseña"
                return@setOnClickListener
            }

            binding.buttonLogin.isEnabled = false
            binding.loginStatus.text = "Conectando…"
            lifecycleScope.launch {
                try {
                    TokenStore.save(this@LoginActivity, LuxRayApi.login(email, password))
                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                } catch (e: Exception) {
                    binding.loginStatus.text = e.message ?: "No se pudo iniciar sesión"
                    binding.buttonLogin.isEnabled = true
                }
            }
        }
    }
}
