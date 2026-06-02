package com.example.tfg_uax_sergio_perez_2026

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.tfg_uax_sergio_perez_2026.data.AppDatabase
import com.example.tfg_uax_sergio_perez_2026.data.Alumno
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityAlumnoDetallesFragmentBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class AlumnoDetallesFragment : Fragment(){
    private var _binding: ActivityAlumnoDetallesFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var alumnoId: Int = -1
    private var currentAlumno: Alumno? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = ActivityAlumnoDetallesFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
        alumnoId = arguments?.getInt(ARG_ALUMNO_ID) ?: -1

        loadAlumnoData()

        binding.btnGuardar.setOnClickListener {
            saveAlumnoData()
        }
    }
    private fun loadAlumnoData() {
        lifecycleScope.launch {
            currentAlumno = db.appDao().getAlumnoById(alumnoId)
            currentAlumno.let {
                binding.etNombreAlumno.setText(it?.nombre)
                binding.etDatos.setText(it?.detalles)
                binding.etPadre.setText(it?.nombrePadre)
                binding.etMadre.setText(it?.nombreMadre)
                binding.etMetodoContacto.setText(it?.metodoContacto)
                binding.etTelefonoPadres.setText(it?.telefonoPadres)
                binding.etEmailPadres.setText(it?.emailPadres)
            }
        }
    }
    private fun saveAlumnoData(){
        currentAlumno?.let {
            val updated = it.copy(
                nombre = binding.etNombreAlumno.text.toString(),
                detalles = binding.etDatos.text.toString(),
                nombrePadre = binding.etPadre.text.toString(),
                nombreMadre = binding.etMadre.text.toString(),
                metodoContacto = binding.etMetodoContacto.text.toString(),
                telefonoPadres = binding.etTelefonoPadres.text.toString(),
                emailPadres = binding.etEmailPadres.text.toString()
            )
            lifecycleScope.launch {
                db.appDao().updateAlumno(updated)
                Snackbar.make(requireView(), "Cambios guardados", Snackbar.LENGTH_SHORT).show()
            }

        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    companion object {
        private const val ARG_ALUMNO_ID = "alumno_id"
        fun newInstance(alumnoId: Int): AlumnoDetallesFragment = AlumnoDetallesFragment().apply {
            arguments = Bundle().apply { putInt(ARG_ALUMNO_ID, alumnoId) }
        }
    }

}
