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
import com.example.tfg_uax_sergio_perez_2026.data.Tarea
import com.example.tfg_uax_sergio_perez_2026.data.TareaAlumno
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityCursoTareasFragmentBinding
import com.example.tfg_uax_sergio_perez_2026.databinding.ItemExamenTareaBinding
import kotlinx.coroutines.launch

class CursoTareasFragment : Fragment() {

    private var _binding: ActivityCursoTareasFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var cursoId: Int = -1
    private val tareasSeleccionadas = mutableListOf<Tarea>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = ActivityCursoTareasFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
        cursoId = arguments?.getInt(ARG_CURSO_ID) ?: -1

        binding.rvTareas.layoutManager = LinearLayoutManager(requireContext())

        binding.btnNuevaTarea.setOnClickListener { showAddTareaDialog() }
        binding.btnEliminar.setOnClickListener { deleteSelectedTareas() }

        refreshTareas()

    }

    //Carga lista de tareas desde la base de datos

    private fun refreshTareas() {
        lifecycleScope.launch {
            val tareas = db.appDao().getTareasByCursoId(cursoId)
            binding.rvTareas.adapter = TareaAdapter(tareas, { tarea ->

                // Al hacer click se abre la pantalla de edicion de tarea
                val intent = Intent(requireContext(), TareaActivity::class.java)
                intent.putExtra("TAREA_ID", tarea.id)
                startActivity(intent)
            }, { tarea, isChecked ->
                // actualiza el conjunto de tareas seleccionadas
                if (isChecked) tareasSeleccionadas.add(tarea) else tareasSeleccionadas.remove(tarea)
            })
        }
    }

    //Muestra cuadro de dialogo para añadir tarea

    private fun showAddTareaDialog() {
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
            .setTitle("Añadir Tarea")
            .setView(layout)
            .setPositiveButton("Guardar") { _, _ ->
                val fecha = inputFecha.text.toString()
                val titulo = inputTitulo.text.toString()
                val descripcion = inputDescripcion.text.toString()
                if (titulo.isNotEmpty()) {
                    lifecycleScope.launch {
                        // Guarda la tarea en la tabla general
                        val tareaId = db.appDao().insertTarea(
                            Tarea(
                                cursoId = cursoId,
                                fecha = fecha,
                                titulo = titulo,
                                descripcion = descripcion
                            )
                        )

                        // Busca todos los alumnos del curso
                        val alumnos = db.appDao().getAlumnosByCursoId(cursoId)

                        //Crea una entrada de tarea (completed = false)
                        alumnos.forEach { alumno ->
                            db.appDao().insertTareaAlumno(
                                TareaAlumno(
                                    alumnoId = alumno.id,
                                    tareaId = tareaId.toInt(),
                                    completada = false
                                )
                            )
                        }
                        refreshTareas()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    //Borra las tareas seleccionadas.

    private fun deleteSelectedTareas() {
        lifecycleScope.launch {
            tareasSeleccionadas.forEach { db.appDao().deleteTarea(it) }
            tareasSeleccionadas.clear()
            refreshTareas()

        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    //Adaptador para la lista de tareas
    class TareaAdapter(
        private val tareas: List<Tarea>,
        private val onClick: (Tarea) -> Unit,
        private val onCheck: (Tarea, Boolean) -> Unit
    ) : RecyclerView.Adapter<TareaAdapter.ViewHolder>() {
        class ViewHolder(val binding: ItemExamenTareaBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b =
                ItemExamenTareaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val tarea = tareas[position]
            holder.binding.tvTitulo.text = tarea.titulo
            holder.binding.tvFecha.text = tarea.fecha
            holder.binding.checkbox.setOnCheckedChangeListener(null)
            holder.binding.checkbox.isChecked = false
            holder.binding.checkbox.setOnCheckedChangeListener { _, isChecked ->
                onCheck(
                    tarea,
                    isChecked
                )
            }
            holder.binding.root.setOnClickListener { onClick(tarea) }
        }

        override fun getItemCount() = tareas.size
    }

    companion object {
        private const val ARG_CURSO_ID = "curso_id"
        fun newInstance(cursoId: Int)= CursoTareasFragment().apply{

            arguments = Bundle().apply { putInt(ARG_CURSO_ID, cursoId) }
        }
    }
}





