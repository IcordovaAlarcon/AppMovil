package com.miempresa.oracleapp.ui.registro

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miempresa.oracleapp.model.RegistroRequest
import com.miempresa.oracleapp.network.RetrofitClient
import kotlinx.coroutines.launch

sealed class RegistroState {
    object Idle : RegistroState()
    object Loading : RegistroState()
    object Success : RegistroState()
    data class Error(val mensaje: String) : RegistroState()
}

class RegistroViewModel : ViewModel() {

    private val _state = MutableLiveData<RegistroState>(RegistroState.Idle)
    val state: LiveData<RegistroState> = _state

    fun registrar(username: String, password: String, confirmar: String, nombre: String) {

        if (username.isBlank() || password.isBlank() || nombre.isBlank()) {
            _state.value = RegistroState.Error("Todos los campos son requeridos")
            return
        }

        if (username.length < 4) {
            _state.value = RegistroState.Error("El usuario debe tener al menos 4 caracteres")
            return
        }

        if (password.length < 6) {
            _state.value = RegistroState.Error("La contraseña debe tener al menos 6 caracteres")
            return
        }

        if (password != confirmar) {
            _state.value = RegistroState.Error("Las contraseñas no coinciden")
            return
        }

        _state.value = RegistroState.Loading

        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.registro(
                    RegistroRequest(
                        username = username.trim(),
                        password = password,
                        nombre = nombre.trim()
                    )
                )

                if (response.isSuccessful) {
                    _state.value = RegistroState.Success
                } else {
                    val errorMsg = when (response.code()) {
                        409 -> "El nombre de usuario ya está en uso"
                        400 -> "Datos inválidos, verifica los campos"
                        500 -> "Error en el servidor"
                        else -> "Error ${response.code()}"
                    }
                    _state.value = RegistroState.Error(errorMsg)
                }
            } catch (e: Exception) {
                _state.value = RegistroState.Error("No se pudo conectar al servidor")
            }
        }
    }
}