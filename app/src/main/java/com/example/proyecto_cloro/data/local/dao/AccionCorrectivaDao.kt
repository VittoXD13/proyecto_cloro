package com.example.proyecto_cloro.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.example.proyecto_cloro.data.local.entity.AccionCorrectivaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccionCorrectivaDao {
    @Query("SELECT * FROM acciones_correctivas")
    fun obtenerTodas(): Flow<List<AccionCorrectivaEntity>>

    @Upsert
    suspend fun guardar(accion: AccionCorrectivaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarDesdeApi(acciones: List<AccionCorrectivaEntity>)

    @Query("DELETE FROM acciones_correctivas WHERE medicionId = :medicionId")
    suspend fun eliminarPorMedicionId(medicionId: Int)

    @Query("DELETE FROM acciones_correctivas")
    suspend fun eliminarTodas()

    @Query(
        """
        UPDATE acciones_correctivas
        SET cerrada = 1, fechaCierre = :fechaCierre, validador = :validador
        WHERE medicionId = :medicionId
        """
    )
    suspend fun cerrar(medicionId: Int, fechaCierre: String, validador: String)
}
