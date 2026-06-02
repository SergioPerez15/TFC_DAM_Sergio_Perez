package com.example.tfg_uax_sergio_perez_2026

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tfg_uax_sergio_perez_2026.data.AppDatabase
import com.example.tfg_uax_sergio_perez_2026.data.Examen
import com.example.tfg_uax_sergio_perez_2026.data.ExamenAlumno
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityAlumnoExamenesFragmentBinding
import com.example.tfg_uax_sergio_perez_2026.databinding.ItemExamenAlumnoBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class AlumnoExamenesFragment : Fragment() {

    private var _binding: ActivityAlumnoExamenesFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var alumnoId: Int = -1
    private var adapter: ExamenAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = ActivityAlumnoExamenesFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
        alumnoId = arguments?.getInt(ARG_ALUMNO_ID) ?: -1

        binding.rvExamenesAlumno.layoutManager = LinearLayoutManager(requireContext())

        //boton para guardar cambios
        binding.btnGuardar.setOnClickListener {
            saveExamenes()
        }
        refreshExamenes()
    }

    //Obtiene los examenes asignados al alumno y calcula su media

    private fun refreshExamenes() {
        lifecycleScope.launch {
            //obtiene notas del alumno
            val examenesAlumno = db.appDao().getExamenesAlumnoByAlumnoId(alumnoId)
            //para cada nota busca titulo y fecha
            val examenPairs = examenesAlumno.map { se ->
                val examen = db.appDao().getExamenById(se.examenId)
                Pair(se, examen)
            }
            adapter = ExamenAdapter(examenPairs)
            binding.rvExamenesAlumno.adapter = adapter

            // Calcula y muestra la media ponderada
            calculateMedia(examenesAlumno)
        }
    }

    //método para el calculo
    private fun calculateMedia(examenes: List<ExamenAlumno>) {
        var totalPonderada = 0.0
        examenes.forEach {

            totalPonderada += (it.nota * (it.valor / 100.0))
        }
        //Muestra el resultado con 2 decimales
        binding.tvTotalMedia.text = String.format("%.2f", totalPonderada)

    }

    //Guarda los cambios realizados

    private fun saveExamenes() {
        adapter?.getUpdatedItems()?.let { updatedItems ->
            lifecycleScope.launch {
                updatedItems.forEach { db.appDao().updateExamenAlumno(it) }
                Snackbar.make(requireView(), "Cambios guardados", Snackbar.LENGTH_SHORT).show()
                refreshExamenes()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    //Adaptador para editar campos de texto

    class ExamenAdapter(private val items: List<Pair<ExamenAlumno, Examen?>>) :
        RecyclerView.Adapter<ExamenAdapter.ViewHolder>() {

        private val currentItems = items.map { it.first }.toMutableList()

        class ViewHolder(val binding: ItemExamenAlumnoBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b =
                ItemExamenAlumnoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)


        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val (examenAlumno, examen) = items[position]
            holder.binding.tvTituloExamen.text = examen?.titulo ?: "Examen"
            holder.binding.tvFechaExamen.text = examen?.fecha ?: ""

            holder.binding.etValor.setText(examenAlumno.valor.toString())
            holder.binding.etNota.setText(examenAlumno.nota.toString())

            // cuando pierde el foco de un campo de texto, guarda el valor en la lista interna
            holder.binding.etValor.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) {
                    val newVal = holder.binding.etValor.text.toString().toDoubleOrNull() ?: 0.0
                    currentItems[position] = currentItems[position].copy(valor = newVal)

                }

            }
            holder.binding.etNota.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) {
                    val newVal = holder.binding.etNota.text.toString().toDoubleOrNull() ?: 0.0
                    currentItems[position] = currentItems[position].copy(nota = newVal)
                }
            }
        }

        override fun getItemCount() = items.size

        fun getUpdatedItems() = currentItems
    }


    companion object {
        private const val ARG_ALUMNO_ID = "alumno_id"
        fun newInstance(alumnoId: Int): AlumnoExamenesFragment = AlumnoExamenesFragment().apply {
            arguments = Bundle().apply { putInt(ARG_ALUMNO_ID, alumnoId) }
        }
    }
}