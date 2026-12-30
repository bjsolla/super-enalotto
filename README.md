# SuperEnalotto Colonne

App Android nativa (Kotlin + Jetpack Compose + Material 3 + MVVM) per generare colonne del
SuperEnalotto con archivio locale di estrazioni passate e un motore statistico configurabile
(Casuale, Frequenti, Ritardatari, Bilanciato).

## Stack tecnico

- Kotlin, Jetpack Compose, Material 3
- Architettura MVVM (`GeneratoreViewModel` + `GeneratoreUiState`)
- Persistenza locale con Room (SQLite)
- Import storico da CSV o JSON, più inserimento manuale
- **Aggiorna archivio**: scarica da un endpoint HTTP configurabile le estrazioni mancanti e le aggiunge automaticamente (duplicati evitati tramite indice univoco sulla data)
- **Aggiungi estrazione manuale**: form con validazione (6 numeri univoci 1-90, Jolly/SuperStar opzionali, formato data)
- **Le mie giocate**: salva le colonne generate, verifica automaticamente l'esito confrontandole con le estrazioni successive in archivio, mostra statistiche (giocate salvate, verificate, con 2+ punti, combinazioni ripetute) e un suggerimento testuale per ciascuna (sempre con il richiamo che le estrazioni sono indipendenti)
- **Statistiche numeri**: oltre ai numeri più frequenti, mostra anche i numeri più "in ritardo" (che non escono da più estrazioni) nella finestra analizzata
- **Ultimo "6" centrato**: card con data, luogo e montepremi dell'ultima combinazione vincente da 6 numeri, aggiornabile manualmente (non esiste un'API ufficiale che fornisca questo dato)
- Dataset di esempio precaricato al primo avvio (sostituibile con import reale)
- Motore statistico su finestra temporale configurabile (ultime N estrazioni)
- Generazione da 1 a 200 colonne, senza duplicati nella sessione
- Jolly e SuperStar opzionali e indipendenti
- Esportazione/condivisione schedine in CSV

## Struttura del progetto

```
app/src/main/java/com/ciro/superenalotto/
  data/local/        -> Room (Entity, DAO, Database), dataset mock
  data/repository/    -> Repository, import/export CSV e JSON
  domain/             -> Motore statistico e modelli (Schedina, ModalitaStatistica)
  ui/                 -> ViewModel, tema, componenti e schermata principale
.github/workflows/build-apk.yml -> build automatico dell'APK su GitHub Actions
```

## Build in locale (riga di comando)

Il repository non include il binario `gradle-wrapper.jar` (non generabile senza accesso a
internet in questo ambiente). Prima del primo build, genera il wrapper reale con un comando
(richiede Gradle installato una tantum, es. via [SDKMAN](https://sdkman.io) o dal pacchetto
della tua distribuzione):

```bash
gradle wrapper --gradle-version 8.7
```

Da quel momento in poi puoi usare `./gradlew` come di consueto:

```bash
./gradlew assembleDebug      # genera app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease    # build release (non firmato di default)
```

Requisiti: JDK 17, Android SDK (compileSdk 34, minSdk 26) con le build-tools corrispondenti.

## Build in Android Studio

1. Apri la cartella del progetto in Android Studio (Giraffe o successivo).
2. Al primo "Sync Gradle", Android Studio genera automaticamente il wrapper mancante.
3. Usa **Build > Build Bundle(s) / APK(s) > Build APK(s)**, oppure il pulsante Run ▶ per
   installare direttamente su un dispositivo/emulatore collegato.
4. L'APK generato si trova in `app/build/outputs/apk/debug/app-debug.apk`.

## Build automatico in cloud (GitHub Actions)

Il workflow `.github/workflows/build-apk.yml`:

- Si attiva ad ogni push/PR su `main`/`master`, oppure manualmente ("Run workflow").
- Usa `gradle/actions/setup-gradle` per eseguire Gradle direttamente (non richiede il
  wrapper nel repository), sui runner Ubuntu che già includono Android SDK e JDK.
- Compila l'APK debug (job `build`) e, su avvio manuale, anche una build release non
  firmata (job `build-release`).
- Pubblica l'APK come **artifact** scaricabile dalla pagina "Actions" di GitHub, dal tuo
  cellulare, senza bisogno di un computer:
  1. Vai su GitHub → scheda **Actions** del repository.
  2. Apri l'ultima esecuzione del workflow "Build APK".
  3. In fondo alla pagina, nella sezione **Artifacts**, scarica `superenalotto-debug-apk`
     (è uno zip contenente l'APK).

## Installazione su Android

1. Scarica/copia il file `.apk` sul telefono (es. dall'artifact GitHub scaricato con il
   browser o il file manager).
2. Apri il file `.apk` dal browser o dal file manager: Android chiederà di abilitare
   **"Installa app sconosciute"** solo per quella specifica app (il browser o il file
   manager usato per aprirlo) — concedi il permesso solo a quell'app, non in generale.
3. Conferma l'installazione. Se Android mostra un avviso sulla "verifica della firma",
   è normale per un APK di debug/non firmato: puoi verificare la firma con
   `apksigner verify --print-certs app-debug.apk` se vuoi controllarne l'origine prima
   di installare.
4. Avvia l'app "SuperEnalotto Colonne" dalla schermata Home.

## Formato file per l'import storico

**CSV** (intestazione obbligatoria):
```
data,n1,n2,n3,n4,n5,n6,jolly,superstar
2026-12-27,7,14,29,41,63,77,18,52
```

**JSON** (array di oggetti con le stesse chiavi):
```json
[{"data":"2026-12-27","n1":7,"n2":14,"n3":29,"n4":41,"n5":63,"n6":77,"jolly":18,"superstar":52}]
```

## Aggiornamento archivio (importante)

**Non esiste un'API ufficiale e gratuita documentata del SuperEnalotto** che l'app possa
chiamare in autonomia (Sisal/ADM non pubblicano un endpoint pubblico stabile, e un bot
che chiama "me", cioè Claude, non è un servizio dati reale e non sarebbe né gratuito né
affidabile come fonte ufficiale per un gioco a estrazioni indipendenti).

Per questo il pulsante **"Aggiorna archivio"** scarica da un **endpoint HTTP che configuri
tu** (card "Archivio estrazioni" → "Impostazioni endpoint archivio"), nello stesso formato
JSON accettato dall'import manuale:

```json
[{"data":"2026-12-27","n1":7,"n2":14,"n3":29,"n4":41,"n5":63,"n6":77,"jolly":18,"superstar":52}]
```

Opzioni pratiche per popolare questo endpoint:
- Un piccolo backend/script tuo che tiene aggiornato un archivio e lo espone come JSON.
- Un foglio Google Sheets pubblicato come JSON, o un file su GitHub (raw) che aggiorni tu
  dopo ogni estrazione.
- Un servizio di terze parti di cui hai verificato affidabilità e termini d'uso.

L'app inserisce solo le estrazioni con data non già presente in archivio (l'indice univoco
sulla data evita i duplicati), quindi è sicuro richiamare "Aggiorna archivio" più volte.

In alternativa, usa **"Aggiungi manuale"** per inserire a mano una o più estrazioni, con
validazione automatica (data in formato AAAA-MM-GG, 6 numeri univoci tra 1 e 90, Jolly e
SuperStar opzionali tra 1 e 90).

## Le mie giocate

Ogni colonna generata può essere salvata con il pulsante **"Salva questa giocata"**.
Le giocate salvate compaiono nella card **"Le mie giocate"**, dove:

- **"Verifica vincite"** confronta ogni giocata non ancora verificata con la prima
  estrazione in archivio successiva alla data in cui è stata salvata, calcolando quanti
  dei 6 numeri coincidono e se Jolly/SuperStar sono stati indovinati. Serve quindi avere
  in archivio l'estrazione avvenuta dopo il salvataggio (tramite "Aggiorna archivio" o
  "Aggiungi manuale").
- Vengono mostrate statistiche aggregate: quante giocate sono salvate, quante verificate,
  quante con almeno 2 numeri indovinati, quante combinazioni sono state giocate più volte.
- Per ogni giocata viene mostrato un breve commento testuale basato sull'esito. **Non è
  un consiglio statisticamente fondato**: viene sempre ricordato che le estrazioni sono
  indipendenti, quindi rigiocare la stessa combinazione o cambiarla ha sempre la stessa
  probabilità — la scelta resta solo una preferenza personale.

## Numeri in ritardo e ultimo "6"

- **Numeri più in ritardo**: calcolati sulla stessa finestra di estrazioni usata per le
  statistiche di frequenza (l'ultima estrazione in archivio è considerata la più
  recente). Indicano da quante estrazioni un numero non esce, non la probabilità che
  esca alla prossima: ogni estrazione è indipendente dalle precedenti.
- **Ultimo "6"**: la card è preimpostata con l'ultima vincita nota al momento della
  creazione dell'app (11 settembre 2026, Oggiono (LC), 223,2 milioni di euro — fonti:
  Il Giorno, La Nazione). Non esistendo un'API ufficiale per questo dato, va aggiornata
  manualmente dall'utente ("Modifica dato") ogni volta che viene centrato un nuovo "6".

## Regole di generazione

- Ogni colonna contiene 6 numeri univoci da 1 a 90, ordinati crescenti.
- Jolly e SuperStar sono opzionali, indipendenti tra loro e dai 6 numeri principali.
- Le colonne generate in una stessa sessione non sono mai duplicate.

## Disclaimer e gioco responsabile

Le estrazioni del SuperEnalotto sono eventi indipendenti: le statistiche storiche
(frequenza, ritardo) **non garantiscono alcuna vincita** e non modificano la probabilità
delle estrazioni future, che resta sempre la stessa per ogni numero. Questa app è uno
strumento ricreativo. Gioca responsabilmente e nei limiti delle tue possibilità; il gioco
non è consentito ai minori di 18 anni. In caso di difficoltà con il gioco, contatta i
servizi di supporto dedicati (es. numero verde ADM).
