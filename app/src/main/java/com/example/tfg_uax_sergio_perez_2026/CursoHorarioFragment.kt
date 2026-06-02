package com.example.tfg_uax_sergio_perez_2026

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.tfg_uax_sergio_perez_2026.data.AppDatabase
import com.example.tfg_uax_sergio_perez_2026.data.Curso
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityCursoHorarioFragmentBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class CursoHorarioFragment : Fragment() {

    private var _binding: ActivityCursoHorarioFragmentBinding? = null

    private val binding get() = _binding!!

    private lateinit var db: AppDatabase

    private var cursoId: Int = -1

    private var currentCurso: Curso? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        // Infla el layuout especifico del horario
        _binding = ActivityCursoHorarioFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
        cursoId = arguments?.getInt(ARG_CURSO_ID) ?: -1

        // Carga el horario actual desde la base de datos
        loadHorarioData()

        // Configura el boton de guardar
        binding.btnGuardarHorario.setOnClickListener {
            saveHorarioData()
        }
    }

    // Recupera el curso y rellena los 5 campos
    private fun loadHorarioData(){
        lifecycleScope.launch {
            currentCurso = db.appDao().getCursoById(cursoId)
            currentCurso?.let {
                binding.campoLunes.setText(it.horarioLunes)
                binding.campoMartes.setText(it.horarioMartes)
                binding.campoMiercoles.setText(it.horarioMiercoles)
                binding.campoJueves.setText(it.horarioJueves)
            }
        }
    }

    //Recoge los textos de todos los dias y actualiza el objeto Curso en la base de datos

    private fun saveHorarioData() {
        currentCurso?.let {
            val updatedCurso = it.copy(
                horarioLunes = binding.campoLunes.text.toString(),
                horarioMartes = binding.campoMartes.text.toString(),
                horarioMiercoles = binding.campoMiercoles.text.toString(),
                horarioJueves = binding.campoJueves.text.toString(),
                horarioViernes = binding.campoViernes.text.toString()
            )
            lifecycleScope.launch {
                db.appDao().updateCurso(updatedCurso)
                Snackbar.make(requireView(), "Cambios guardados", Snackbar.LENGTH_SHORT).show()

            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object{
    private const val ARG_CURSO_ID = "curso_id"
        fun newInstance(cursoId: Int)= CursoHorarioFragment().apply {
            arguments = Bundle().apply { putInt(ARG_CURSO_ID, cursoId) }
        }
    }
}

