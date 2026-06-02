package com.example.tfg_uax_sergio_perez_2026

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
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

class AlumnoInformesFragment : Fragment(){

    private var _binding: ActivityAlumnoInformesFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var alumnoId: Int = -1
    private val informesSeleccionados = mutableListOf<File>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = ActivityAlumnoInformesFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
        alumnoId = arguments?.getInt(ARG_ALUMNO_ID) ?: -1

        binding.rvInformesAlumno.layoutManager = LinearLayoutManager(requireContext())

        binding.btnGenerarInforme.setOnClickListener {
            generarInformeIncidencias()
        }

        binding.btnEliminarInforme.setOnClickListener {
            eliminarInformesSeleccionados()
        }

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
            }, { file , isChecked ->
                if (isChecked) informesSeleccionados.add(file) else informesSeleccionados.remove(file)

            })
        }

    }
    //Recopila la informacion del alumno, Notas, Tareas e incidencias y crea un documento

    private fun generarInformeIncidencias() {
        lifecycleScope.launch {
            val alumno = db.appDao().getAlumnoById(alumnoId) ?: return@launch
            val curso = db.appDao().getCursoById(alumno.cursoId)

            val incidencias = db.appDao().getIncidenciasByAlumnoId(alumnoId)
            val examenes = db.appDao().getExamenesAlumnoByAlumnoId(alumnoId)
            val tareas = db.appDao().getTareasAlumnoByAlumnoId(alumnoId)

            val stringBuilder = StringBuilder()
            stringBuilder.append("========================================\n")
            stringBuilder.append("    INFORME ACADÉMICO - VERÓNICA        \n")
            stringBuilder.append("========================================\n\n")

            stringBuilder.append("ALUMNO: ${alumno.nombre}\n")
            stringBuilder.append("CURSO: ${curso?.nombre}\n")
            stringBuilder.append("FECHA: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())}\n\n")

            // SECCIÓN EXÁMENES
            stringBuilder.append("--- NOTAS DE EXÁMENES ---\n")
            var totalPonderada = 0.0
            for (se in examenes) {
                val examen = db.appDao().getExamenById(se.examenId)
                stringBuilder.append("- ${examen?.titulo}: ${se.nota} (Valor: ${se.valor}%)\n")
                totalPonderada += (se.nota * (se.valor / 100.0))
            }
            stringBuilder.append("MEDIA PONDERADA ACTUAL: ${String.format("%.2f", totalPonderada)}\n\n")

            // SECCIÓN TAREAS
            stringBuilder.append("--- ESTADO DE TAREAS ---\n")
            for (st in tareas) {
                val tarea = db.appDao().getTareaById(st.tareaId)
                val status = if (st.completada) "[COMPLETADA]" else "[PENDIENTE]"
                stringBuilder.append("- ${tarea?.titulo}: $status\n")
            }
            stringBuilder.append("\n")

            // SECCIÓN INCIDENCIAS
            stringBuilder.append("--- INCIDENCIAS ---\n")
            if (incidencias.isEmpty()) {
                stringBuilder.append("Sin incidencias registradas.\n")
            } else {
                for (inc in incidencias) {
                    stringBuilder.append("- ${inc.fecha} | ${inc.titulo}: ${inc.descripcion}\n")
                }
            }
            stringBuilder.append("\n========================================\n")

            //Guardar archivo
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "Informe_Alumno_${alumno.nombre.replace(" ", "_")}_${timestamp}.txt"

            try{
                val file = File(requireContext().getExternalFilesDir(null), fileName)
                val fos = FileOutputStream(file)
                fos.write(stringBuilder.toString().toByteArray())
                fos.close()

                Snackbar.make(requireView(), "Informe generado correctamente", Snackbar.LENGTH_SHORT).show()
                listarInformesAlumno()
                } catch (e: Exception) {
                Snackbar.make(requireView(), "Error al generar el informe", Snackbar.LENGTH_SHORT).show()

            }


        }
    }
    private fun eliminarInformesSeleccionados() {
        if (informesSeleccionados.isEmpty()) {
            Snackbar.make(requireView(), "No hay informes seleccionados", Snackbar.LENGTH_SHORT).show()
            return
        }
        informesSeleccionados.forEach {it.delete()}
        informesSeleccionados.clear()
        Snackbar.make(requireView(), "Informes eliminados correctamente", Snackbar.LENGTH_SHORT).show()
        listarInformesAlumno()
    }
    private fun compartirInforme(file: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Compartir archivo"))
        } catch (e: Exception) {
            Snackbar.make(requireView(), "Error al compartir el archivo", Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object{
        private const val ARG_ALUMNO_ID = "alumno_id"
        fun newInstance(alumnoId: Int): AlumnoInformesFragment = AlumnoInformesFragment().apply {
            arguments = Bundle().apply { putInt(ARG_ALUMNO_ID, alumnoId) }
        }
    }
}