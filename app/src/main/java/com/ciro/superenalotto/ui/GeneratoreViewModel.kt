package com.ciro.superenalotto.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ciro.superenalotto.data.local.AppDatabase
import com.ciro.superenalotto.data.local.EstrazioneEntity
import com.ciro.superenalotto.data.local.GiocataEntity
import com.ciro.superenalotto.data.local.Preferenze
import com.ciro.superenalotto.data.repository.EsitoValidazione
import com.ciro.superenalotto.data.repository.EstrazioniRepository
import com.ciro.superenalotto.data.repository.GiocateRepository
import com.ciro.superenalotto.domain.AnalisiGiocate
import com.ciro.superenalotto.domain.ModalitaStatistica
import com.ciro.superenalotto.domain.MotoreStatistico
import com.ciro.superenalotto.domain.Schedina
import com.ciro.superenalotto.domain.StatisticaNumero
import com.ciro.superenalotto.domain.StatisticheGiocate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GeneratoreUiState(
    val numeroColonne: Int = 3,
    val modalita: ModalitaStatistica = ModalitaStatistica.CASUALE,
    val includiJolly: Boolean = true,
    val includiSuperStar: Boolean = true,
    val finestraEstrazioni: Int = 100,
    val schedine: List<Schedina> = emptyList(),
    val statistiche: List<StatisticaNumero> = emptyList(),
    val numeroEstrazioniArchiviate: Int = 0,
    val urlApiArchivio: String = "",
    val sincronizzazioneInCorso: Boolean = false,
    val messaggio: String? = null,
    val erroreManuale: String? = null,
    val giocateSalvate: List<GiocataEntity> = emptyList(),
    val statisticheGiocate: StatisticheGiocate = StatisticheGiocate(0, 0, 0, 0, 0),
    val verificaGiocateInCorso: Boolean = false,
    val dataUltimoSei: String = "",
    val luogoUltimoSei: String = "",
    val montepremiUltimoSei: String = ""
) {
    /** Numeri con la frequenza più alta nella finestra di estrazioni analizzata. */
    val numeriPiuFrequenti: List<StatisticaNumero>
        get() = statistiche.sortedByDescending { it.frequenza }.take(10)

    /** Numeri "più in ritardo": quelli che non escono da più tempo nella finestra analizzata. */
    val numeriPiuInRitardo: List<StatisticaNumero>
        get() = statistiche.sortedByDescending { it.ritardo }.take(10)
}

class GeneratoreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = EstrazioniRepository(AppDatabase.ottieni(application))
    private val giocateRepository = GiocateRepository(AppDatabase.ottieni(application))
    private val motore = MotoreStatistico()
    private val preferenze = Preferenze(application)

    private val _uiState = MutableStateFlow(GeneratoreUiState())
    val uiState: StateFlow<GeneratoreUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = _uiState.value.copy(
            urlApiArchivio = preferenze.urlApiArchivio,
            dataUltimoSei = preferenze.dataUltimoSei,
            luogoUltimoSei = preferenze.luogoUltimoSei,
            montepremiUltimoSei = preferenze.montepremiUltimoSei
        )
        viewModelScope.launch {
            repository.inizializzaSeVuoto()
            aggiornaStatistiche()
        }
        viewModelScope.launch {
            giocateRepository.giocateSalvate.collect { giocate ->
                _uiState.value = _uiState.value.copy(
                    giocateSalvate = giocate,
                    statisticheGiocate = AnalisiGiocate.calcolaStatistiche(giocate)
                )
            }
        }
    }

    fun impostaNumeroColonne(valore: Int) {
        _uiState.value = _uiState.value.copy(numeroColonne = valore.coerceIn(1, 200))
    }

    fun impostaModalita(modalita: ModalitaStatistica) {
        _uiState.value = _uiState.value.copy(modalita = modalita)
    }

    fun impostaIncludiJolly(valore: Boolean) {
        _uiState.value = _uiState.value.copy(includiJolly = valore)
    }

    fun impostaIncludiSuperStar(valore: Boolean) {
        _uiState.value = _uiState.value.copy(includiSuperStar = valore)
    }

    fun impostaFinestraEstrazioni(valore: Int) {
        _uiState.value = _uiState.value.copy(finestraEstrazioni = valore)
        viewModelScope.launch { aggiornaStatistiche() }
    }

    private suspend fun aggiornaStatistiche() {
        val estrazioni = repository.ultime(_uiState.value.finestraEstrazioni)
        _uiState.value = _uiState.value.copy(
            statistiche = motore.calcolaStatistiche(estrazioni),
            numeroEstrazioniArchiviate = estrazioni.size
        )
    }

    fun generaColonne() {
        viewModelScope.launch {
            aggiornaStatistiche()
            val stato = _uiState.value
            val schedine = motore.generaColonne(
                quantita = stato.numeroColonne,
                modalita = stato.modalita,
                statistiche = stato.statistiche,
                includiJolly = stato.includiJolly,
                includiSuperStar = stato.includiSuperStar
            )
            _uiState.value = stato.copy(schedine = schedine)
        }
    }

    fun impostaUrlApiArchivio(url: String) {
        preferenze.urlApiArchivio = url
        _uiState.value = _uiState.value.copy(urlApiArchivio = url)
    }

    /**
     * "Aggiorna archivio": scarica dall'endpoint configurato e inserisce solo le
     * estrazioni mancanti. Richiede che l'utente abbia impostato un URL valido
     * (non esiste un'API ufficiale gratuita predefinita per il SuperEnalotto).
     */
    fun aggiornaArchivio() {
        val url = _uiState.value.urlApiArchivio
        if (url.isBlank()) {
            _uiState.value = _uiState.value.copy(
                messaggio = "Imposta prima l'URL dell'endpoint archivio nelle impostazioni"
            )
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(sincronizzazioneInCorso = true, messaggio = null)
            try {
                val nuove = repository.aggiornaDaRemoto(url)
                aggiornaStatistiche()
                _uiState.value = _uiState.value.copy(
                    sincronizzazioneInCorso = false,
                    messaggio = if (nuove > 0) {
                        "Archivio aggiornato: $nuove nuove estrazioni"
                    } else {
                        "Archivio già aggiornato, nessuna nuova estrazione trovata"
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    sincronizzazioneInCorso = false,
                    messaggio = "Aggiornamento non riuscito: ${e.message ?: "errore sconosciuto"}"
                )
            }
        }
    }

    /** Aggiunge un'estrazione inserita manualmente dall'utente, con validazione. */
    fun aggiungiEstrazioneManuale(
        data: String,
        n1: Int, n2: Int, n3: Int, n4: Int, n5: Int, n6: Int,
        jolly: Int?,
        superStar: Int?,
        alSuccesso: () -> Unit
    ) {
        viewModelScope.launch {
            val estrazione = EstrazioneEntity(
                dataEstrazione = data.trim(),
                n1 = n1, n2 = n2, n3 = n3, n4 = n4, n5 = n5, n6 = n6,
                jolly = jolly, superStar = superStar
            )
            when (val esito = repository.aggiungiManuale(estrazione)) {
                is EsitoValidazione.Errore -> {
                    _uiState.value = _uiState.value.copy(erroreManuale = esito.messaggio)
                }
                EsitoValidazione.Ok -> {
                    _uiState.value = _uiState.value.copy(erroreManuale = null, messaggio = "Estrazione aggiunta all'archivio")
                    aggiornaStatistiche()
                    alSuccesso()
                }
            }
        }
    }

    fun pulisciErroreManuale() {
        _uiState.value = _uiState.value.copy(erroreManuale = null)
    }

    fun importaCsv(contenuto: String) {
        viewModelScope.launch {
            val righe = repository.importaCsv(contenuto)
            aggiornaStatistiche()
            _uiState.value = _uiState.value.copy(messaggio = "Importate $righe estrazioni da CSV")
        }
    }

    fun importaJson(contenuto: String) {
        viewModelScope.launch {
            val righe = repository.importaJson(contenuto)
            aggiornaStatistiche()
            _uiState.value = _uiState.value.copy(messaggio = "Importate $righe estrazioni da JSON")
        }
    }

    fun pulisciMessaggio() {
        _uiState.value = _uiState.value.copy(messaggio = null)
    }

    /** Salva una schedina generata tra le "giocate", per poterne seguire l'esito nel tempo. */
    fun salvaGiocata(schedina: Schedina) {
        viewModelScope.launch {
            giocateRepository.salva(schedina, _uiState.value.modalita.etichetta)
            _uiState.value = _uiState.value.copy(messaggio = "Giocata salvata")
        }
    }

    /**
     * Confronta le giocate salvate non ancora verificate con le estrazioni presenti in
     * archivio, aggiornando l'esito di quelle per cui è già disponibile un'estrazione
     * successiva alla data in cui sono state salvate.
     */
    fun verificaGiocate() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(verificaGiocateInCorso = true)
            val aggiornate = giocateRepository.verificaGiocate()
            _uiState.value = _uiState.value.copy(
                verificaGiocateInCorso = false,
                messaggio = if (aggiornate > 0) {
                    "Verificate $aggiornate giocate con le nuove estrazioni"
                } else {
                    "Nessuna nuova estrazione disponibile per verificare le giocate in attesa"
                }
            )
        }
    }

    fun suggerimentoPer(giocata: GiocataEntity): String = AnalisiGiocate.suggerimentoPerGiocata(giocata)

    /** Aggiorna manualmente i dati dell'ultimo "6" centrato (data, luogo, montepremi). */
    fun impostaUltimoSei(data: String, luogo: String, montepremi: String) {
        preferenze.dataUltimoSei = data
        preferenze.luogoUltimoSei = luogo
        preferenze.montepremiUltimoSei = montepremi
        _uiState.value = _uiState.value.copy(
            dataUltimoSei = data,
            luogoUltimoSei = luogo,
            montepremiUltimoSei = montepremi
        )
    }
}
