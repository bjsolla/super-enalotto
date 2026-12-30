package com.ciro.superenalotto.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EstrazioneDao {

    @Query("SELECT * FROM estrazioni ORDER BY dataEstrazione DESC")
    fun osservaTutte(): Flow<List<EstrazioneEntity>>

    @Query("SELECT * FROM estrazioni ORDER BY dataEstrazione DESC LIMIT :limite")
    suspend fun ultimeEstrazioni(limite: Int): List<EstrazioneEntity>

    @Query("SELECT COUNT(*) FROM estrazioni")
    suspend fun conteggio(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserisci(estrazione: EstrazioneEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserisciTutte(estrazioni: List<EstrazioneEntity>)

    @Query("DELETE FROM estrazioni")
    suspend fun cancellaTutte()
}
