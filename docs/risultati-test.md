# Risultati dei test · Stealth Link 0.5.0-beta.1

Verifica locale con JDK 17, Gradle Wrapper 8.11.1, AGP 8.10.1, Kotlin 2.1.21, Android SDK API 36 e Build Tools 35.0.0.

```sh
./gradlew :core:test :app:testDebugUnitTest :app:testReleaseUnitTest \
  :app:lintDebug :app:lintRelease :app:assembleDebug :app:assembleRelease
```

## Verifica automatica

Sono passati 87 test del modulo `core` e 78 test del modulo Android, per un totale di 165 test distinti. I 78 test Android sono passati sia sulla variante debug sia sulla variante release. Le due build sono riuscite. Android Lint ha registrato zero errori su entrambe le varianti e un avviso sulla disponibilità di una versione più recente di Gradle nella variante debug.

| Area | Verifiche |
|---|---|
| Guida iniziale | Percorsi per simulatore e controller, selezione di associazioni ancora valide per ciascun ruolo GATT e disponibilità del test solo a trasporto pronto. |
| Notifiche | Notifiche sintetiche simulate, limite iniziale di 110 byte, confini di parola e di grafema, pagine numerate, righe compatte, gruppi e deduplicazione. I regressori controllano che le etichette OTP su più righe e i mittenti esclusi dal filtro non passino al trasporto. Il filtro dei codici è euristico. |
| Codec e Laboratorio | MTU da 23 a 517, compatibilità a 12 byte con MTU 23, payload estesi a 254 e 255 byte, richieste ripetute con limiti diversi e tutte le 168 combinazioni di lunghezza, tipo di testo e ritardo del Laboratorio. Dopo una caduta della sottoscrizione, i contenuti vengono dimenticati mentre gli UID già utilizzati restano riservati. |
| Trasporto BLE | Attese progressive indipendenti, limite alle ripartenze anticipate dopo ripetuti avvisi di riattivazione, timer invalidati, conteggio dei tempi dei callback e diagnostica della consegna. L’esito GATT descrive il trasporto. |
| Impostazioni e profili | Readback dei valori, invalidazione dei dati dipendenti dallo slot, esclusione dei campi senza base ripristinabile e trasferimento dei soli campi consentiti dopo conferma. Copertura dei backup locali, dei vettori di protocollo e delle transazioni con timeout o disconnessione. |
| Risorse | Coerenza di 459 chiavi di traduzione fra italiano e inglese. Risorse per l’icona adattiva da Android 8, icona a tema da Android 13 e cinque densità. Contrasto minimo 4,5:1 nelle 11 coppie di colori campionate. |

La revisione ha controllato i limiti delle code e dei record Social, la convalida dei callback per sessione e destinatario, la gestione dei permessi Android e il contenuto della diagnostica. Il controllo dei segreti sulla cronologia Git e sulle modifiche della release non ha trovato credenziali.

## Prova dell’app su Android

Sull’emulatore Android 9 (API 28, x86) l’aggiornamento in-place dalla build debug `0.4.0-alpha` alla build debug `0.5.0-beta.1` con la stessa firma ha conservato tema, lingua e archivio dei profili. L’archivio è stato confrontato byte per byte. La guida iniziale ha aperto il simulatore, che ha decodificato la notifica di prova. Il completamento della guida è stato salvato. Sono state verificate le opzioni di formato delle notifiche, la vista Profili e il passaggio dal tema scuro a quello chiaro.

Le schermate del README sono state catturate dall’app in esecuzione sull’emulatore, in italiano e con dati di prova. [Schermate](../README.md#schermate)

## Distribuzione

Package `dev.stealthcompanion`, `versionName` `0.5.0-beta.1`, `versionCode` 6, API minima 24 e target API 36. Il manifest esclude il permesso Internet. Il workflow verifica firma, impronta del certificato e allineamento prima della pubblicazione. [Pre-release](https://github.com/petto10/stealth-link/releases/tag/v0.5.0-beta.1) · [Firma Android](firma-release.md)

## Prove sullo Stealth Ultra

Nelle prove fisiche sulla `0.2.1-alpha`, 32 byte erano leggibili per intero e il display consentiva più righe e lo scorrimento verticale. Le foto mostravano circa 120 caratteri ASCII e la diagnostica riportava 6 consegne GATT e 43 frammenti senza interruzioni. Il limite preciso del display e la sua dipendenza dal firmware restano da determinare.

Per questa beta restano da provare sul controller la ricezione delle pagine nell’ordine atteso, il recupero del collegamento dopo lo spegnimento, il comportamento con telefono bloccato o durante il gioco e gli effetti delle tre scritture sperimentali. Gli altri controlli di configurazione restano in sola lettura dove il dato è disponibile o nei profili locali. [Guida per telefono e controller](prove-telefono.md) · [Matrice delle funzioni](matrice-control-center-2.md)
