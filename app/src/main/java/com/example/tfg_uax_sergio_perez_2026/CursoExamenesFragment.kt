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
import com.example.tfg_uax_sergio_perez_2026.data.Examen
import com.example.tfg_uax_sergio_perez_2026.data.ExamenAlumno
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityCursoExamenesFragmentBinding
import com.example.tfg_uax_sergio_perez_2026.databinding.ItemExamenTareaBinding
import kotlinx.coroutines.launch

class CursoExamenesFragment : Fragment() {

    private var _binding: ActivityCursoExamenesFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var cursoId: Int = -1
    private val examenesSeleccionados = mutableListOf<Examen>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = ActivityCursoExamenesFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
        cursoId = arguments?.getInt(ARG_CURSO_ID) ?: -1

        binding.rvExamenes.layoutManager = LinearLayoutManager(requireContext())

        //botón para abrir el dialogo de creación de examen
        binding.btnAnadirExamen.setOnClickListener { showAddExamenDialog() }

        //botón para borrar los examenes seleccionados
        binding.btnEliminarExamen.setOnClickListener { deleteSelectedExamenes() }

        refreshExams()


    }

    //Actualiza la lista de examenes desde la ase de datos

    private fun refreshExams() {
        lifecycleScope.launch {
            val examenes = db.appDao().getExamenesByCursoId(cursoId)
            binding.rvExamenes.adapter = ExamenAdapter(examenes, { examen ->
                val intent = Intent(requireContext(), ExamenActivity::class.java)
                intent.putExtra("EXAMEN_ID", examen.id)
                startActivity(intent)
            }, { examen, isChecked ->
                //gestiona la lista de seleccionados para borrar
                if (isChecked) examenesSeleccionados.add(examen) else examenesSeleccionados.remove(
                    examen
                )

            })
        }
    }

    // Muestra un dialogo para crear un examen y lo sincroniza con todos los alumnos

    private fun showAddExamenDialog() {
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
            .setTitle("Añadir Examen")
            .setView(layout)
            .setPositiveButton("Guardar") { _, _ ->
                val fecha = inputFecha.text.toString()
                val titulo = inputTitulo.text.toString()
                val descripcion = inputDescripcion.text.toString()
                if (titulo.isNotEmpty()) {
                    lifecycleScope.launch {
                        // Inserta el examen general del curso
                        val examenId = db.appDao().insertExamen(
                            Examen(
                                cursoId = cursoId,
                                fecha = fecha,
                                titulo = titulo,
                                descripcion = descripcion
                            )
                        )

                        //Busca todos los alumnos de este curso
                        val alumnos = db.appDao().getAlumnosByCursoId(cursoId)

                        // asigna este nuevo examen a cada alumno
                        alumnos.forEach { alumno ->
                            db.appDao().insertExamenAlumno(
                                ExamenAlumno(
                                    alumnoId = alumno.id,
                                    examenId = examenId.toInt()
                                )
                            )
                        }
                        refreshExams()
                    }
                }

            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    //Elimina de la base de datos los examenes seleccionados
    private fun deleteSelectedExamenes() {
        lifecycleScope.launch {
            examenesSeleccionados.forEach {db.appDao().deleteExamen(it)}
            examenesSeleccionados.clear()
            refreshExams()
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    //Adaptador para la lista de examenes con gestion de checkboxes

    class ExamenAdapter(
        private val examenes: List<Examen>,
        private val onClick: (Examen) -> Unit,
        private val onCheck: (Examen, Boolean) -> Unit)
        : RecyclerView.Adapter<ExamenAdapter.ViewHolder>(){

            class ViewHolder(val binding: ItemExamenTareaBinding) : RecyclerView.ViewHolder(binding.root)
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemExamenTareaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val examen = examenes[position]
            holder.binding.tvTitulo.text = examen.titulo
            holder.binding.tvFecha.text = examen.fecha
            holder.binding.checkbox.setOnCheckedChangeListener(null)
            holder.binding.checkbox.isChecked = false
            holder.binding.checkbox.setOnCheckedChangeListener { _, isChecked -> onCheck(examen, isChecked) }
            holder.binding.root.setOnClickListener { onClick(examen) }
        }
        override fun getItemCount() = examenes.size

        }

    companion object{
        private const val ARG_CURSO_ID = "curso_id"
        fun newInstance(cursoId: Int)= CursoExamenesFragment().apply {
            arguments = Bundle().apply { putInt(ARG_CURSO_ID, cursoId) }
        }
    }

}