package com.miempresa.oracleapp.ui.catalogo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miempresa.oracleapp.model.Producto
import com.miempresa.oracleapp.network.RetrofitClient
import kotlinx.coroutines.launch

sealed class CatalogoState {
    object Loading : CatalogoState()
    data class Success(val productos: List<Producto>) : CatalogoState()
    data class Error(val mensaje: String) : CatalogoState()
}

class CatalogoViewModel : ViewModel() {

    private val _state = MutableLiveData<CatalogoState>()
    val state: LiveData<CatalogoState> = _state

    // Lista completa sin filtrar
    private var todosLosProductos: List<Producto> = emptyList()

    // Categoría seleccionada actualmente
    private var categoriaActual: String = "Todos"

    fun cargarProductos() {
        _state.value = CatalogoState.Loading
        viewModelScope.launch {
            try {
                val response = RetrofitClient.instance.getProductos()
                if (response.isSuccessful) {
                    todosLosProductos = response.body() ?: emptyList()
                    aplicarFiltro(categoriaActual)
                } else {
                    _state.value = CatalogoState.Error("Error al cargar productos")
                }
            } catch (e: Exception) {
                _state.value = CatalogoState.Error("Sin conexión al servidor")
            }
        }
    }

    fun filtrarPorCategoria(categoria: String) {
        categoriaActual = categoria
        aplicarFiltro(categoria)
    }

    private fun aplicarFiltro(categoria: String) {
        val filtrados = if (categoria == "Todos") {
            todosLosProductos
        } else {
            todosLosProductos.filter {
                it.tipoMueble?.equals(categoria, ignoreCase = true) == true
            }
        }
        _state.value = CatalogoState.Success(filtrados)
    }

    fun getDestacados(): List<Producto> {
        return todosLosProductos.take(3)
    }
}