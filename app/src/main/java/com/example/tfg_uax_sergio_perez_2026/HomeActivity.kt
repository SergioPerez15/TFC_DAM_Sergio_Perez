package com.example.tfg_uax_sergio_perez_2026

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.view.Menu
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tfg_uax_sergio_perez_2026.data.*
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch



class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: AppDatabase
    private lateinit var auth: FirebaseAuth
    private var adapter: HomeAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        setSupportActionBar(binding.toolbar)
        auth = FirebaseAuth.getInstance()
        db = AppDatabase.getDatabase(this)

        val currentUser = auth.currentUser
        supportActionBar?.title = "Verónica"
        supportActionBar?.subtitle = currentUser?.email

        setuprecyclerView()

        binding.btnAñadirAño.setOnClickListener {
            showAddAñoDialog()
        }
        refreshData()
    }
    private fun setupRecyclerView(){
        binding.rvAñoEscolar.layoutManager = LinearLayoutManager(this)
    }

    private fun refreshData(){
        lifecycleScope.launch {
            val years = db.appDao().getAñoEscolarByUserId(auth.currentUser?.uid ?: "")
            val treeItems = mutableListOf<TreeItem>()

            for (año in años) {
                treeItems.add(TreeItem.AñoItem(año))

                val colegios = db.appDao().getColegiosByAñoId(año.id)
                for (colegio in colegios) {
                    treeItems.add(TreeItem.ColegioItem(colegio, año.id))

                    val cursos = db.appDao().getCursosByColegioId(colegio.id)
                    for (curso in cursos) {
                        treeItems.add(TreeItem.CursoItem(curso, colegio.id))
                    }
                }

            }
        }

        adapter = HomeAdapter(treeItems,
            onAñoClick = { año ->},
            onColegioClick = { colegio ->},
            onCursoClick = { curso ->

                val intent = Intent(this@HomeActivity, CursoActivity::class.java)
                intent.putExtra("cursoId", curso.id)
                startActivity(intent)
            },
            onAñadirColegioClick = { añoId -> showAddColegioDialog(añoId) },
            onAddCursoClick = { colegioId -> showAddCursoDialog(colegioId) }

        )
        binding.rvAñoEscolar.adapter = adapter
    }

    private fun showAddAñoDialog() {
        val input = EditText(this)
        input.hint = "Ej: 2025 - 2026")
        AlertDialog.Builder(this)
            .setTitle("Añadir Año Escolar")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val text = input.text.toString()
                if(text.isNotEmpty()){
                    lifecycleScope.launch {
                        db.appDao().insertAñoEscolar(AñoEscolar(año = text, userId = auth.currentUser?.uid ?: ""))
                        refreshData()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    private fun showAddColegioDialog(añoId: Int) {
        val input = EditText(this)
        input.hint = "Nombre del Centrto"
        AlertDialog.Builder(this)
            .setTitle("Nuevo Centro Escolar")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val text = input.text.toString()
                if (text.isNotEmpty()) {
                    lifecycleScope, launch{
                        db.appDao().insertColegio(Colegio(nombre = text, añoId = añoId))
                        refreshData()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showAddCursoDialog(colegioId: Int) {
        val input = EditText(this)
        input.hint = "Nombew del Curso"
        AlertDialog.Builder(this)
            .setTitle("Nuevo Curso")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val text = input.text.toString()
                if (text.isNotEmpty()){
                    lifecycleScope.launch {
                        db.appDao().insertCurso(Curso(nombe= text, colegioId = colegioId))
                        refreshData()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()


    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId){
            R.id.action_logout -> {
                auth.signOut()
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

sealed class TreeItem {
    data class AñoItem(val año: AñoEscolar) : TreeItem()
    data class ColegioItem(val colegio: Colegio, val añoId: Int) : TreeItem()
    data class CursoItem(val curso: Curso, val colegioId: Int) : TreeItem()
}