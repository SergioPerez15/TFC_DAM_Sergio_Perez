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
import com.example.tfg_uax_sergio_perez_2026.data.Tarea
import com.example.tfg_uax_sergio_perez_2026.data.TareaAlumno
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityAlumnoTareasFragmentBinding
import com.example.tfg_uax_sergio_perez_2026.databinding.ItemTareaAlumnoBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class AlumnoTareasFragment : Fragment(){
    private var _binding: ActivityAlumnoTareasFragmentBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var alumnoId: Int = -1
    private var adapter: TareaAlumnoAdapter? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = ActivityAlumnoTareasFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getDatabase(requireContext())
    alumnoId = arguments?.getInt(ARG_ALUMNO_ID) ?: -1

        binding.rvTareasAlumno.layoutManager = LinearLayoutManager(requireContext())

        binding.btnGuardarCambios.setOnClickListener {
            saveTareas()
        }
        refreshTareas()
    }

    private fun refreshTareas() {
        lifecycleScope.launch {
            val tareasAlumno = db.appDao().getTareasAlumnoByAlumnoId(alumnoId)
            val tareasPairs = tareasAlumno.map { ta->
                val tarea = db.appDao().getTareaById(ta.tareaId)
                Pair(ta, tarea)
            }
            adapter = TareaAlumnoAdapter(tareasPairs)
            binding.rvTareasAlumno.adapter = adapter
        }
    }

    private fun saveTareas(){
        adapter?.getUpdatedItems()?.let { updatedItems ->
            lifecycleScope.launch {
                updatedItems.forEach {db.appDao().updateTareaAlumno(it)}
                Snackbar.make(requireView(), "Cambios guardados correctamente", Snackbar.LENGTH_SHORT).show()
                refreshTareas()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


    class TareaAlumnoAdapter(private val items: List<Pair<TareaAlumno, Tarea?>>) :
        RecyclerView.Adapter<TareaAlumnoAdapter.ViewHolder>() {

            private val currentItems = items.map {it.first}.toMutableList()

            class ViewHolder(val binding: ItemTareaAlumnoBinding) : RecyclerView.ViewHolder(binding.root)

            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
                val b = ItemTareaAlumnoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                return ViewHolder(b)
            }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val (tareaAlumno, tarea) = items[position]
            holder.binding.tvTituloTarea.text = tarea?.titulo ?: "Tarea"
            holder.binding.tvFechaTarea.text = tarea?.fecha ?: "Fecha"

            holder.binding.cbCompletada.setOnCheckedChangeListener(null)
            holder.binding.cbCompletada.isChecked = tareaAlumno.completada

            holder.binding.cbCompletada.setOnCheckedChangeListener { _, isChecked ->
                currentItems[position] = currentItems[position].copy(completada = isChecked)

        }
        }

        override fun getItemCount() = items.size

        fun getUpdatedItems() = currentItems
    }

    companion object{

        private const val ARG_ALUMNO_ID = "alumno_id"
        fun newInstance(alumnoId: Int): AlumnoTareasFragment = AlumnoTareasFragment().apply {
            arguments = Bundle().apply { putInt(ARG_ALUMNO_ID, alumnoId) }
        }
    }

}