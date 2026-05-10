package com.miempresa.oracleapp.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miempresa.oracleapp.model.LoginRequest
import com.miempresa.oracleapp.network.RetrofitClient
import com.miempresa.oracleapp.network.SessionManager
import kotlinx.coroutines.launch

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val nombre: String) : LoginState()
    data class Error(val mensaje: String) : LoginState()
}

class LoginViewModel : ViewModel() {

    private val _state = MutableLiveData<LoginState>(LoginState.Idle)
    val state: LiveData<LoginState> = _state

    fun login(usuario: String, password: String) {
        if (usuario.isBlank() || password.isBlank()) {
            _state.value = LoginState.Error("Por favor ingresa usuario y contraseña")
            return
        }

        _state.value = LoginState.Loading

        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.login(
                    LoginRequest(usuario.trim(), password)
                )

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    SessionManager.guardarSesion(body.token, body.nombre, body.rol)
                    _state.value = LoginState.Success(body.nombre)
                } else {
                    val errorMsg = when (response.code()) {
                        401 -> "Usuario o contraseña incorrectos"
                        403 -> "Sin permisos de acceso"
                        500 -> "Error en el servidor"
                        else -> "Error ${response.code()}"
                    }
                    _state.value = LoginState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _state.value = LoginState.Error("No se pudo conectar al servidor")
            }
        }
    }
}