package com.ciro.superenalotto.domain

import com.ciro.superenalotto.data.local.EstrazioneEntity
import kotlin.random.Random

/**
 * Motore di calcolo statistico e generazione colonne.
 *
 * IMPORTANTE (disclaimer): il SuperEnalotto è un gioco a estrazioni indipendenti.
 * Frequenza e ritardo storici NON influenzano la probabilità delle estrazioni future:
 * ogni numero da 1 a 90 ha sempre la stessa probabilità teorica di uscire.
 * Queste statistiche sono offerte solo come criterio di selezione a scopo ricreativo.
 */
class MotoreStatistico(private val random: Random = Random.Default) {

    companion object {
        const val NUMERO_MINIMO = 1
        const val NUMERO_MASSIMO = 90
        const val NUMERI_PER_COLONNA = 6
    }

    /** Calcola frequenza e ritardo per ogni numero 1..90 sulla finestra di estrazioni fornita. */
    fun calcolaStatistiche(estrazioni: List<EstrazioneEntity>): List<StatisticaNumero> {
        val frequenze = IntArray(NUMERO_MASSIMO + 1)
        val ultimaComparsa = IntArray(NUMERO_MASSIMO + 1) { -1 }

        // estrazioni ordinate dalla più recente (indice 0) alla più vecchia
        estrazioni.forEachIndexed { indice, estrazione ->
            estrazione.numeriEstratti().forEach { numero ->
                frequenze[numero]++
                if (ultimaComparsa[numero] == -1) ultimaComparsa[numero] = indice
            }
        }

        return (NUMERO_MINIMO..NUMERO_MASSIMO).map { numero ->
            val ritardo = if (ultimaComparsa[numero] == -1) estrazioni.size else ultimaComparsa[numero]
            StatisticaNumero(numero = numero, frequenza = frequenze[numero], ritardo = ritardo)
        }
    }

    /**
     * Genera da 1 a N colonne, garantendo che non siano duplicate all'interno della stessa sessione.
     */
    fun generaColonne(
        quantita: Int,
        modalita: ModalitaStatistica,
        statistiche: List<StatisticaNumero>,
        includiJolly: Boolean,
        includiSuperStar: Boolean
    ): List<Schedina> {
        require(quantita in 1..200) { "Numero di colonne non valido" }

        val pesi = costruisciPesi(modalita, statistiche)
        val generate = LinkedHashSet<List<Int>>()
        var tentativi = 0
        val tentativiMassimi = quantita * 50 + 200

        while (generate.size < quantita && tentativi < tentativiMassimi) {
            tentativi++
            val colonna = estraiColonna(pesi)
            generate += colonna
        }

        return generate.map { numeri ->
            val restanti = (NUMERO_MINIMO..NUMERO_MASSIMO).filter { it !in numeri }
            Schedina(
                numeri = numeri,
                jolly = if (includiJolly) restanti.random(random) else null,
                superStar = if (includiSuperStar) (NUMERO_MINIMO..NUMERO_MASSIMO).random(random) else null
            )
        }
    }

    private fun costruisciPesi(modalita: ModalitaStatistica, statistiche: List<StatisticaNumero>): Map<Int, Double> {
        return when (modalita) {
            ModalitaStatistica.CASUALE ->
                statistiche.associate { it.numero to 1.0 }

            ModalitaStatistica.FREQUENTI -> {
                val maxFreq = statistiche.maxOfOrNull { it.frequenza }?.coerceAtLeast(1) ?: 1
                statistiche.associate { it.numero to (1.0 + it.frequenza.toDouble() / maxFreq * 4.0) }
            }

            ModalitaStatistica.RITARDATARI -> {
                val maxRitardo = statistiche.maxOfOrNull { it.ritardo }?.coerceAtLeast(1) ?: 1
                statistiche.associate { it.numero to (1.0 + it.ritardo.toDouble() / maxRitardo * 4.0) }
            }

            ModalitaStatistica.BILANCIATO -> {
                val maxFreq = statistiche.maxOfOrNull { it.frequenza }?.coerceAtLeast(1) ?: 1
                val maxRitardo = statistiche.maxOfOrNull { it.ritardo }?.coerceAtLeast(1) ?: 1
                statistiche.associate {
                    val pesoFreq = it.frequenza.toDouble() / maxFreq
                    val pesoRitardo = it.ritardo.toDouble() / maxRitardo
                    it.numero to (1.0 + (pesoFreq + pesoRitardo) / 2.0 * 4.0)
                }
            }
        }
    }

    /** Estrazione pesata senza reinserimento: 6 numeri univoci ordinati crescenti. */
    private fun estraiColonna(pesi: Map<Int, Double>): List<Int> {
        val disponibili = pesi.toMutableMap()
        val scelti = mutableListOf<Int>()

        repeat(NUMERI_PER_COLONNA) {
            val totalePeso = disponibili.values.sum()
            var soglia = random.nextDouble() * totalePeso
            var numeroScelto = disponibili.keys.first()
            for ((numero, peso) in disponibili) {
                soglia -= peso
                if (soglia <= 0.0) {
                    numeroScelto = numero
                    break
                }
            }
            scelti += numeroScelto
            disponibili.remove(numeroScelto)
        }

        return scelti.sorted()
    }
}
