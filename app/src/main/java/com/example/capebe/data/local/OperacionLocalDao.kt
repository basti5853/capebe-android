package com.example.capebe.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface OperacionLocalDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarVueloLocal(vuelo: VueloLocalEntity)

    @Query("SELECT * FROM vuelos_locales ORDER BY id DESC")
    suspend fun obtenerVuelosLocales(): List<VueloLocalEntity>
}