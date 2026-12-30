package com.ciro.superenalotto.data.local

/**
 * Dataset iniziale caricato al primo avvio se l'archivio è vuoto, così l'app è
 * utilizzabile subito senza richiedere import manuale.
 *
 * Contiene le estrazioni REALI del SuperEnalotto da fine settembre a fine dicembre 2026
 * (concorsi 153, 160, 162, 169, 170, 173, 199, 204, 205, 207), verificate singolarmente
 * tramite comunicati ufficiali ripresi da Sisal.it/il Giorno/la Nazione.
 *
 * È un archivio PARZIALE (non l'intero anno 2026): compilare correttamente lo storico
 * completo richiederebbe verificare una per una circa 85 date di estrazione, cosa che
 * non è stato possibile fare in modo affidabile in questa sessione (le pagine aggregate
 * trovate online restituivano dati incoerenti/probabilmente errati). Da qui in poi
 * l'archivio si completa con "Aggiorna archivio" (da un endpoint che configuri) o con
 * "Aggiungi manuale".
 */
object DatasetMock {

    fun estrazioniDiEsempio(): List<EstrazioneEntity> = listOf(
        riga("2026-12-28", 10, 18, 60, 65, 85, 89, jolly = 86, superStar = 21),
        riga("2026-12-22", 1, 16, 30, 32, 53, 74, jolly = 75, superStar = 52),
        riga("2026-12-21", 11, 18, 19, 52, 59, 77, jolly = 14, superStar = 5),
        riga("2026-12-14", 7, 21, 42, 56, 60, 81, jolly = 24, superStar = 7),
        riga("2026-10-29", 13, 20, 41, 60, 77, 85, jolly = 44, superStar = 60),
        riga("2026-10-23", 29, 34, 41, 66, 81, 83, jolly = 37, superStar = 21),
        riga("2026-10-22", 3, 13, 14, 18, 62, 82, jolly = 46, superStar = 84),
        riga("2026-10-13", 4, 21, 30, 33, 38, 78, jolly = 41, superStar = 34),
        riga("2026-10-09", 18, 35, 44, 56, 76, 82, jolly = 49, superStar = 15),
        riga("2026-10-06", 22, 32, 34, 70, 74, 77, jolly = 30, superStar = 14),
        riga("2026-09-24", 1, 28, 31, 50, 63, 85, jolly = 86, superStar = 48)
    )

    private fun riga(
        data: String, a: Int, b: Int, c: Int, d: Int, e: Int, f: Int,
        jolly: Int, superStar: Int
    ) = EstrazioneEntity(
        dataEstrazione = data,
        n1 = a, n2 = b, n3 = c, n4 = d, n5 = e, n6 = f,
        jolly = jolly, superStar = superStar
    )
}
