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
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityCursoIncidenciasFragmentBinding
import com.example.tfg_uax_sergio_perez_2026.databinding.ItemExamenTareaBinding
import kotlinx.coroutines.launch

class CursoIncidenciasFragment : Fragment() {

    private var _binding: ActivityCursoIncidenciasFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var cursoId: Int = -1
    private val incidenciasSeleccionadas = mutableListOf<Incidencia>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = ActivityCursoIncidenciasFragmentBinding.inflate(inflater, container, false)
        return binding.root

    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
        cursoId = arguments?.getInt(ARG_CURSO_ID) ?: -1

        binding.rvIncidencias.layoutManager = LinearLayoutManager(requireContext())

        //configuracion botones
        binding.btnNuevaIncidencia.setOnClickListener { showAddIncidenciaDialog() }
        binding.btnEliminar.setOnClickListener { deleteSelectedIncidencias() }

        refreshIncidencias()

    }

    private fun refreshIncidencias() {
        lifecycleScope.launch {
            val incidencias = db.appDao().getIncidenciasByCursoId(cursoId)
            binding.rvIncidencias.adapter = IncidenciaAdapter(incidencias, { incidencia ->

                val intent = Intent(requireContext(), IncidenciaActivity::class.java)
                intent.putExtra("INCIDENCIA_ID", incidencia.id)
                startActivity(intent)
            }, { incidencia, isChecked ->
                if (isChecked) incidenciasSeleccionadas.add(incidencia) else incidenciasSeleccionadas.remove(incidencia)
            })

        }
    }

    private fun showAddIncidenciaDialog() {
        val context = requireContext()
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
        }

        val inputFecha = EditText(context).apply { hint = "Fecha (dd/mm/aaaa)" }
        val inputTitulo = EditText(context).apply { hint = "Título" }
        val inputDescripcion = EditText(context).apply { hint = "Descripción" }
        layout.addView(inputFecha); layout.addView(inputTitulo); layout.addView(inputDescripcion)

        AlertDialog.Builder(context)
            .setTitle("Añadir Incidencia")
            .setView(layout)
            .setPositiveButton("Guardar") { _, _ ->
                val fecha = inputFecha.text.toString()
                val titulo = inputTitulo.text.toString()
                val descripcion = inputDescripcion.text.toString()
                if (titulo.isNotEmpty()) {
                    lifecycleScope.launch{
                        db.appDao().insertIncidencia(Incidencia(
                            fecha = fecha,
                            titulo = titulo,
                            descripcion = descripcion,
                            tipo = "CURSO",
                            cursoId = cursoId
                        ))
                        refreshIncidencias()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()



    }

    private fun deleteSelectedIncidencias() {
        lifecycleScope.launch {
            incidenciasSeleccionadas.forEach {
                db.appDao().deleteIncidencia(it)
                incidenciasSeleccionadas.clear()
                refreshIncidencias()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    //Adaptador para la lista de incidencias
    class IncidenciaAdapter(
        private val list: List<Incidencia>,
        private val onClick: (Incidencia) -> Unit,
        private val onCheck: (Incidencia, Boolean) -> Unit)
        : RecyclerView.Adapter<IncidenciaAdapter.ViewHolder>() {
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
            holder.binding.checkbox.setOnCheckedChangeListener { _, isChecked -> onCheck(item, isChecked)}
            holder.binding.root.setOnClickListener { onClick(item) }
        }
        override fun getItemCount() = list.size
        }

    companion object {
        private const val ARG_CURSO_ID = "curso_id"
        fun newInstance(cursoId: Int)= CursoIncidenciasFragment().apply {
            arguments = Bundle().apply { putInt(ARG_CURSO_ID, cursoId) }
        }
    }
}