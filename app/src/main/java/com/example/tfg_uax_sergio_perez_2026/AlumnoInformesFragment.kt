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
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityAlumnoInformesFragmentBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlumnoInformesFragment : Fragment() {

    private var _binding: ActivityAlumnoInformesFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var alumnoId: Int = -1
    private val informesSeleccionados = mutableListOf<File>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = ActivityAlumnoInformesFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
        alumnoId = arguments?.getInt(ARG_ALUMNO_ID) ?: -1

        binding.rvInformesAlumno.layoutManager = LinearLayoutManager(requireContext())

        binding.btnGenerarInforme.setOnClickListener { generarInforme() }
        binding.btnEliminarInforme.setOnClickListener { eliminarInformesSeleccionados() }

        listarInformesAlumno()
    }

    private fun listarInformesAlumno() {
        lifecycleScope.launch {
            val alumno = db.appDao().getAlumnoById(alumnoId)
            val directorio = requireContext().getExternalFilesDir(null)
            val prefijo = "Informe_Alumno_${alumno?.nombre?.replace(" ", "_")}"

            val files = directorio?.listFiles { file ->
                file.isFile && file.name.startsWith(prefijo)
            }?.sortedByDescending { it.lastModified() } ?: emptyList()

            binding.rvInformesAlumno.adapter = InformeAdapter(files, { file ->
                compartirInforme(file)
            }, { file, isChecked ->
                if (isChecked) informesSeleccionados.add(file) else informesSeleccionados.remove(file)
            })
        }
    }

    private fun generarInforme() {
        lifecycleScope.launch {
            val alumno = db.appDao().getAlumnoById(alumnoId) ?: return@launch
            val curso = db.appDao().getCursoById(alumno.cursoId)

            val incidencias = db.appDao().getIncidenciasByAlumnoId(alumnoId)
            val examenes = db.appDao().getExamenesAlumnoByAlumnoId(alumnoId)
            val tareas = db.appDao().getTareasAlumnoByAlumnoId(alumnoId)

            val sb = StringBuilder()
            sb.append("========================================\n")
            sb.append("    INFORME ACADÉMICO - VERÓNICA        \n")
            sb.append("========================================\n\n")
            sb.append("ALUMNO: ${alumno.nombre}\n")
            sb.append("CURSO: ${curso?.nombre}\n")
            sb.append("FECHA: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())}\n\n")

            sb.append("--- NOTAS DE EXÁMENES ---\n")
            var totalPonderada = 0.0
            var sumaPesos = 0.0
            for (se in examenes) {
                val examen = db.appDao().getExamenById(se.examenId)
                sb.append("- ${examen?.titulo}: ${se.nota} (Peso: ${se.valor}%)\n")
                totalPonderada += (se.nota * (se.valor / 100.0))
                sumaPesos += se.valor
            }
            sb.append("MEDIA PONDERADA: ${String.format("%.2f", totalPonderada)}\n")
            sb.append("PESO EVALUADO: $sumaPesos%\n\n")

            sb.append("--- TAREAS ---\n")
            for (st in tareas) {
                val tarea = db.appDao().getTareaById(st.tareaId)
                val status = if (st.completada) "[OK]" else "[PENDIENTE]"
                sb.append("- ${tarea?.titulo}: $status\n")
            }
            
            sb.append("\n--- INCIDENCIAS ---\n")
            if (incidencias.isEmpty()) sb.append("Sin incidencias.\n")
            else incidencias.forEach { sb.append("- ${it.fecha} | ${it.titulo}: ${it.descripcion}\n") }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "Informe_Alumno_${alumno.nombre.replace(" ", "_")}_$timestamp.txt"

            try {
                val file = File(requireContext().getExternalFilesDir(null), fileName)
                FileOutputStream(file).use { it.write(sb.toString().toByteArray()) }
                
                Snackbar.make(requireView(), "Informe generado", Snackbar.LENGTH_SHORT).show()
                listarInformesAlumno()
                compartirInforme(file)
            } catch (e: Exception) {
                Snackbar.make(requireView(), "Error al guardar informe", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun compartirInforme(file: File) {
        try {
            val authority = "${requireContext().packageName}.fileprovider"
            val uri: Uri = FileProvider.getUriForFile(requireContext(), authority, file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Compartir con..."))
        } catch (e: Exception) {
            Snackbar.make(requireView(), "Error al compartir", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun eliminarInformesSeleccionados() {
        informesSeleccionados.forEach { it.delete() }
        informesSeleccionados.clear()
        listarInformesAlumno()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_ALUMNO_ID = "alumno_id"
        fun newInstance(alumnoId: Int) = AlumnoInformesFragment().apply {
            arguments = Bundle().apply { putInt(ARG_ALUMNO_ID, alumnoId) }
        }
    }
}
