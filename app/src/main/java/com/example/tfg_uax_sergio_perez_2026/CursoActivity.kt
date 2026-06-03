package com.example.tfg_uax_sergio_perez_2026

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import android.content.Intent
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.tfg_uax_sergio_perez_2026.data.AppDatabase
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityCursoBinding
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch


class CursoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCursoBinding

    private lateinit var db: AppDatabase
    private var cursoId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCursoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        db = AppDatabase.getDatabase(this)

        cursoId = intent.getIntExtra("cursoId", -1)
        loadHeaderData()
        setupViewPager()

    }

    private fun loadHeaderData() {
        lifecycleScope.launch {
            val curso = db.appDao().getCursoById(cursoId)
            val colegio = db.appDao().getColegioById(curso?.colegioId ?: -1)
            val anoEscolar = db.appDao().getAnoEscolarById(colegio?.anoId ?: -1)
            curso?.let {
                binding.rvNombreCurso.text = it.nombre
                binding.rvAnoEscolar.text = anoEscolar?.ano
                binding.rvNombreColegio.text = colegio?.nombre

                supportActionBar?.title = "curso: ${it.nombre}"
            }
        }

    }

    private fun setupViewPager() {
        val adapter = CursoPagerAdapter(this, cursoId)
        binding.viewPager.adapter = adapter

        val tabTitles =
            arrayOf("Detalles", "Alumnos", "Horario", "Exámenes", "Tareas", "Incidencias", "Informes")
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = tabTitles[position]
        }.attach()

    }
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId){
            R.id.action_logout -> {
                FirebaseAuth.getInstance().signOut()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
                true
            }
            R.id.action_ayuda -> {
                showSimpleDialog("Info", "Para cualquier consulta osbre la aplicación escribir un correo electrónico a: s.perezluis15@gmail.com")
                true
            }
            R.id.action_info -> {
                showSimpleDialog("Info", "Aplicación Verónica, Proyecto intermodular de Desarrollo de aplicaciones multiplataforma por Sergio Pérez Luis para Universidad Alfonso X el Sabio")
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    private fun showSimpleDialog(title: String, message: String){
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Cerrar", null)
            .show()
    }

}
//Adaptador de Fragments para el curso
//Crea una instancia de cada Fragment segun la posicion de la pestaña seleccionada

class CursoPagerAdapter(activity: AppCompatActivity, private val cursoId: Int) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 7

    override fun createFragment(position: Int): Fragment{
        return when (position) {
            0 -> CursoDetallesFragment.newInstance(cursoId)
            1 -> CursoAlumnosFragment.newInstance(cursoId)
            2 -> CursoHorarioFragment.newInstance(cursoId)
            3 -> CursoExamenesFragment.newInstance(cursoId)
            4 -> CursoTareasFragment.newInstance(cursoId)
            5 -> CursoIncidenciasFragment.newInstance(cursoId)
            else -> CursoInformesFragment.newInstance(cursoId)


        }
    }
}
