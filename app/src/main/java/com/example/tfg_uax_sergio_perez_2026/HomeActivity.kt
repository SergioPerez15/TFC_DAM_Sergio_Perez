package com.example.tfg_uax_sergio_perez_2026

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tfg_uax_sergio_perez_2026.data.*
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityHomeBinding
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var db: AppDatabase
    private lateinit var auth: FirebaseAuth
    private var adapter: HomeAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        auth = FirebaseAuth.getInstance()
        db = AppDatabase.getDatabase(this)

        val currentUser = auth.currentUser
        
        // Diseño personalizado del Toolbar
        supportActionBar?.setDisplayShowTitleEnabled(false)
        binding.tvToolbarTitle.text = "Verónica"
        binding.tvToolbarSubtitle.text = currentUser?.email ?: "Sin sesión"

        setupRecyclerView()

        binding.btnAnadirAno.setOnClickListener {
            showAddAnoDialog()
        }
        refreshData()
    }

    private fun setupRecyclerView() {
        binding.rvAnoEscolar.layoutManager = LinearLayoutManager(this)
    }

    private fun refreshData() {
        lifecycleScope.launch {
            val years = db.appDao().getAnoEscolarByUserId(auth.currentUser?.uid ?: "")
            val treeItems = mutableListOf<TreeItem>()

            for (year in years) {
                treeItems.add(TreeItem.AnoItem(year))

                val colegios = db.appDao().getColegiosByAnoId(year.id)
                for (colegio in colegios) {
                    treeItems.add(TreeItem.ColegioItem(colegio, year.id))

                    val cursos = db.appDao().getCursosByColegioId(colegio.id)
                    for (curso in cursos) {
                        treeItems.add(TreeItem.CursoItem(curso, colegio.id))
                    }
                }
            }

            adapter = HomeAdapter(treeItems,
                onAnoClick = { /* Opcional */ },
                onColegioClick = { /* Opcional */ },
                onCursoClick = { curso ->
                    val intent = Intent(this@HomeActivity, CursoActivity::class.java)
                    intent.putExtra("cursoId", curso.id)
                    startActivity(intent)
                },
                onAddColegio = { anoId -> showAddColegioDialog(anoId) },
                onAddCurso = { colegioId -> showAddCursoDialog(colegioId) }
            )
            binding.rvAnoEscolar.adapter = adapter
        }
    }

    private fun showAddAnoDialog() {
        val input = EditText(this)
        input.hint = "Ej: 2025 - 2026"
        AlertDialog.Builder(this)
            .setTitle("Añadir Año Escolar")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val text = input.text.toString()
                if (text.isNotEmpty()) {
                    lifecycleScope.launch {
                        db.appDao().insertAnoEscolar(AnoEscolar(ano = text, userId = auth.currentUser?.uid ?: ""))
                        refreshData()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showAddColegioDialog(anoId: Int) {
        val input = EditText(this)
        input.hint = "Nombre del Centro"
        AlertDialog.Builder(this)
            .setTitle("Nuevo Centro Escolar")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val text = input.text.toString()
                if (text.isNotEmpty()) {
                    lifecycleScope.launch {
                        db.appDao().insertColegio(Colegio(nombre = text, anoId = anoId))
                        refreshData()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showAddCursoDialog(colegioId: Int) {
        val input = EditText(this)
        input.hint = "Nombre del Curso"
        AlertDialog.Builder(this)
            .setTitle("Nuevo Curso")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val text = input.text.toString()
                if (text.isNotEmpty()) {
                    lifecycleScope.launch {
                        db.appDao().insertCurso(Curso(nombre = text, colegioId = colegioId))
                        refreshData()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
    // Infla el menu
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                auth.signOut()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
                true
            }
            R.id.action_ayuda -> {
                showSimpleDialog("Ayuda", "Para cualquier consulta osbre la aplicación escribir un correo electrónico a: s.perezluis15@gmail.com")
                true
            }
            R.id.action_info -> {
                showSimpleDialog("Info", "Aplicación Verónica, Proyecto intermodular de Desarrollo de aplicaciones multiplataforma por Sergio Pérez Luis para Universidad Alfonso X el Sabio")
                true
            }
            else -> super.onOptionsItemSelected(item)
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

sealed class TreeItem {
    data class AnoItem(val ano: AnoEscolar) : TreeItem()
    data class ColegioItem(val colegio: Colegio, val anoId: Int) : TreeItem()
    data class CursoItem(val curso: Curso, val colegioId: Int) : TreeItem()
}
