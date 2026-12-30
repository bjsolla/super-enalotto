package com.ciro.superenalotto.data.repository

import com.ciro.superenalotto.data.local.EstrazioneEntity
import org.json.JSONArray
import org.json.JSONObject

/**
 * Parsing di file CSV e JSON contenenti estrazioni storiche, per l'import nell'archivio locale.
 *
 * Formato CSV atteso (intestazione obbligatoria):
 * data,n1,n2,n3,n4,n5,n6,jolly,superstar
 * 2026-12-27,7,14,29,41,63,77,18,52
 *
 * Formato JSON atteso: array di oggetti con le stesse chiavi.
 */
object ImportExportUtil {

    fun importaCsv(contenuto: String): List<EstrazioneEntity> {
        val righe = contenuto.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (righe.isEmpty()) return emptyList()

        val intestazione = righe.first().split(",").map { it.trim().lowercase() }
        val indiceDi: (String) -> Int = { chiave -> intestazione.indexOf(chiave) }

        val idxData = indiceDi("data")
        val idxJolly = indiceDi("jolly")
        val idxStar = indiceDi("superstar")
        val idxNumeri = (1..6).map { indiceDi("n$it") }

        return righe.drop(1).mapNotNull { riga ->
            val campi = riga.split(",").map { it.trim() }
            try {
                val numeri = idxNumeri.map { campi[it].toInt() }
                EstrazioneEntity(
                    dataEstrazione = if (idxData >= 0) campi[idxData] else "",
                    n1 = numeri[0], n2 = numeri[1], n3 = numeri[2],
                    n4 = numeri[3], n5 = numeri[4], n6 = numeri[5],
                    jolly = if (idxJolly >= 0) campi.getOrNull(idxJolly)?.toIntOrNull() else null,
                    superStar = if (idxStar >= 0) campi.getOrNull(idxStar)?.toIntOrNull() else null
                )
            } catch (e: Exception) {
                null // riga malformata: viene ignorata invece di interrompere l'import
            }
        }
    }

    fun importaJson(contenuto: String): List<EstrazioneEntity> {
        val array = JSONArray(contenuto)
        val risultato = mutableListOf<EstrazioneEntity>()
        for (i in 0 until array.length()) {
            val obj: JSONObject = array.getJSONObject(i)
            try {
                risultato += EstrazioneEntity(
                    dataEstrazione = obj.optString("data", ""),
                    n1 = obj.getInt("n1"), n2 = obj.getInt("n2"), n3 = obj.getInt("n3"),
                    n4 = obj.getInt("n4"), n5 = obj.getInt("n5"), n6 = obj.getInt("n6"),
                    jolly = if (obj.has("jolly")) obj.optInt("jolly") else null,
                    superStar = if (obj.has("superstar")) obj.optInt("superstar") else null
                )
            } catch (e: Exception) {
                // riga malformata: ignorata
            }
        }
        return risultato
    }

    fun esportaSchedineCsv(schedine: List<List<Int>>): String {
        val sb = StringBuilder("colonna,numeri\n")
        schedine.forEachIndexed { indice, numeri ->
            sb.append(indice + 1).append(',').append(numeri.joinToString(" ")).append('\n')
        }
        return sb.toString()
    }
}
