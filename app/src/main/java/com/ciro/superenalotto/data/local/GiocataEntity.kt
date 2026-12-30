package com.ciro.superenalotto.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Una "giocata": una combinazione che l'utente ha generato e deciso di salvare
 * perché intende giocarla (o l'ha già giocata). Viene confrontata con le estrazioni
 * presenti in archivio successive alla data di generazione per calcolare l'esito.
 *
 * I numeri sono salvati come stringa "n1,n2,n3,n4,n5,n6" (sempre 6, ordinati) per
 * semplicità: non servono query su singoli numeri, solo lettura/confronto per riga.
 */
@Entity(tableName = "giocate")
data class GiocataEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dataGenerazione: String, // AAAA-MM-GG, quando l'utente ha salvato la giocata
    val numeriCsv: String,
    val jolly: Int? = null,
    val superStar: Int? = null,
    val modalitaUsata: String,
    val verificata: Boolean = false,
    val dataEstrazioneConfrontata: String? = null,
    val numeriIndovinati: Int = 0,
    val jollyIndovinato: Boolean = false,
    val superStarIndovinato: Boolean = false
) {
    fun numeri(): List<Int> = numeriCsv.split(",").map { it.trim().toInt() }
}
