package com.example.tfg_uax_sergio_perez_2026.data

import android.content.Context
import androidx.room.*

@Dao
interface AppDao {
    @Insert suspend fun insertAnoEscolar(anoEscolar: AnoEscolar): Long
    @Query("SELECT * FROM anos_escolares WHERE userId = :userId") suspend fun getAnoEscolarByUserId(userId: String): List<AnoEscolar>
    @Query("SELECT * FROM anos_escolares WHERE id = :anoId") suspend fun getAnoEscolarById(anoId: Int): AnoEscolar?

    @Insert suspend fun insertColegio(colegio: Colegio): Long
    @Query("SELECT * FROM colegios WHERE anoId = :anoId") suspend fun getColegiosByAnoId(anoId: Int): List<Colegio>
    @Query("SELECT * FROM colegios WHERE id = :colegioId") suspend fun getColegioById(colegioId: Int): Colegio?

    @Insert suspend fun insertCurso(curso: Curso): Long
    @Query("SELECT * FROM cursos WHERE colegioId = :colegioId") suspend fun getCursosByColegioId(colegioId: Int): List<Curso>
    @Query("SELECT * FROM cursos WHERE id = :cursoId") suspend fun getCursoById(cursoId: Int): Curso?
    @Update suspend fun updateCurso(curso: Curso)

    @Insert suspend fun insertAlumno(alumno: Alumno): Long
    @Query("SELECT * FROM alumnos WHERE cursoId = :cursoId") suspend fun getAlumnosByCursoId(cursoId: Int): List<Alumno>
    @Query("SELECT * FROM alumnos WHERE id = :alumnoId") suspend fun getAlumnoById(alumnoId: Int): Alumno?
    @Update suspend fun updateAlumno(alumno: Alumno)

    @Insert suspend fun insertExamen(examen: Examen): Long
    @Query("SELECT * FROM examenes WHERE cursoId = :cursoId") suspend fun getExamenesByCursoId(cursoId: Int): List<Examen>
    @Query("SELECT * FROM examenes WHERE id = :examenId") suspend fun getExamenById(examenId: Int): Examen?
    @Update suspend fun updateExamen(examen: Examen)
    @Delete suspend fun deleteExamen(examen: Examen)

    @Insert suspend fun insertExamenAlumno(examenAlumno: ExamenAlumno): Long
    @Query("SELECT * FROM examenes_alumnos WHERE alumnoId = :alumnoId") suspend fun getExamenesAlumnoByAlumnoId(alumnoId: Int): List<ExamenAlumno>
    @Update suspend fun updateExamenAlumno(examenAlumno: ExamenAlumno)

    @Insert suspend fun insertTarea(tarea: Tarea): Long
    @Query("SELECT * FROM tareas WHERE cursoId = :cursoId") suspend fun getTareasByCursoId(cursoId: Int): List<Tarea>
    @Query("SELECT * FROM tareas WHERE id = :tareaId") suspend fun getTareaById(tareaId: Int): Tarea?
    @Update suspend fun updateTarea(tarea: Tarea)
    @Delete suspend fun deleteTarea(tarea: Tarea)

    @Insert suspend fun insertTareaAlumno(tareaAlumno: TareaAlumno): Long
    @Query("SELECT * FROM tareas_alumnos WHERE alumnoId = :alumnoId") suspend fun getTareasAlumnoByAlumnoId(alumnoId: Int): List<TareaAlumno>
    @Update suspend fun updateTareaAlumno(tareaAlumno: TareaAlumno)

    @Insert suspend fun insertIncidencia(incidencia: Incidencia): Long
    @Query("SELECT * FROM incidencias WHERE cursoId = :cursoId") suspend fun getIncidenciasByCursoId(cursoId: Int): List<Incidencia>
    @Query("SELECT * FROM incidencias WHERE alumnoId = :alumnoId") suspend fun getIncidenciasByAlumnoId(alumnoId: Int): List<Incidencia>
    @Query("SELECT * FROM incidencias WHERE id = :id") suspend fun getIncidenciaById(id: Int): Incidencia?
    @Update suspend fun updateIncidencia(incidencia: Incidencia)
    @Delete suspend fun deleteIncidencia(incidencia: Incidencia)
}

@Database(entities = [
    AnoEscolar::class,
    Colegio::class,
    Curso::class,
    Alumno::class,
    Examen::class,
    ExamenAlumno::class,
    Tarea::class,
    TareaAlumno::class,
    Incidencia::class
], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
    @Volatile private var INSTANCE: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}