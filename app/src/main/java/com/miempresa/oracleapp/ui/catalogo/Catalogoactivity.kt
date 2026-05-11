package com.miempresa.oracleapp.ui.catalogo

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.miempresa.oracleapp.R
import com.miempresa.oracleapp.databinding.ActivitycatalogoBinding
import com.miempresa.oracleapp.network.SessionManager
import com.miempresa.oracleapp.ui.detalle.DetalleActivity
import com.miempresa.oracleapp.ui.login.LoginActivity

class CatalogoActivity : AppCompatActivity() {

    private lateinit var binding: ActivitycatalogoBinding
    private val viewModel: CatalogoViewModel by viewModels()

    private lateinit var destacadosAdapter: DestacadosAdapter
    private lateinit var catalogoAdapter: CatalogoAdapter

    private val categorias = listOf("Todos", "Sala", "Comedor", "Dormitorio", "Oficina", "Exterior")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitycatalogoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarUI()
        configurarCategorias()
        configurarRecyclerViews()
        observarEstado()

        viewModel.cargarProductos()
    }

    private fun configurarUI() {
        // Ocultar ActionBar por defecto
        supportActionBar?.hide()

        // Botón logout
        binding.btnPerfil.setOnClickListener {
            SessionManager.cerrarSesion()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // Swipe to refresh
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.cargarProductos()
        }
        binding.swipeRefresh.setColorSchemeColors(
            getColor(R.color.dorado)
        )
    }

    private fun configurarCategorias() {
        categorias.forEach { categoria ->
            val chip = Chip(this).apply {
                text = categoria
                isCheckable = true
                isChecked = categoria == "Todos"
                setChipBackgroundColorResource(R.color.chip_selector)
                setTextColor(getColorStateList(R.color.chip_text_selector))
                chipCornerRadius = 50f
                setOnClickListener {
                    // Desmarcar todos
                    binding.chipGroupCategorias.clearCheck()
                    isChecked = true
                    viewModel.filtrarPorCategoria(categoria)
                }
            }
            binding.chipGroupCategorias.addView(chip)
        }
    }

    private fun configurarRecyclerViews() {
        // Destacados - horizontal
        destacadosAdapter = DestacadosAdapter { producto ->
            abrirDetalle(producto.productoId)
        }
        binding.rvDestacados.apply {
            layoutManager = LinearLayoutManager(
                this@CatalogoActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = destacadosAdapter
        }

        // Catálogo - grid 2 columnas
        catalogoAdapter = CatalogoAdapter { producto ->
            abrirDetalle(producto.productoId)
        }
        binding.rvCatalogo.apply {
            layoutManager = GridLayoutManager(this@CatalogoActivity, 2)
            adapter = catalogoAdapter
        }
    }

    private fun observarEstado() {
        viewModel.state.observe(this) { state ->
            when (state) {
                is CatalogoState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.contentLayout.visibility = View.GONE
                }

                is CatalogoState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.contentLayout.visibility = View.VISIBLE
                    binding.swipeRefresh.isRefreshing = false

                    // Actualizar destacados (primeros 3)
                    destacadosAdapter.submitList(viewModel.getDestacados())

                    // Actualizar catálogo
                    catalogoAdapter.submitList(state.productos)

                    // Mostrar contador
                    binding.tvContadorProductos.text = "${state.productos.size} productos"
                }

                is CatalogoState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                    Snackbar.make(binding.root, state.mensaje, Snackbar.LENGTH_LONG)
                        .setAction("Reintentar") { viewModel.cargarProductos() }
                        .setBackgroundTint(getColor(R.color.dorado))
                        .setTextColor(getColor(R.color.negro))
                        .show()
                }
            }
        }
    }

    private fun abrirDetalle(productoId: Int) {
        val intent = Intent(this, DetalleActivity::class.java)
            .putExtra(DetalleActivity.EXTRA_PRODUCTO_ID, productoId)
        startActivity(intent)
    }
}