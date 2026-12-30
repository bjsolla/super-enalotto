package com.ciro.superenalotto.domain

enum class ModalitaStatistica(val etichetta: String) {
    CASUALE("Casuale"),
    FREQUENTI("Frequenti"),
    RITARDATARI("Ritardatari"),
    BILANCIATO("Bilanciato")
}

data class Schedina(
    val numeri: List<Int>,
    val jolly: Int? = null,
    val superStar: Int? = null
)

data class StatisticaNumero(val numero: Int, val frequenza: Int, val ritardo: Int)
