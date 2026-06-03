package com.example.tfg_uax_sergio_perez_2026

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.tfg_uax_sergio_perez_2026.data.AppDatabase
import com.example.tfg_uax_sergio_perez_2026.data.Curso
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityCursoDetallesFragmentBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch


class CursoDetallesFragment : Fragment() {

    private var _binding: ActivityCursoDetallesFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var cursoId: Int = -1
    private var currentCurso: Curso? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = ActivityCursoDetallesFragmentBinding.inflate(inflater, container, false)
        return binding.root

        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
        //Recupera el ID del curso desde los argumentos del fragment
        cursoId = arguments?.getInt("curso_id") ?: -1
        loadCursoData()
        binding.btnGuardar.setOnClickListener {
            saveCursoData()
        }

    }

    //Carga los datos del curso en los campos de texto editables

    private fun loadCursoData(){
        lifecycleScope.launch {
            currentCurso = db.appDao().getCursoById(cursoId)
            currentCurso?.let {
                binding.Asignatura.setText(it.asignatura)
                binding.Descripcion.setText(it.descripcion)
                binding.Tutor.setText(it.tutor)
                binding.TelefonoTutor.setText(it.telefonoTutor)
            }
        }
    }

    //Guarda los cambios realizados en los campos de texto

    private fun saveCursoData(){
        currentCurso?.let {
            val updatedCurso = it.copy(
                asignatura = binding.Asignatura.text.toString(),
                descripcion = binding.Descripcion.text.toString(),
                tutor = binding.Tutor.text.toString(),
                telefonoTutor = binding.TelefonoTutor.text.toString()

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
        // método estático para crear una nueva instancia del fragmento con parámetros
        fun newInstance(cursoId: Int) = CursoDetallesFragment().apply {
            arguments = Bundle().apply {putInt(ARG_CURSO_ID, cursoId )}
        }
    }
    }
