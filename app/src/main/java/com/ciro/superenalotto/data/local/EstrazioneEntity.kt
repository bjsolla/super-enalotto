package com.ciro.superenalotto.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Rappresenta una singola estrazione storica del SuperEnalotto.
 * I 6 numeri sono salvati come colonne separate per semplificare query statistiche
 * (frequenza/ritardo) senza dover deserializzare liste ad ogni lettura.
 *
 * L'indice univoco su [dataEstrazione] impedisce di archiviare due volte la stessa
 * estrazione quando si importa/sincronizza più volte (import CSV/JSON, aggiornamento
 * da remoto, inserimento manuale): un conflitto viene ignorato (OnConflictStrategy.IGNORE).
 */
@Entity(
    tableName = "estrazioni",
    indices = [Index(value = ["dataEstrazione"], unique = true)]
)
data class EstrazioneEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dataEstrazione: String, // formato ISO yyyy-MM-dd
    val n1: Int,
    val n2: Int,
    val n3: Int,
    val n4: Int,
    val n5: Int,
    val n6: Int,
    val jolly: Int? = null,
    val superStar: Int? = null
) {
    fun numeriEstratti(): List<Int> = listOf(n1, n2, n3, n4, n5, n6)
}
