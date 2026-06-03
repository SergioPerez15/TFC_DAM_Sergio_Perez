package com.example.tfg_uax_sergio_perez_2026

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
    ): View {
        _binding = ActivityAlumnoExamenesFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
        alumnoId = arguments?.getInt(ARG_ALUMNO_ID) ?: -1

        binding.rvExamenesAlumno.layoutManager = LinearLayoutManager(requireContext())

        binding.btnGuardar.setOnClickListener {
            saveExamenes()
        }
        refreshExamenes()
    }

    private fun refreshExamenes() {
        lifecycleScope.launch {
            val examenesAlumno = db.appDao().getExamenesAlumnoByAlumnoId(alumnoId)
            val examenPairs = examenesAlumno.map { se ->
                val examen = db.appDao().getExamenById(se.examenId)
                Pair(se, examen)
            }
            adapter = ExamenAdapter(examenPairs)
            binding.rvExamenesAlumno.adapter = adapter
            calculateMedia(examenesAlumno)
        }
    }

    private fun calculateMedia(examenes: List<ExamenAlumno>) {
        var totalPonderada = 0.0
        examenes.forEach {
            totalPonderada += (it.nota * (it.valor / 100.0))
        }
        binding.tvTotalMedia.text = String.format("%.2f", totalPonderada)
    }

    private fun saveExamenes() {
        val updatedItems = adapter?.getUpdatedItems() ?: return
        lifecycleScope.launch {
            updatedItems.forEach { db.appDao().updateExamenAlumno(it) }
            Snackbar.make(requireView(), "Cambios guardados correctamente", Snackbar.LENGTH_SHORT).show()
            refreshExamenes()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class ExamenAdapter(private val items: List<Pair<ExamenAlumno, Examen?>>) :
        RecyclerView.Adapter<ExamenAdapter.ViewHolder>() {

        private val currentItems = items.map { it.first }.toMutableList()

        class ViewHolder(val binding: ItemExamenAlumnoBinding) : RecyclerView.ViewHolder(binding.root) {
            var notaWatcher: TextWatcher? = null
            var valorWatcher: TextWatcher? = null
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemExamenAlumnoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val (original, examen) = items[position]
            val current = currentItems[position]

            holder.binding.tvTituloExamen.text = examen?.titulo ?: "Examen"
            holder.binding.tvFechaExamen.text = examen?.fecha ?: ""

            // Limpiamos los listeners anteriores para evitar problemas de reciclaje
            holder.binding.etNota.removeTextChangedListener(holder.notaWatcher)
            holder.binding.etValor.removeTextChangedListener(holder.valorWatcher)

            holder.binding.etNota.setText(current.nota.toString())
            holder.binding.etValor.setText(current.valor.toString())

            // Creamos nuevos watchers para actualizar la lista en tiempo real
            holder.notaWatcher = object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    val input = s.toString().replace(",", ".")
                    val nota = input.toDoubleOrNull() ?: 0.0
                    // Usamos adapterPosition para mayor seguridad
                    val pos = holder.adapterPosition
                    if (pos != RecyclerView.NO_POSITION) {
                        currentItems[pos] = currentItems[pos].copy(nota = nota)
                    }
                }
            }

            holder.valorWatcher = object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    val input = s.toString().replace(",", ".")
                    val valor = input.toDoubleOrNull() ?: 0.0
                    val pos = holder.adapterPosition
                    if (pos != RecyclerView.NO_POSITION) {
                        currentItems[pos] = currentItems[pos].copy(valor = valor)
                    }
                }
            }

            holder.binding.etNota.addTextChangedListener(holder.notaWatcher)
            holder.binding.etValor.addTextChangedListener(holder.valorWatcher)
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
