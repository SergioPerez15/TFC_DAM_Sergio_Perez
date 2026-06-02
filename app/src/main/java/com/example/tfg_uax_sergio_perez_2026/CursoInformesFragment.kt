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

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = ActivityCursoInformesFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getDatabase(requireContext())
        cursoId = arguments?.getInt("curso_id") ?: -1

        binding.btnGenerarInforme.setOnClickListener {
            generarInformeIncidencias()
        }

        binding.btnEliminarInforme.setOnClickListener {
            eliminarInformeIncidencias()
        }
    }

    private fun generarInformeIncidencias() {
        lifecycleScope.launch {
            //obtiene los datos necesarios
            val curso = db.appDao().getCursoById(cursoId)
            val incidencias = db.appDao().getIncidenciasByCursoId(cursoId)

            if (incidencias.isEmpty()){
                Snackbar.make(requireView(), "No hay incidencias para este curso", Snackbar.LENGTH_SHORT).show()
                return@launch
            }
            //constructor de contenido del informe
            val stringBuilder = StringBuilder()
            stringBuilder.append("========================================\n")
            stringBuilder.append("   INFORME DE INCIDENCIAS - VERÓNICA    \n")
            stringBuilder.append("========================================\n\n")
            stringBuilder.append("Curso: ${curso?.nombre}\n")
            stringBuilder.append("Fecha de generación: ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())}\n\n")
            stringBuilder.append("LISTADO DE INCIDENCIAS:\n")
            stringBuilder.append("----------------------------------------\n")

            for (inc in incidencias){
                stringBuilder.append("Fecha: ${inc.fecha}\n")
                stringBuilder.append("Título: ${inc.titulo}\n")
                stringBuilder.append("Descripción: ${inc.descripcion}\n")
                stringBuilder.append("----------------------------------------\n")
            }
            //guarda el informe en la carpeta de documentos de la app
            val fileName = "Informe_Incidencias_${curso?.nombre?.replace(" ", "_")}.txt"
            try{
                val file = File(requireContext().getExternalFilesDir(null), fileName)
                val fos = FileOutputStream(file)
                fos.write(stringBuilder.toString().toByteArray())
                fos.close()

                Snackbar.make(requireView(), "Informe generado correctamente", Snackbar.LENGTH_SHORT).show()

                //ofrece abrir o compartir el archivo
                compartirArchivo(file)

            } catch (e: Exception) {
                Snackbar.make(requireView(), "Error al generar el informe", Snackbar.LENGTH_SHORT).show()

            }
        }
    }
    //Permite abrir el informe con cualquier app de lectura de texto
    private fun compartirArchivo(file: File) {
        try{
            val uri: Uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "text/plain"
            intent.putExtra(Intent.EXTRA_STREAM, uri)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(Intent.createChooser(intent, "Compartir archivo"))
        } catch (e: Exception){
            Snackbar.make(requireView(), "Error al compartir el archivo", Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun eliminarInformeIncidencias() {
        if (informesSeleccionados.isEmpty()) {
            Snackbar.make(requireView(), "No hay informes seleccionados", Snackbar.LENGTH_SHORT).show()
            return
        }
        informesSeleccionados.forEach { it.delete() }
        informesSeleccionados.clear()
        Snackbar.make(requireView(), "Informes eliminados correctamente", Snackbar.LENGTH_SHORT).show()
        listarInformesCurso()
    }

    private fun listarInformesCurso() {
        lifecycleScope.launch {
            val curso = db.appDao().getCursoById(cursoId)
            val directory = requireContext().getExternalFilesDir(null)
            val files = directory?.listFiles { file ->
                file.isFile && file.name.startsWith(
                    "Informe_Incidencias_${
                        curso?.nombre?.replace(
                            " ",
                            "_"
                        )
                    }"
                )
            }?.toList() ?: emptyList()

            binding.rvInformes.adapter = InformeAdapter(files, { file ->
                compartirArchivo(file)
            }, { file, isChecked ->
                if (isChecked) informesSeleccionados.add(file) else informesSeleccionados.remove(
                    file
                )
            })
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
    companion object {
        fun newInstance(cursoId: Int): CursoInformesFragment = CursoInformesFragment().apply {
            arguments = Bundle().apply { putInt("curso_id", cursoId) }
        }
    }
}