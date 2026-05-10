package com.miempresa.oracleapp.ui.catalogo

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.miempresa.oracleapp.R
import com.miempresa.oracleapp.databinding.ItemdestacadoBinding
import com.miempresa.oracleapp.model.Producto
import java.text.NumberFormat
import java.util.Locale

class DestacadosAdapter(
    private val onClick: (Producto) -> Unit
) : ListAdapter<Producto, DestacadosAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemdestacadoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemdestacadoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(producto: Producto) {
            binding.tvCategoria.text = producto.tipoMueble ?: "General"
            binding.tvNombre.text = producto.nombre
            binding.tvPrecio.text = formatearPrecio(producto.precio)

            // Cargar imagen con Glide
            if (!producto.fotoUrl.isNullOrEmpty()) {
                Glide.with(binding.root.context)
                    .load(producto.fotoUrl)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .placeholder(R.drawable.ic_mueble_placeholder)
                    .error(R.drawable.ic_mueble_placeholder)
                    .centerCrop()
                    .into(binding.ivProducto)
            } else {
                binding.ivProducto.setImageResource(R.drawable.ic_mueble_placeholder)
            }

            binding.root.setOnClickListener { onClick(producto) }
        }
    }

    private fun formatearPrecio(precio: Double): String {
        val format = NumberFormat.getNumberInstance(Locale("es", "GT"))
        return "Q${format.format(precio)}"
    }

    class DiffCallback : DiffUtil.ItemCallback<Producto>() {
        override fun areItemsTheSame(oldItem: Producto, newItem: Producto) =
            oldItem.productoId == newItem.productoId
        override fun areContentsTheSame(oldItem: Producto, newItem: Producto) =
            oldItem == newItem
    }
}