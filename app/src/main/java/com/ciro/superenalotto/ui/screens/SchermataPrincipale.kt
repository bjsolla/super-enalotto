package com.ciro.superenalotto.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ciro.superenalotto.data.local.GiocataEntity
import com.ciro.superenalotto.data.repository.ImportExportUtil
import com.ciro.superenalotto.domain.ModalitaStatistica
import com.ciro.superenalotto.domain.Schedina
import com.ciro.superenalotto.ui.GeneratoreUiState
import com.ciro.superenalotto.ui.GeneratoreViewModel
import com.ciro.superenalotto.ui.components.BadgeJolly
import com.ciro.superenalotto.ui.components.BadgeSuperStar
import com.ciro.superenalotto.ui.components.SferaNumero
import java.io.File

private val opzioniRapideColonne = listOf(1, 3, 5, 10)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SchermataPrincipale(viewModel: GeneratoreViewModel = viewModel()) {
    val stato by viewModel.uiState.collectAsState()
    var mostraDialogManuale by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Generatore colonne") })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Archivio: ${stato.numeroEstrazioniArchiviate} estrazioni analizzate",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            stato.messaggio?.let { messaggio ->
                item {
                    Snackbar(
                        action = {
                            TextButton(onClick = { viewModel.pulisciMessaggio() }) { Text("OK") }
                        }
                    ) { Text(messaggio) }
                }
            }

            item {
                CardArchivio(
                    stato = stato,
                    onAggiorna = { viewModel.aggiornaArchivio() },
                    onApriManuale = { mostraDialogManuale = true },
                    onCambiaUrl = { viewModel.impostaUrlApiArchivio(it) }
                )
            }

            item { CardStatisticheNumeri(stato) }

            item {
                CardUltimoSei(
                    stato = stato,
                    onSalva = { data, luogo, montepremi -> viewModel.impostaUltimoSei(data, luogo, montepremi) }
                )
            }

            if (stato.schedine.isNotEmpty()) {
                items(stato.schedine) { schedina ->
                    CardSchedina(schedina, onSalva = { viewModel.salvaGiocata(schedina) })
                }
            }

            item { CardNumeroColonne(stato.numeroColonne, viewModel::impostaNumeroColonne) }

            item { CardModalita(stato.modalita, viewModel::impostaModalita) }

            item { CardOpzioni(stato, viewModel) }

            item {
                Button(
                    onClick = { viewModel.generaColonne() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Genera colonne")
                }
            }

            if (stato.schedine.isNotEmpty()) {
                item {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    Button(
                        onClick = { condividiSchedine(context, stato.schedine) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Copia / esporta schedine")
                    }
                }
            }

            item {
                CardLeMieGiocate(
                    stato = stato,
                    onVerifica = { viewModel.verificaGiocate() },
                    suggerimentoPer = { viewModel.suggerimentoPer(it) }
                )
            }
        }
    }

    if (mostraDialogManuale) {
        DialogEstrazioneManuale(
            errore = stato.erroreManuale,
            onDismiss = {
                mostraDialogManuale = false
                viewModel.pulisciErroreManuale()
            },
            onConferma = { data, n1, n2, n3, n4, n5, n6, jolly, superStar ->
                viewModel.aggiungiEstrazioneManuale(data, n1, n2, n3, n4, n5, n6, jolly, superStar) {
                    mostraDialogManuale = false
                }
            }
        )
    }
}

@Composable
private fun CardArchivio(
    stato: GeneratoreUiState,
    onAggiorna: () -> Unit,
    onApriManuale: () -> Unit,
    onCambiaUrl: (String) -> Unit
) {
    var mostraImpostazioni by rememberSaveable { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Archivio estrazioni", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onAggiorna,
                    enabled = !stato.sincronizzazioneInCorso,
                    modifier = Modifier.weight(1f)
                ) {
                    if (stato.sincronizzazioneInCorso) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(16.dp).width(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text("Aggiorna archivio")
                }
                OutlinedButton(onClick = onApriManuale, modifier = Modifier.weight(1f)) {
                    Text("Aggiungi manuale")
                }
            }

            TextButton(onClick = { mostraImpostazioni = !mostraImpostazioni }) {
                Text(if (mostraImpostazioni) "Nascondi impostazioni endpoint" else "Impostazioni endpoint archivio")
            }

            if (mostraImpostazioni) {
                var urlLocale by remember(stato.urlApiArchivio) { mutableStateOf(stato.urlApiArchivio) }
                Text(
                    text = "Non esiste un'API ufficiale gratuita del SuperEnalotto: indica qui l'indirizzo " +
                        "(https://...) di un servizio che restituisca le estrazioni in formato JSON " +
                        "(stessa struttura dell'import manuale). \"Aggiorna archivio\" scarica da qui e " +
                        "aggiunge solo le estrazioni mancanti.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = urlLocale,
                    onValueChange = { urlLocale = it },
                    label = { Text("URL endpoint JSON") },
                    placeholder = { Text("https://tuo-servizio.example.com/estrazioni.json") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { onCambiaUrl(urlLocale) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Salva endpoint")
                }
            }
        }
    }
}

/**
 * Mostra i numeri più frequenti e quelli più "in ritardo" (che non escono da più
 * tempo) nella finestra di estrazioni analizzata. Puro riepilogo statistico: non
 * implica alcuna maggiore probabilità di uscita futura (le estrazioni sono indipendenti).
 */
@Composable
private fun CardStatisticheNumeri(stato: GeneratoreUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Statistiche numeri (ultime ${stato.numeroEstrazioniArchiviate} estrazioni analizzate)",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (stato.statistiche.isEmpty()) {
                Text("Nessuna statistica disponibile: aggiungi o aggiorna l'archivio.", style = MaterialTheme.typography.bodyMedium)
            } else {
                Text("Numeri più frequenti", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(6.dp))
                RigaNumeriConEtichetta(stato.numeriPiuFrequenti) { "${it.frequenza}×" }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Numeri più in ritardo", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(6.dp))
                RigaNumeriConEtichetta(stato.numeriPiuInRitardo) { "${it.ritardo} estr. fa" }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Frequenza e ritardo descrivono solo le estrazioni passate: ogni estrazione è " +
                        "indipendente dalle precedenti e non aumenta né riduce la probabilità futura di un numero.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun RigaNumeriConEtichetta(
    valori: List<com.ciro.superenalotto.domain.StatisticaNumero>,
    etichetta: (com.ciro.superenalotto.domain.StatisticaNumero) -> String
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(valori) { stat ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SferaNumero(stat.numero)
                Spacer(modifier = Modifier.height(2.dp))
                Text(etichetta(stat), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/**
 * Card "Ultimo 6": mostra data, luogo e montepremi dell'ultima combinazione vincente
 * da 6 numeri. Non esiste un'API ufficiale per recuperare questo dato automaticamente,
 * quindi è preimpostato (vedi Preferenze) e può essere aggiornato manualmente dall'utente.
 */
@Composable
private fun CardUltimoSei(
    stato: GeneratoreUiState,
    onSalva: (String, String, String) -> Unit
) {
    var mostraModifica by rememberSaveable { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Ultimo \"6\" centrato", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "${stato.dataUltimoSei} · ${stato.luogoUltimoSei} · ${stato.montepremiUltimoSei}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Dato aggiornato manualmente (non esiste un'API ufficiale che lo fornisca): " +
                    "modificalo appena viene centrato un nuovo \"6\".",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(6.dp))

            TextButton(onClick = { mostraModifica = !mostraModifica }) {
                Text(if (mostraModifica) "Nascondi modifica" else "Modifica dato")
            }

            if (mostraModifica) {
                var dataLocale by remember(stato.dataUltimoSei) { mutableStateOf(stato.dataUltimoSei) }
                var luogoLocale by remember(stato.luogoUltimoSei) { mutableStateOf(stato.luogoUltimoSei) }
                var montepremiLocale by remember(stato.montepremiUltimoSei) { mutableStateOf(stato.montepremiUltimoSei) }

                OutlinedTextField(
                    value = dataLocale,
                    onValueChange = { dataLocale = it },
                    label = { Text("Data (AAAA-MM-GG)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = luogoLocale,
                    onValueChange = { luogoLocale = it },
                    label = { Text("Luogo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = montepremiLocale,
                    onValueChange = { montepremiLocale = it },
                    label = { Text("Montepremi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        onSalva(dataLocale, luogoLocale, montepremiLocale)
                        mostraModifica = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Salva")
                }
            }
        }
    }
}

@Composable
private fun DialogEstrazioneManuale(
    errore: String?,
    onDismiss: () -> Unit,
    onConferma: (String, Int, Int, Int, Int, Int, Int, Int?, Int?) -> Unit
) {
    var data by rememberSaveable { mutableStateOf("") }
    var n1 by rememberSaveable { mutableStateOf("") }
    var n2 by rememberSaveable { mutableStateOf("") }
    var n3 by rememberSaveable { mutableStateOf("") }
    var n4 by rememberSaveable { mutableStateOf("") }
    var n5 by rememberSaveable { mutableStateOf("") }
    var n6 by rememberSaveable { mutableStateOf("") }
    var jolly by rememberSaveable { mutableStateOf("") }
    var superStar by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Aggiungi estrazione manuale") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = data,
                    onValueChange = { data = it },
                    label = { Text("Data (AAAA-MM-GG)") },
                    placeholder = { Text("2026-12-27") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CampoNumero("N1", n1) { n1 = it }
                    CampoNumero("N2", n2) { n2 = it }
                    CampoNumero("N3", n3) { n3 = it }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CampoNumero("N4", n4) { n4 = it }
                    CampoNumero("N5", n5) { n5 = it }
                    CampoNumero("N6", n6) { n6 = it }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CampoNumero("Jolly (facolt.)", jolly) { jolly = it }
                    CampoNumero("SuperStar (facolt.)", superStar) { superStar = it }
                }
                if (errore != null) {
                    Text(errore, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConferma(
                    data,
                    n1.toIntOrNull() ?: -1,
                    n2.toIntOrNull() ?: -1,
                    n3.toIntOrNull() ?: -1,
                    n4.toIntOrNull() ?: -1,
                    n5.toIntOrNull() ?: -1,
                    n6.toIntOrNull() ?: -1,
                    jolly.toIntOrNull(),
                    superStar.toIntOrNull()
                )
            }) { Text("Salva") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annulla") }
        }
    )
}

@Composable
private fun CampoNumero(etichetta: String, valore: String, onValore: (String) -> Unit) {
    OutlinedTextField(
        value = valore,
        onValueChange = { nuovo -> if (nuovo.length <= 2 && nuovo.all { it.isDigit() }) onValore(nuovo) },
        label = { Text(etichetta, style = MaterialTheme.typography.labelMedium) },
        singleLine = true,
        modifier = Modifier.width(96.dp)
    )
}

@Composable
private fun CardSchedina(schedina: Schedina, onSalva: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                schedina.numeri.forEach { numero -> SferaNumero(numero) }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                schedina.jolly?.let { BadgeJolly(it) }
                schedina.superStar?.let { BadgeSuperStar(it) }
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(onClick = onSalva, modifier = Modifier.fillMaxWidth()) {
                Text("Salva questa giocata")
            }
        }
    }
}

@Composable
private fun CardLeMieGiocate(
    stato: GeneratoreUiState,
    onVerifica: () -> Unit,
    suggerimentoPer: (GiocataEntity) -> String
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Le mie giocate", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(6.dp))

            val stat = stato.statisticheGiocate
            Text(
                "${stat.totaleSalvate} salvate · ${stat.verificate} verificate · " +
                    "${stat.inAttesa} in attesa · ${stat.conAlmenoDuePunti} con 2+ punti · " +
                    "${stat.combinazioniRipetute} combinazioni ripetute",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onVerifica,
                enabled = !stato.verificaGiocateInCorso,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (stato.verificaGiocateInCorso) {
                    CircularProgressIndicator(modifier = Modifier.height(16.dp).width(16.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Verifica vincite")
            }

            if (stato.giocateSalvate.isEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Non hai ancora salvato nessuna giocata. Genera una colonna e premi \"Salva questa giocata\".",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Spacer(modifier = Modifier.height(10.dp))
                stato.giocateSalvate.take(10).forEach { giocata ->
                    RigaGiocata(giocata, suggerimentoPer(giocata))
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun RigaGiocata(giocata: GiocataEntity, suggerimento: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            giocata.numeri().forEach { numero -> SferaNumero(numero) }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            "Salvata il ${giocata.dataGenerazione}" +
                if (giocata.verificata) {
                    " · confrontata con l'estrazione del ${giocata.dataEstrazioneConfrontata}: " +
                        "${giocata.numeriIndovinati} numeri indovinati" +
                        (if (giocata.jollyIndovinato) ", Jolly ok" else "") +
                        (if (giocata.superStarIndovinato) ", SuperStar ok" else "")
                } else {
                    " · in attesa di verifica"
                },
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(suggerimento, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
private fun CardNumeroColonne(valore: Int, onValore: (Int) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Numero di colonne", style = MaterialTheme.typography.bodyMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Slider(
                    value = valore.toFloat(),
                    onValueChange = { onValore(it.toInt()) },
                    valueRange = 1f..20f,
                    steps = 18,
                    modifier = Modifier.weight(1f)
                )
                Text(valore.toString(), modifier = Modifier.width(28.dp))
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(opzioniRapideColonne) { n ->
                    FilterChip(
                        selected = valore == n,
                        onClick = { onValore(n) },
                        label = { Text(n.toString()) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CardModalita(modalitaSelezionata: ModalitaStatistica, onModalita: (ModalitaStatistica) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Modalità statistica", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            ModalitaStatistica.values().toList().chunked(2).forEach { riga ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    riga.forEach { modalita ->
                        FilterChip(
                            selected = modalita == modalitaSelezionata,
                            onClick = { onModalita(modalita) },
                            label = { Text(modalita.etichetta) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun CardOpzioni(stato: GeneratoreUiState, viewModel: GeneratoreViewModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            RigaInterruttore("Includi Jolly", stato.includiJolly, viewModel::impostaIncludiJolly)
            RigaInterruttore("Includi SuperStar", stato.includiSuperStar, viewModel::impostaIncludiSuperStar)
        }
    }
}

@Composable
private fun RigaInterruttore(etichetta: String, valore: Boolean, onValore: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(etichetta)
        Switch(checked = valore, onCheckedChange = onValore)
    }
}

private fun condividiSchedine(context: Context, schedine: List<Schedina>) {
    val csv = ImportExportUtil.esportaSchedineCsv(schedine.map { it.numeri })
    val cartella = File(context.cacheDir, "exports").apply { mkdirs() }
    val file = File(cartella, "schedine.csv").apply { writeText(csv) }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Condividi schedine"))
}
