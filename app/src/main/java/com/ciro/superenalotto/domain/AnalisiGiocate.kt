package com.ciro.superenalotto.domain

import com.ciro.superenalotto.data.local.EstrazioneEntity
import com.ciro.superenalotto.data.local.GiocataEntity

data class EsitoVerifica(
    val dataEstrazioneConfrontata: String,
    val numeriIndovinati: Int,
    val jollyIndovinato: Boolean,
    val superStarIndovinato: Boolean
)

data class StatisticheGiocate(
    val totaleSalvate: Int,
    val verificate: Int,
    val inAttesa: Int,
    val conAlmenoDuePunti: Int,
    val combinazioniRipetute: Int
)

object AnalisiGiocate {

    /**
     * Cerca la prima estrazione in archivio con data successiva a quella di
     * generazione della giocata e calcola quanti numeri coincidono (e se Jolly/SuperStar
     * indovinati). Le [estrazioni] possono essere in qualsiasi ordine.
     */
    fun verifica(giocata: GiocataEntity, estrazioni: List<EstrazioneEntity>): EsitoVerifica? {
        val successiva = estrazioni
            .filter { it.dataEstrazione > giocata.dataGenerazione }
            .minByOrNull { it.dataEstrazione }
            ?: return null

        val numeriGiocata = giocata.numeri().toSet()
        val numeriEstratti = successiva.numeriEstratti().toSet()
        val indovinati = numeriGiocata.intersect(numeriEstratti).size

        val jollyOk = giocata.jolly != null && giocata.jolly == successiva.jolly
        val superStarOk = giocata.superStar != null && giocata.superStar == successiva.superStar

        return EsitoVerifica(
            dataEstrazioneConfrontata = successiva.dataEstrazione,
            numeriIndovinati = indovinati,
            jollyIndovinato = jollyOk,
            superStarIndovinato = superStarOk
        )
    }

    fun calcolaStatistiche(giocate: List<GiocataEntity>): StatisticheGiocate {
        val verificate = giocate.filter { it.verificata }
        val combinazioni = giocate.groupBy { it.numeriCsv }
        return StatisticheGiocate(
            totaleSalvate = giocate.size,
            verificate = verificate.size,
            inAttesa = giocate.size - verificate.size,
            conAlmenoDuePunti = verificate.count { it.numeriIndovinati >= 2 },
            combinazioniRipetute = combinazioni.values.count { it.size > 1 }
        )
    }

    /**
     * Suggerimento puramente ricreativo su una giocata già verificata: NON si basa su
     * alcuna reale capacità predittiva (le estrazioni sono indipendenti), ma solo
     * sull'esito ottenuto, per intrattenimento. Include sempre un richiamo a questo.
     */
    fun suggerimentoPerGiocata(giocata: GiocataEntity): String {
        if (!giocata.verificata) {
            return "Giocata non ancora verificata: premi \"Verifica vincite\" dopo la prossima estrazione."
        }
        val base = when {
            giocata.numeriIndovinati >= 4 -> "Ottimo risultato su questa combinazione!"
            giocata.numeriIndovinati == 3 -> "Risultato discreto su questa combinazione."
            giocata.numeriIndovinati in 1..2 -> "Pochi numeri indovinati in questa combinazione."
            else -> "Nessun numero indovinato in questa combinazione."
        }
        return "$base Ricorda: ogni estrazione è indipendente dalle precedenti, quindi rigiocare " +
            "la stessa combinazione o cambiarla ha esattamente la stessa probabilità di vincita. " +
            "La scelta è solo una tua preferenza personale, non una strategia con basi statistiche."
    }
}
