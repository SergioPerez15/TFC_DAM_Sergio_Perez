package com.example.tfg_uax_sergio_perez_2026

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tfg_uax_sergio_perez_2026.data.AppDatabase
import com.example.tfg_uax_sergio_perez_2026.data.Alumno
import com.example.tfg_uax_sergio_perez_2026.data.ExamenAlumno
import com.example.tfg_uax_sergio_perez_2026.data.TareaAlumno
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityCursoAlumnosFragmentBinding
import kotlinx.coroutines.launch

class CursoAlumnosFragment : Fragment(){

    private var _binding: ActivityCursoAlumnosFragmentBinding? = null

    private val binding get() = _binding!!

    private lateinit var db: AppDatabase

    private  var cursoId: Int = -1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = ActivityCursoAlumnosFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
        cursoId = arguments?.getInt(ARG_CURSO_ID) ?: -1

        //Configuracion de la lista de alumnos
        binding.rvAlumnos.layoutManager = LinearLayoutManager(requireContext())

        //Boton para añadir un alumno
        binding.btnAnadirAlumno.setOnClickListener {
            showAddAlumnoDialog()
        }

        refreshAlumnos()
    }

    private fun refreshAlumnos(){
        lifecycleScope.launch{
            val alumnos = db.appDao().getAlumnosByCursoId(cursoId)
            binding.rvAlumnos.adapter = AlumnoAdapter(alumnos, { alumno ->
                // Al pulsar en un alumno abre su pagina personal
                val intent = Intent(requireContext(), AlumnoActivity::class.java)
                intent.putExtra("ALUMNO_ID", alumno.id)
                startActivity(intent)
        })
    }
}
    // Muestra cuadro de dialogo para añadir alumno
    private fun showAddAlumnoDialog(){
        val input = EditText(requireContext())
        input.hint = "Nombre del alumno"
        AlertDialog.Builder(requireContext())
            .setTitle("Añadir Alumno")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val nombre = input.text.toString()
                if (nombre.isNotEmpty()) {
                    lifecycleScope.launch {
                        // se inserta el alumno
                        val studentId =
                            db.appDao().insertAlumno(Alumno(nombre = nombre, cursoId = cursoId))

                        // Añade examenes existenes del curso al alumno
                        val examenes = db.appDao().getExamenesByCursoId(cursoId)
                        examenes.forEach {
                            db.appDao().insertExamenAlumno(
                                ExamenAlumno(
                                    alumnoId = studentId.toInt(),
                                    examenId = it.id
                                )
                            )
                        }

                        // Añade tareas existenes del curso al alumno
                        val tareas = db.appDao().getTareasByCursoId(cursoId)
                        tareas.forEach {
                            db.appDao().insertTareaAlumno(
                                TareaAlumno(
                                    alumnoId = studentId.toInt(),
                                    tareaId = it.id
                                )
                            )
                        }

                        refreshAlumnos() // resetea la lista
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    //Adaptador interno para la lista de alumnos

    class AlumnoAdapter(private val alumnos: List<Alumno>, private val onClick: (Alumno) -> Unit) :
        RecyclerView.Adapter<AlumnoAdapter.ViewHolder>() {

        // Corregido: Nombre en Mayúscula (ViewHolder)
        class ViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
            // Es mejor referenciar el TextView por ID si existe
            val nombreTextView: android.widget.TextView = view.findViewById(android.R.id.text1)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            // Nota: Asegúrate de que R.layout.item_alumno existe,
            // si no, usa android.R.layout.simple_list_item_1 para probar.
            val v = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
            return ViewHolder(v)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val alumno = alumnos[position]
            holder.nombreTextView.text = alumno.nombre
            holder.view.setOnClickListener { onClick(alumno) }
        }

        override fun getItemCount() = alumnos.size
    }

    companion object {
        private const val ARG_CURSO_ID = "curso_id"
        fun newInstance(cursoId: Int): CursoAlumnosFragment = CursoAlumnosFragment().apply {
            arguments = Bundle().apply { putInt(ARG_CURSO_ID, cursoId) }
        }
    }
}


