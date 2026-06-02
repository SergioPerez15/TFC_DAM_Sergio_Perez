package com.example.tfg_uax_sergio_perez_2026.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(tableName = "anos_escolares")
data class AnoEscolar(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ano: String,
    val userId: String
)

@Entity(tableName = "colegios",
    foreignKeys = [ForeignKey(
        entity = AnoEscolar::class,
        parentColumns = ["id"],
        childColumns = ["anoId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Colegio(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val anoId: Int
)

@Entity(tableName = "cursos",
    foreignKeys = [ForeignKey(
        entity = Colegio::class,
        parentColumns = ["id"],
        childColumns = ["colegioId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Curso(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val colegioId: Int,
    val asignatura: String = "",
    val descripcion: String = "",
    val tutor: String = "",
    val telefonoTutor: String = "",
    val horarioLunes: String = "",
    val horarioMartes: String = "",
    val horarioMiercoles: String = "",
    val horarioJueves: String = "",
    val horarioViernes: String = ""
)

@Entity(tableName = "alumnos",
    foreignKeys = [ForeignKey(
        entity = Curso::class,
        parentColumns = ["id"],
        childColumns = ["cursoId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Alumno(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val cursoId: Int,
    val detalles: String = "",
    val nombrePadre: String = "",
    val nombreMadre: String = "",
    val metodoContacto: String = "",
    val telefonoPadres: String = "",
    val emailPadres: String = ""
)

@Entity(tableName = "examenes",
    foreignKeys = [ForeignKey(
        entity = Curso::class,
        parentColumns = ["id"],
        childColumns = ["cursoId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Examen(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cursoId: Int,
    val fecha: String,
    val titulo: String,
    val descripcion: String
)

@Entity(tableName = "examenes_alumnos",
    foreignKeys = [
        ForeignKey(
            entity = Alumno::class,
            parentColumns = ["id"],
            childColumns = ["alumnoId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Examen::class,
            parentColumns = ["id"],
            childColumns = ["examenId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ExamenAlumno(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val alumnoId: Int,
    val examenId: Int,
    val valor: Double = 0.0,
    val nota: Double = 0.0
)

@Entity(tableName = "tareas",
    foreignKeys = [ForeignKey(
        entity = Curso::class,
        parentColumns = ["id"],
        childColumns = ["cursoId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class Tarea(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cursoId: Int,
    val fecha: String,
    val titulo: String,
    val descripcion: String
)

@Entity(tableName = "tareas_alumnos",
    foreignKeys = [
        ForeignKey(
            entity = Alumno::class,
            parentColumns = ["id"],
            childColumns = ["alumnoId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Tarea::class,
            parentColumns = ["id"],
            childColumns = ["tareaId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TareaAlumno(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val alumnoId: Int,
    val tareaId: Int,
    val completada: Boolean = false
)

@Entity(tableName = "incidencias",
    foreignKeys = [
        ForeignKey(
            entity = Curso::class,
            parentColumns = ["id"],
            childColumns = ["cursoId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Alumno::class,
            parentColumns = ["id"],
            childColumns = ["alumnoId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Incidencia(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fecha: String,
    val titulo: String,
    val descripcion: String,
    val tipo: String,
    val cursoId: Int? = null,
    val alumnoId: Int? = null
)
