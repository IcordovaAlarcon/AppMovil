package com.miempresa.oracleapp.ui.detalle

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miempresa.oracleapp.model.Producto
import com.miempresa.oracleapp.network.RetrofitClient
import kotlinx.coroutines.launch

sealed class DetalleState {
    object Loading : DetalleState()
    data class Success(val producto: Producto) : DetalleState()
    data class Error(val mensaje: String) : DetalleState()
}

class DetalleViewModel : ViewModel() {

    private val _state = MutableLiveData<DetalleState>()
    val state: LiveData<DetalleState> = _state

    fun cargarProducto(id: Int) {
        _state.value = DetalleState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getProductoById(id)
                if (response.isSuccessful && response.body() != null) {
                    _state.value = DetalleState.Success(response.body()!!)
                } else {
                    _state.value = DetalleState.Error("Producto no encontrado")
                }
            } catch (e: Exception) {
                _state.value = DetalleState.Error("Sin conexión al servidor")
            }
        }
    }
}
