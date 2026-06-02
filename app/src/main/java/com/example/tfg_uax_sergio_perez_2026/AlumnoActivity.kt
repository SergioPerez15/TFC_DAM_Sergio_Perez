package com.example.tfg_uax_sergio_perez_2026

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.content.Intent
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.tfg_uax_sergio_perez_2026.data.AppDatabase
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityAlumnoBinding
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class AlumnoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlumnoBinding

    private lateinit var db: AppDatabase

    private var alumnoId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAlumnoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //barra de herramientas
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        db = AppDatabase.getDatabase(this)

        //id del alumno
        alumnoId = intent.getIntExtra("ALUMNO_ID", -1)

        loadAlumnoInfo() // carga nombre y curso en la cabecera
        setupViewPager() // configura las pestañas

    }
    private fun loadAlumnoInfo(){
        lifecycleScope.launch {
            val alumno = db.appDao().getAlumnoById(alumnoId)
            alumno?.let {
                binding.tvNombreAlumno.text = it.nombre
                val curso = db.appDao().getCursoById(it.cursoId)
                binding.tvInfoCurso.text = "Curso: ${curso?.nombre}"
                supportActionBar?.title = "Alumno: ${it.nombre}"
            }
        }
    }
    private fun setupViewPager(){
        binding.viewPager.adapter = AlumnoPagerAdapter(this, alumnoId)
        val titles = arrayOf("Detalles","Exámenes", "Tareas", "Incidencias","Informes")
        TabLayoutMediator(binding.tabLayout, binding.viewPager){ tab, position ->
            tab.text = titles[position]
        }.attach()
    }

    //Menu toolbar
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId){
            android.R.id.home -> {
                finish()
                true
            }
            R.id.action_ayuda ->{
                showSimpleDialog("Ayuda", "Para cualquier consulta sobre la aplicación escribe un e-mail a: s.perezluis15@gmail.com")
                true
            }
            R.id.action_info ->{
                showSimpleDialog("Info", "Aplicación Veronica, Proyecto Intermodular de Desarrollo de aplicaciones multiplataforma por Sergio Pérez Luis para Universidad Alfonso X el Sabio")
                true
            } else -> super.onOptionsItemSelected(item)
        }
    }
    private fun showSimpleDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Cerrar", null)
            .show()
    }


}
class AlumnoPagerAdapter(activity: AppCompatActivity, private val alumnoId: Int) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 5
    override fun createFragment(position: Int): Fragment {
        return when (position){
            0 -> AlumnoDetallesFragment.newInstance(alumnoId)
            1 -> AlumnoExamenesFragment.newInstance(alumnoId)
            2 -> AlumnoTareasFragment.newInstance(alumnoId)
            3 -> AlumnoIncidenciasFragment.newInstance(alumnoId)
            else -> AlumnoInformesFragment.newInstance(alumnoId)

        }
    }
}