package com.ciro.superenalotto.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * Preferenze semplici dell'app, in particolare l'URL dell'endpoint usato per
 * "Aggiorna archivio". Non esiste un'API ufficiale e gratuita documentata del
 * SuperEnalotto: l'utente deve configurare un endpoint che restituisca un JSON
 * nello stesso formato accettato dall'import manuale (vedi ImportExportUtil),
 * ad esempio un proprio servizio, un foglio pubblicato come JSON, o un archivio
 * di terze parti di cui si è verificata l'affidabilità/i termini d'uso.
 */
class Preferenze(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("superenalotto_prefs", Context.MODE_PRIVATE)

    var urlApiArchivio: String
        get() = prefs.getString(CHIAVE_URL_API, "") ?: ""
        set(valore) = prefs.edit().putString(CHIAVE_URL_API, valore).apply()

    /**
     * Dati dell'ultima combinazione da "6" (jackpot) centrata, mostrati nella card
     * "Ultimo 6". Non esiste un'API ufficiale per recuperarli automaticamente, quindi
     * sono preimpostati con l'ultima vincita nota al momento della creazione dell'app
     * (fonti: Il Giorno/La Nazione) e possono essere aggiornati manualmente dall'utente
     * non appena viene centrato un nuovo "6".
     */
    var dataUltimoSei: String
        get() = prefs.getString(CHIAVE_DATA_SEI, VALORE_DEFAULT_DATA_SEI) ?: VALORE_DEFAULT_DATA_SEI
        set(valore) = prefs.edit().putString(CHIAVE_DATA_SEI, valore).apply()

    var luogoUltimoSei: String
        get() = prefs.getString(CHIAVE_LUOGO_SEI, VALORE_DEFAULT_LUOGO_SEI) ?: VALORE_DEFAULT_LUOGO_SEI
        set(valore) = prefs.edit().putString(CHIAVE_LUOGO_SEI, valore).apply()

    var montepremiUltimoSei: String
        get() = prefs.getString(CHIAVE_MONTEPREMI_SEI, VALORE_DEFAULT_MONTEPREMI_SEI) ?: VALORE_DEFAULT_MONTEPREMI_SEI
        set(valore) = prefs.edit().putString(CHIAVE_MONTEPREMI_SEI, valore).apply()

    companion object {
        private const val CHIAVE_URL_API = "url_api_archivio"
        private const val CHIAVE_DATA_SEI = "data_ultimo_sei"
        private const val CHIAVE_LUOGO_SEI = "luogo_ultimo_sei"
        private const val CHIAVE_MONTEPREMI_SEI = "montepremi_ultimo_sei"

        // Ultimo "6" noto al momento della creazione dell'app: 11 settembre 2026,
        // Oggiono (LC), 223,2 milioni di euro (fonti: Il Giorno, La Nazione).
        const val VALORE_DEFAULT_DATA_SEI = "2026-09-11"
        const val VALORE_DEFAULT_LUOGO_SEI = "Oggiono (LC)"
        const val VALORE_DEFAULT_MONTEPREMI_SEI = "223.200.000 €"
    }
}
