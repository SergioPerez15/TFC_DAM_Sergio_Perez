package com.example.tfg_uax_sergio_perez_2026

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {
    //PRIMER METODO EJECUTADO EN EL CICLO DE VIDA
    //Se encarga de gestionar la parte gráfica y la logica
    lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        acciones();

        setContentView(binding.root)

    }

    private fun acciones() {
        binding.botonIniciarSesion.setOnClickListener {
            //analiza cada uno de los datos de la interfaz
            val correo = binding.correoElectronico.text.toString()
            val contraseña = binding.campocontraseA.text.toString()

            if (correo.isEmpty() || contraseña.isEmpty()) {
                Snackbar.make(it, "Rellena todos los campos", Snackbar.LENGTH_SHORT).show()
            } else {

            }
        }

    }
}