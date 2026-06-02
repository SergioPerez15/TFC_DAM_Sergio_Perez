package com.example.tfg_uax_sergio_perez_2026


import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.tfg_uax_sergio_perez_2026.databinding.ItemInformeBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
class InformeAdapter (

    private val files: List<File>,
    private val onClick: (File) -> Unit,
    private val onCheck: (File, Boolean) -> Unit
    ) : RecyclerView.Adapter<InformeAdapter.ViewHolder>() {

        class ViewHolder(val binding: ItemInformeBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemInformeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val file = files[position]
        holder.binding.tvNombreInforme.text = file.name

        //Formatea la fecha de ultima modificacion del archivo
        val fecha = Date(file.lastModified())
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        holder.binding.tvInformeFecha.text = sdf.format(fecha)

        holder.binding.cbInforme.setOnCheckedChangeListener(null)
        holder.binding.cbInforme.isChecked = file.exists()

        holder.binding.cbInforme.setOnCheckedChangeListener { _, isChecked ->
            onCheck(file, isChecked)
        }

        holder.binding.root.setOnClickListener { onClick(file) }


}

    override fun getItemCount()=
        files.size

}