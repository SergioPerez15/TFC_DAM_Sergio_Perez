package com.example.tfg_uax_sergio_perez_2026

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.tfg_uax_sergio_perez_2026.data.AnoEscolar
import com.example.tfg_uax_sergio_perez_2026.data.Colegio
import com.example.tfg_uax_sergio_perez_2026.data.Curso
import com.example.tfg_uax_sergio_perez_2026.databinding.ItemHomeTreeBinding

//Adaptador para el recycleView de la pantalla Home
class HomeAdapter (

    private val items: List<TreeItem>,
    private val onAnoClick: (AnoEscolar) -> Unit,
    private val onColegioClick: (Colegio) -> Unit,
    private val onCursoClick: (Curso) -> Unit,
    private val onAddColegio: (Int) -> Unit,
    private val onAddCurso: (Int) -> Unit
) : RecyclerView.Adapter<HomeAdapter.TreeViewHolder>() {


    class TreeViewHolder(val binding: ItemHomeTreeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TreeViewHolder {
        val binding =
            ItemHomeTreeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TreeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TreeViewHolder, position: Int) {
        val item = items[position]
        val binding = holder.binding

        when (item) {
            is TreeItem.AnoItem -> {
                binding.tvNombre.text = "📅 " + item.ano.ano
                binding.tvNombre.setPadding(0, 8, 8, 8)
                binding.btnAddChild.visibility = View.VISIBLE
                binding.btnAddChild.text = "+ Centro"
                binding.btnAddChild.setOnClickListener { onAddColegio(item.ano.id) }
                binding.root.setOnClickListener { onAnoClick(item.ano) }
            }

            is TreeItem.ColegioItem -> {
                binding.tvNombre.text = "    🏫 " + item.colegio.nombre
                binding.tvNombre.setPadding(0, 8, 8, 8)
                binding.btnAddChild.visibility = View.VISIBLE
                binding.btnAddChild.text = "+ Curso"
                binding.btnAddChild.setOnClickListener { onAddCurso(item.colegio.id) }
                binding.root.setOnClickListener { onColegioClick(item.colegio) }
            }

            is TreeItem.CursoItem -> {
                binding.tvNombre.text = "        📖 " + item.curso.nombre
                binding.tvNombre.setPadding(0, 8, 8, 8)
                binding.btnAddChild.visibility = View.GONE
                binding.root.setOnClickListener { onCursoClick(item.curso) }
            }
        }
    }

    override fun getItemCount() = items.size

}



