package com.ciro.superenalotto.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GiocataDao {

    @Query("SELECT * FROM giocate ORDER BY dataGenerazione DESC, id DESC")
    fun osservaTutte(): Flow<List<GiocataEntity>>

    @Query("SELECT * FROM giocate WHERE verificata = 0")
    suspend fun nonVerificate(): List<GiocataEntity>

    @Query("SELECT * FROM giocate ORDER BY dataGenerazione DESC, id DESC")
    suspend fun tutte(): List<GiocataEntity>

    @Insert
    suspend fun inserisci(giocata: GiocataEntity): Long

    @Update
    suspend fun aggiorna(giocata: GiocataEntity)
}
