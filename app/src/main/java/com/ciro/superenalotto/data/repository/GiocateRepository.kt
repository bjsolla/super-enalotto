package com.ciro.superenalotto.data.repository

import com.ciro.superenalotto.data.local.AppDatabase
import com.ciro.superenalotto.data.local.GiocataEntity
import com.ciro.superenalotto.domain.AnalisiGiocate
import com.ciro.superenalotto.domain.Schedina
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class GiocateRepository(private val db: AppDatabase) {

    val giocateSalvate: Flow<List<GiocataEntity>> = db.giocataDao().osservaTutte()

    suspend fun salva(schedina: Schedina, modalitaUsata: String) {
        val oggi = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        db.giocataDao().inserisci(
            GiocataEntity(
                dataGenerazione = oggi,
                numeriCsv = schedina.numeri.sorted().joinToString(","),
                jolly = schedina.jolly,
                superStar = schedina.superStar,
                modalitaUsata = modalitaUsata
            )
        )
    }

    /**
     * Confronta tutte le giocate non ancora verificate con le estrazioni in archivio
     * successive alla loro data di salvataggio. Ritorna quante giocate sono state
     * aggiornate con un esito (0 se non ci sono ancora estrazioni successive).
     */
    suspend fun verificaGiocate(): Int {
        val nonVerificate = db.giocataDao().nonVerificate()
        if (nonVerificate.isEmpty()) return 0

        val estrazioni = db.estrazioneDao().ultimeEstrazioni(Int.MAX_VALUE)
        var aggiornate = 0

        for (giocata in nonVerificate) {
            val esito = AnalisiGiocate.verifica(giocata, estrazioni) ?: continue
            db.giocataDao().aggiorna(
                giocata.copy(
                    verificata = true,
                    dataEstrazioneConfrontata = esito.dataEstrazioneConfrontata,
                    numeriIndovinati = esito.numeriIndovinati,
                    jollyIndovinato = esito.jollyIndovinato,
                    superStarIndovinato = esito.superStarIndovinato
                )
            )
            aggiornate++
        }
        return aggiornate
    }
}
