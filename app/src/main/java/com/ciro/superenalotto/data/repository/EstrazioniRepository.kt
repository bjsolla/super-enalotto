package com.ciro.superenalotto.data.repository

import com.ciro.superenalotto.data.local.AppDatabase
import com.ciro.superenalotto.data.local.DatasetMock
import com.ciro.superenalotto.data.local.EstrazioneEntity
import com.ciro.superenalotto.data.remote.EstrazioniRemoteSource
import kotlinx.coroutines.flow.Flow

sealed class EsitoValidazione {
    data object Ok : EsitoValidazione()
    data class Errore(val messaggio: String) : EsitoValidazione()
}

class EstrazioniRepository(
    private val db: AppDatabase,
    private val remoteSource: EstrazioniRemoteSource = EstrazioniRemoteSource()
) {

    val tutteLeEstrazioni: Flow<List<EstrazioneEntity>> = db.estrazioneDao().osservaTutte()

    suspend fun inizializzaSeVuoto() {
        if (db.estrazioneDao().conteggio() == 0) {
            db.estrazioneDao().inserisciTutte(DatasetMock.estrazioniDiEsempio())
        }
    }

    suspend fun ultime(limite: Int): List<EstrazioneEntity> = db.estrazioneDao().ultimeEstrazioni(limite)

    /** Valida e inserisce un'estrazione aggiunta manualmente dall'utente. */
    suspend fun aggiungiManuale(estrazione: EstrazioneEntity): EsitoValidazione {
        val validazione = valida(estrazione)
        if (validazione is EsitoValidazione.Errore) return validazione

        val righeInserite = db.estrazioneDao().inserisci(estrazione)
        return if (righeInserite == -1L) {
            EsitoValidazione.Errore("Esiste già un'estrazione in archivio con questa data")
        } else {
            EsitoValidazione.Ok
        }
    }

    private fun valida(e: EstrazioneEntity): EsitoValidazione {
        if (e.dataEstrazione.isBlank()) {
            return EsitoValidazione.Errore("Inserisci la data dell'estrazione (AAAA-MM-GG)")
        }
        if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(e.dataEstrazione)) {
            return EsitoValidazione.Errore("Formato data non valido: usa AAAA-MM-GG")
        }
        val numeri = e.numeriEstratti()
        if (numeri.any { it !in 1..90 }) {
            return EsitoValidazione.Errore("I 6 numeri devono essere compresi tra 1 e 90")
        }
        if (numeri.toSet().size != 6) {
            return EsitoValidazione.Errore("I 6 numeri devono essere tutti diversi tra loro")
        }
        e.jolly?.let {
            if (it !in 1..90) return EsitoValidazione.Errore("Il Jolly deve essere tra 1 e 90")
        }
        e.superStar?.let {
            if (it !in 1..90) return EsitoValidazione.Errore("Il SuperStar deve essere tra 1 e 90")
        }
        return EsitoValidazione.Ok
    }

    suspend fun importaCsv(contenuto: String): Int {
        val righe = ImportExportUtil.importaCsv(contenuto)
        db.estrazioneDao().inserisciTutte(righe)
        return righe.size
    }

    suspend fun importaJson(contenuto: String): Int {
        val righe = ImportExportUtil.importaJson(contenuto)
        db.estrazioneDao().inserisciTutte(righe)
        return righe.size
    }

    /**
     * Aggiorna l'archivio scaricando il JSON dall'endpoint configurato (vedi
     * EstrazioniRemoteSource) e inserendo solo le estrazioni mancanti: quelle già
     * presenti (stessa data, indice univoco) vengono ignorate automaticamente.
     *
     * Ritorna il numero di estrazioni effettivamente nuove aggiunte all'archivio.
     */
    suspend fun aggiornaDaRemoto(url: String): Int {
        val conteggioPrima = db.estrazioneDao().conteggio()
        val json = remoteSource.scaricaJson(url)
        val righe = ImportExportUtil.importaJson(json)
        if (righe.isEmpty()) {
            throw IllegalStateException("Nessuna estrazione valida trovata nella risposta dell'endpoint")
        }
        db.estrazioneDao().inserisciTutte(righe)
        val conteggioDopo = db.estrazioneDao().conteggio()
        return conteggioDopo - conteggioPrima
    }

    suspend fun cancellaArchivio() {
        db.estrazioneDao().cancellaTutte()
    }
}
