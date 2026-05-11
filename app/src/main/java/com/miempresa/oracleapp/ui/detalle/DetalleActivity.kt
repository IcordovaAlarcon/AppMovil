package com.miempresa.oracleapp.ui.detalle

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.google.android.material.snackbar.Snackbar
import com.miempresa.oracleapp.R
import com.miempresa.oracleapp.databinding.ActivityDetalleBinding
import com.miempresa.oracleapp.model.Producto
import java.text.NumberFormat
import java.util.Locale

class DetalleActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PRODUCTO_ID = "producto_id"
    }

    private lateinit var binding: ActivityDetalleBinding
    private val viewModel: DetalleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnAtras.setOnClickListener { finish() }

        val productoId = intent.getIntExtra(EXTRA_PRODUCTO_ID, -1)
        if (productoId == -1) {
            finish()
            return
        }

        observarEstado()
        viewModel.cargarProducto(productoId)
    }

    private fun observarEstado() {
        viewModel.state.observe(this) { state ->
            when (state) {
                is DetalleState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }

                is DetalleState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    mostrarProducto(state.producto)
                }

                is DetalleState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Snackbar.make(binding.root, state.mensaje, Snackbar.LENGTH_LONG)
                        .setAction("Reintentar") { viewModel.cargarProducto(
                            intent.getIntExtra(EXTRA_PRODUCTO_ID, -1)
                        )}
                        .show()
                }
            }
        }
    }

    private fun mostrarProducto(p: Producto) {
        binding.tvNombre.text = p.nombre
        binding.tvTipo.text = p.tipoMueble ?: ""
        binding.tvPrecio.text = formatearPrecio(p.precio)
        binding.tvReferencia.text = p.referencia
        binding.tvMaterial.text = p.material ?: "-"
        binding.tvColor.text = p.color ?: "-"
        binding.tvDimensiones.text = formatearDimensiones(p.dimAltoCm, p.dimAnchoCm, p.dimProfCm)
        binding.tvPeso.text = formatearPeso(p.pesoGramos)

        if (!p.descripcion.isNullOrBlank()) {
            binding.labelDescripcion.visibility = View.VISIBLE
            binding.tvDescripcion.visibility = View.VISIBLE
            binding.tvDescripcion.text = p.descripcion
        }

        if (!p.fotoUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(p.fotoUrl)
                .transition(DrawableTransitionOptions.withCrossFade())
                .placeholder(R.drawable.ic_mueble_placeholder)
                .error(R.drawable.ic_mueble_placeholder)
                .centerCrop()
                .into(binding.ivProducto)
        } else {
            binding.ivProducto.setImageResource(R.drawable.ic_mueble_placeholder)
        }
    }

    private fun formatearPrecio(precio: Double): String {
        val format = NumberFormat.getNumberInstance(Locale("es", "GT"))
        return "Q${format.format(precio)}"
    }

    private fun formatearDimensiones(alto: Double, ancho: Double, prof: Double): String {
        fun fmt(v: Double) = if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
        return "${fmt(alto)} × ${fmt(ancho)} × ${fmt(prof)}"
    }

    private fun formatearPeso(gramos: Int): String {
        return if (gramos >= 1000) "${gramos / 1000.0} kg" else "$gramos g"
    }
}
