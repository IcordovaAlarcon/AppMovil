package com.miempresa.oracleapp.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.miempresa.oracleapp.databinding.ActivityloginBinding
import com.miempresa.oracleapp.network.SessionManager
import com.miempresa.oracleapp.ui.catalogo.CatalogoActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityloginBinding
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Si ya hay sesión activa, ir directo al catálogo
        if (SessionManager.estaLogueado()) {
            irAlCatalogo()
            return
        }

        binding = ActivityloginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        observarEstado()
        configurarBotones()
    }

    private fun configurarBotones() {
        binding.btnLogin.setOnClickListener {
            val usuario = binding.etUsuario.text.toString()
            val password = binding.etPassword.text.toString()
            viewModel.login(usuario, password)
        }
        binding.tvRegistrarse.setOnClickListener {
            startActivity(Intent(this, com.miempresa.oracleapp.ui.registro.RegistroActivity::class.java))
        }
    }

    private fun observarEstado() {
        viewModel.state.observe(this) { state ->
            when (state) {
                is LoginState.Idle -> Unit

                is LoginState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnLogin.isEnabled = false
                }

                is LoginState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    irAlCatalogo()
                }

                is LoginState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    Snackbar.make(binding.root, state.mensaje, Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun irAlCatalogo() {
        startActivity(Intent(this, CatalogoActivity::class.java))
        finish()
    }
}