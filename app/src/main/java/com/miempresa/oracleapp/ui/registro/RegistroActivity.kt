package com.miempresa.oracleapp.ui.registro

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.miempresa.oracleapp.databinding.ActivityRegistroBinding
import com.miempresa.oracleapp.ui.login.LoginActivity

class RegistroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistroBinding
    private val viewModel: RegistroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        observarEstado()
        configurarBotones()
    }

    private fun configurarBotones() {
        binding.btnRegistrar.setOnClickListener {
            val nombre = binding.etNombre.text.toString()
            val username = binding.etUsername.text.toString()
            val password = binding.etPassword.text.toString()
            val confirmar = binding.etConfirmarPassword.text.toString()
            viewModel.registrar(username, password, confirmar, nombre)
        }

        binding.tvIniciarSesion.setOnClickListener {
            finish() // Regresa a la pantalla de login
        }
    }

    private fun observarEstado() {
        viewModel.state.observe(this) { state ->
            when (state) {
                is RegistroState.Idle -> Unit

                is RegistroState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnRegistrar.isEnabled = false
                }

                is RegistroState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    Snackbar.make(
                        binding.root,
                        "¡Cuenta creada exitosamente! Inicia sesión.",
                        Snackbar.LENGTH_LONG
                    ).show()

                    // Regresar al login después de 2 segundos
                    binding.root.postDelayed({
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    }, 2000)
                }

                is RegistroState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegistrar.isEnabled = true
                    Snackbar.make(binding.root, state.mensaje, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }
}