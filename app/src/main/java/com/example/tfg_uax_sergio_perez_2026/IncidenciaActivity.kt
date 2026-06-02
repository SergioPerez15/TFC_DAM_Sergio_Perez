package com.example.tfg_uax_sergio_perez_2026

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.tfg_uax_sergio_perez_2026.data.AppDatabase
import com.example.tfg_uax_sergio_perez_2026.data.Incidencia
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityIncidenciaBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class IncidenciaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIncidenciaBinding

    private lateinit var db: AppDatabase

    private var incidenciaId: Int = -1

    private var currentIncidencia: Incidencia? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIncidenciaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //Configuracion de toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        db = AppDatabase.getDatabase(this)

        //Recupera el id desde la pantalla anterior
        incidenciaId = intent.getIntExtra("INCIDENCIA_ID", -1)


        loadIncidenciaData()

        //Gestiona boton guardar
        binding.btnGuardar.setOnClickListener {
            saveIncidenciaData()
        }


    }

    //carga los datos de la incidencia desde la base de datos
    private fun loadIncidenciaData() {
        lifecycleScope.launch {
            currentIncidencia = db.appDao().getIncidenciaById(incidenciaId)
            currentIncidencia?.let {
                binding.tvFecha.text = it.fecha
                binding.tvTipo.text = it.tipo
                binding.tvTitulo.text = it.titulo
                binding.etDescripcion.setText(it.descripcion)
                supportActionBar?.title = "Incidencia: ${it.titulo}"
            }

        }
    }

    //carga los datos de la incidencia desde la base de datos
    private fun saveIncidenciaData() {
        currentIncidencia?.let {
            val updated = it.copy(descripcion = binding.etDescripcion.text.toString())
            lifecycleScope.launch {
                db.appDao().updateIncidencia(updated)
                Snackbar.make(binding.root, "Cambios guardados", Snackbar.LENGTH_SHORT).show()
            }
        }

    }

    //gestiona menu del Toolbar
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish() // Cierra la actividad al pulsar atras
                true
            }

            R.id.action_logout -> {
                FirebaseAuth.getInstance().signOut()
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                true
            }

            R.id.action_ayuda -> {
                showSimpleDialog(
                    "Ayuda",
                    "Para cualquier consulta sobre la aplicación escribe un e-mail a: s.perezluis15@gmail.com"
                )
                true
            }

            R.id.action_info -> {
                showSimpleDialog(
                    "Info",
                    "Aplicación Veronica, Proyecto Intermodular de Desarrollo de aplicaciones multiplataforma por Sergio Pérez Luis para Universidad Alfonso X el Sabio"
                )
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
