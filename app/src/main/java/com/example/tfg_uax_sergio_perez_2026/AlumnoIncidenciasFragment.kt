package com.example.tfg_uax_sergio_perez_2026

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tfg_uax_sergio_perez_2026.data.AppDatabase
import com.example.tfg_uax_sergio_perez_2026.data.Incidencia
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityAlumnoIncidenciasFragmentBinding
import com.google.android.material.snackbar.Snackbar
import com.example.tfg_uax_sergio_perez_2026.databinding.ItemExamenTareaBinding
import kotlinx.coroutines.launch

class AlumnoIncidenciasFragment : Fragment() {
    private var _binding: ActivityAlumnoIncidenciasFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var alumnoId: Int = -1

    // lista de incidencias marcadas
    private val incidenciasSeleccionadas = mutableListOf<Incidencia>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = ActivityAlumnoIncidenciasFragmentBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
        alumnoId = arguments?.getInt(ARG_ALUMNO_ID) ?: -1

        binding.rvIncidencias.layoutManager = LinearLayoutManager(requireContext())

        //Añade nuevas incidencias o borra seleccionadas
        binding.btnAnadirIncidencia.setOnClickListener { showNewIncidenciaDialog() }
        binding.btnEliminar.setOnClickListener { deleteIncidenciaSeleccionada() }

        refreshIncidencias()
    }

    private fun refreshIncidencias() {
        lifecycleScope.launch {
            val incidencias = db.appDao().getIncidenciasByAlumnoId(alumnoId)
            binding.rvIncidencias.adapter = IncidenciaAdapter(incidencias, { incidencia ->
                // Al pulsar en una incidencia se abre la pantalla de edicion (IncidenciaActivity
                val intent = Intent(requireContext(), IncidenciaActivity::class.java)
                intent.putExtra("INCIDENCIA_ID", incidencia.id)
                startActivity(intent)
            }, { incidencia, isChecked ->
                //gestiona seleccion para borrado
                if (isChecked) incidenciasSeleccionadas.add(incidencia) else incidenciasSeleccionadas.remove(incidencia)
        })
        }
    }

    //cuadro dialogo crear incidencia

    private fun showNewIncidenciaDialog() {
        val context = requireContext()
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
        }
        val etFecha = EditText(context).apply { hint = "Fecha (dd/mm/aaa)" }
        val etTitulo = EditText(context).apply { hint = "Titulo" }
        val etDescripcion = EditText(context).apply { hint = "Descripción" }
        layout.addView(etFecha); layout.addView(etTitulo); layout.addView(etDescripcion)

        AlertDialog.Builder(context)
            .setTitle("Nueva incidencia de Alumno")
            .setView(layout)
            .setPositiveButton("Guardar") { _, _ ->
                val fecha = etFecha.text.toString()
                val titulo = etTitulo.text.toString()
                val descripcion = etDescripcion.text.toString()
                if(titulo.isNotEmpty() && descripcion.isNotEmpty()){
                    lifecycleScope.launch {
                        db.appDao().insertIncidencia(Incidencia(
                            fecha = fecha,
                            titulo = titulo,
                            descripcion = descripcion,
                            tipo = "STUDENT",
                            alumnoId = alumnoId
                        ))
                        refreshIncidencias()
                    }
                }
    }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    //Borra de la base de datos las incidencias marcadas
    private fun deleteIncidenciaSeleccionada() {
        lifecycleScope.launch {
            incidenciasSeleccionadas.forEach { db.appDao().deleteIncidencia(it) }
        incidenciasSeleccionadas.clear()
        refreshIncidencias()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    //Adaptador para mostrar la lista de incidencias con checkbox

    class IncidenciaAdapter(
        private val list: List<Incidencia>,
        private val onClick: (Incidencia) -> Unit,
        private val onCheck: (Incidencia, Boolean) -> Unit
    ) : RecyclerView.Adapter<IncidenciaAdapter.ViewHolder>() {

        class ViewHolder(val binding: ItemExamenTareaBinding) : RecyclerView.ViewHolder(binding.root)
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemExamenTareaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = list[position]
            holder.binding.tvTitulo.text = item.titulo
            holder.binding.tvFecha.text = item.fecha
            holder.binding.checkbox.setOnCheckedChangeListener(null)
            holder.binding.checkbox.isChecked = false
            holder.binding.checkbox.setOnCheckedChangeListener { _, isChecked ->
                onCheck(
                    item,
                    isChecked
                )
            }
            holder.binding.root.setOnClickListener { onClick(item) }
        }
        override fun getItemCount() = list.size

    }

    companion object {
        private const val ARG_ALUMNO_ID = "alumno_id"
        fun newInstance(alumnoId: Int): AlumnoIncidenciasFragment = AlumnoIncidenciasFragment().apply {
            arguments = Bundle().apply { putInt(ARG_ALUMNO_ID, alumnoId) }
        }
    }




}