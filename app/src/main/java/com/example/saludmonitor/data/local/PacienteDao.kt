package com.example.saludmonitor.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PacienteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(paciente: PacienteEntity)

    @Query("SELECT * FROM pacientes ORDER BY id DESC")
    fun obtenerTodos(): Flow<List<PacienteEntity>>

    @Delete
    suspend fun eliminar(paciente: PacienteEntity)
}
