package com.example.tfg_uax_sergio_perez_2026

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tfg_uax_sergio_perez_2026.data.AppDatabase
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityCursoInformesFragmentBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CursoInformesFragment : Fragment() {

    private var _binding: ActivityCursoInformesFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var cursoId: Int = -1
    private val informesSeleccionados = mutableListOf<File>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = ActivityCursoInformesFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
        cursoId = arguments?.getInt("curso_id") ?: -1

        binding.rvInformes.layoutManager = LinearLayoutManager(requireContext())

        binding.btnGenerarInforme.setOnClickListener { generarInformeIncidencias() }
        binding.btnEliminarInforme.setOnClickListener { eliminarInformeIncidencias() }

        listarInformesCurso()
    }

    private fun generarInformeIncidencias() {
        lifecycleScope.launch {
            val curso = db.appDao().getCursoById(cursoId)
            val incidencias = db.appDao().getIncidenciasByCursoId(cursoId)

            if (incidencias.isEmpty()) {
                Snackbar.make(requireView(), "No hay incidencias para este curso", Snackbar.LENGTH_SHORT).show()
                return@launch
            }

            val stringBuilder = StringBuilder()
            stringBuilder.append("========================================\n")
            stringBuilder.append("   INFORME DE INCIDENCIAS - VERÓNICA    \n")
            stringBuilder.append("========================================\n\n")
            stringBuilder.append("Curso: ${curso?.nombre}\n")
            stringBuilder.append("Fecha: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())}\n\n")
            //Recorre la lista de incidencias y las añade
            for (inc in incidencias) {
                stringBuilder.append("Fecha: ${inc.fecha}\n")
                stringBuilder.append("Título: ${inc.titulo}\n")
                stringBuilder.append("Descripción: ${inc.descripcion}\n")
                stringBuilder.append("----------------------------------------\n")
            }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "Informe_Curso_${curso?.nombre?.replace(" ", "_")}_$timestamp.txt"
            
            try {
                val file = File(requireContext().getExternalFilesDir(null), fileName)
                FileOutputStream(file).use { fos ->
                    fos.write(stringBuilder.toString().toByteArray())
                }

                Snackbar.make(requireView(), "Informe generado correctamente", Snackbar.LENGTH_SHORT).show()
                listarInformesCurso()
                compartirArchivo(file)
            } catch (e: Exception) {
                Snackbar.make(requireView(), "Error al generar el informe", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun compartirArchivo(file: File) {
        try {
            val authority = "${requireContext().packageName}.fileprovider"
            val uri: Uri = FileProvider.getUriForFile(requireContext(), authority, file)
            
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Compartir informe"))
        } catch (e: Exception) {
            Snackbar.make(requireView(), "Error al compartir el archivo", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun listarInformesCurso() {
        lifecycleScope.launch {
            val curso = db.appDao().getCursoById(cursoId)
            val directory = requireContext().getExternalFilesDir(null)
            val prefix = "Informe_Curso_${curso?.nombre?.replace(" ", "_")}"
            
            val files = directory?.listFiles { file ->
                file.isFile && file.name.startsWith(prefix)
            }?.sortedByDescending { it.lastModified() } ?: emptyList()

            binding.rvInformes.adapter = InformeAdapter(files, { file ->
                compartirArchivo(file)
            }, { file, isChecked ->
                if (isChecked) informesSeleccionados.add(file) else informesSeleccionados.remove(file)
            })
        }
    }

    private fun eliminarInformeIncidencias() {
        if (informesSeleccionados.isEmpty()) {
            Snackbar.make(requireView(), "No hay informes seleccionados", Snackbar.LENGTH_SHORT).show()
            return
        }
        informesSeleccionados.forEach { it.delete() }
        informesSeleccionados.clear()
        Snackbar.make(requireView(), "Informes eliminados", Snackbar.LENGTH_SHORT).show()
        listarInformesCurso()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(cursoId: Int) = CursoInformesFragment().apply {
            arguments = Bundle().apply { putInt("curso_id", cursoId) }
        }
    }
}
