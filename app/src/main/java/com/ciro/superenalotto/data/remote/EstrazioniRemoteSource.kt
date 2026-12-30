package com.ciro.superenalotto.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * Recupera il contenuto JSON di un endpoint HTTP configurabile dall'utente, contenente
 * le estrazioni (nello stesso formato accettato da ImportExportUtil.importaJson: un
 * array di oggetti con chiavi data,n1..n6,jolly,superstar).
 *
 * Non essendo disponibile un'API ufficiale, gratuita e documentata del SuperEnalotto,
 * l'app NON chiama un servizio predefinito: l'endpoint va impostato dall'utente nelle
 * impostazioni (es. un proprio backend, un file JSON pubblicato, o una fonte terza di
 * cui si è verificata l'affidabilità e i termini d'uso).
 */
class EstrazioniRemoteSource(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {

    suspend fun scaricaJson(url: String): String = withContext(Dispatchers.IO) {
        require(url.isNotBlank()) { "URL endpoint archivio non configurato" }
        require(url.startsWith("https://") || url.startsWith("http://")) { "URL non valido" }

        val richiesta = Request.Builder().url(url).get().build()
        client.newCall(richiesta).execute().use { risposta ->
            if (!risposta.isSuccessful) {
                throw java.io.IOException("Richiesta fallita: codice ${risposta.code}")
            }
            risposta.body?.string() ?: throw java.io.IOException("Risposta vuota dal server")
        }
    }
}
