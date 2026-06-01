package com.example.tfg_uax_sergio_perez_2026

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.tfg_uax_sergio_perez_2026.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // Si el usuario ya está logeado, se salta directamente a Home
        if (auth.currentUser != null) {
            irAHome()
        }

        acciones()
    }

    private fun acciones() {
        binding.botonIniciarSesion.setOnClickListener {
            val correo = binding.correoElectronico.text.toString()
            val password = binding.campocontraseA.text.toString()

            if (correo.isEmpty() || password.isEmpty()) {
                Snackbar.make(it, "Rellena todos los campos", Snackbar.LENGTH_SHORT).show()
            } else {
                auth.signInWithEmailAndPassword(correo, password).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        irAHome()
                    } else {
                        Snackbar.make(it, "Error al iniciar sesión: ${task.exception?.message}", Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }

        binding.botonRegistrarse.setOnClickListener {
            val email = binding.correoElectronico.text.toString()
            val password = binding.campocontraseA.text.toString()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Snackbar.make(it, "Registro exitoso", Snackbar.LENGTH_SHORT).show()
                        } else {
                            Snackbar.make(it, "Error al registrarse: ${task.exception?.message}", Snackbar.LENGTH_SHORT).show()
                        }
                    }
            } else {
                Snackbar.make(it, "Rellena todos los campos", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun irAHome() {
        // NOTA: Debes crear la clase HomeActivity para que esta línea no dé error
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }
}