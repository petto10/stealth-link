# Stealth Link

[English](README.en.md)

<img src="docs/images/stealth-link.png" alt="Stealth Link" width="180">

Companion Android indipendente per **Turtle Beach Stealth Ultra**. La beta `0.5.0-beta.1` introduce una guida al primo collegamento e una nuova Home con stato Social, batteria quando disponibile, slot attivo e azioni rapide. L’interfaccia usa Jetpack Compose e Material 3, in italiano e inglese e con tema di sistema, chiaro o scuro.

## Installa e prova

1. Su Android 7.0 o successivo scarica l’APK firmato e controlla il suo SHA‑256 con quello incluso nella pre-release. L’identificativo dell’app è `dev.stealthcompanion` e il codice versione è `6`. Installa la beta sopra una release firmata precedente di Stealth Link per conservare i dati. [Scarica l’APK](https://github.com/petto10/stealth-link/releases/download/v0.5.0-beta.1/stealth-link-0.5.0-beta.1.apk) · [Pre-release e checksum](https://github.com/petto10/stealth-link/releases/tag/v0.5.0-beta.1)
2. Apri **Stealth Link**. La guida iniziale ti accompagna nell’associazione dal menu **App Link** del controller, nei permessi Bluetooth e nell’accesso alle notifiche. Collega il controller e invia un messaggio di prova. **Home → Guida al collegamento** riapre la guida di recupero. [Guida per telefono e controller](docs/prove-telefono.md)
3. Per provare senza hardware, scegli il **Simulatore** e premi **Invia prova**. Il **Laboratorio** permette di personalizzare il messaggio. Per isolare Social su hardware, usa **Connessione solo notifiche** e osserva il display del controller. [Domande frequenti](docs/faq.md)

## Schermate

Schermate della beta in italiano su un emulatore Android 9 (API 28), con il simulatore integrato attivo. **Impostazioni** mostra il tema chiaro.

<a href="docs/images/01-home.png"><img src="docs/images/01-home.png" alt="Home in tema scuro con stato del simulatore, stato delle notifiche e accessi rapidi" width="205"></a>
<a href="docs/images/02-notifiche.png"><img src="docs/images/02-notifiche.png" alt="Notifiche in tema scuro con accesso Android, riservatezza e formato per il display" width="205"></a>
<a href="docs/images/03-profili.png"><img src="docs/images/03-profili.png" alt="Profili in tema scuro con un esempio locale e gli slot del controller" width="205"></a>

<a href="docs/images/04-configurazione-iniziale.png"><img src="docs/images/04-configurazione-iniziale.png" alt="Schermata di benvenuto in tema scuro con i percorsi per controller e simulatore" width="205"></a>
<a href="docs/images/05-impostazioni-chiaro.png"><img src="docs/images/05-impostazioni-chiaro.png" alt="Impostazioni in tema chiaro con le scelte di tema e lingua" width="205"></a>

## Funzioni della beta

- Inoltro su consenso dalle app rese accessibili da Android. Filtri per canale, contatto e conversazione, gestione dei gruppi, deduplicazione, accorpamento e avvisi generici a telefono bloccato.
- Social su Bluetooth protetto, messaggi di prova personalizzabili e coda con riconnessione. Le nuove installazioni usano testo esteso, limite da 110 byte UTF‑8 per pagina, 25 ms tra i frammenti e pagine numerate. La paginazione si regola globalmente o per app. La scelta esplicita di formato delle versioni precedenti viene conservata.
- Simulatore per controllare la ricomposizione e Laboratorio per misurare lunghezza, codifica, righe e scorrimento. Il recupero manuale riusa l’associazione Bluetooth esistente. La diagnostica esportata contiene eventi e misure tecniche.
- **Configurazione** con sei sezioni e letture condizionate al firmware. Gli unici comandi di scrittura sperimentali sono selezione slot, rinomina dello slot attivo e LED di ricarica. Richiedono anteprima, conferma e rilettura. Il resto si può impostare nei **Profili** locali, con duplicazione, acquisizione dei valori leggibili, confronto, importazione ed esportazione.

## Limiti conosciuti

- Una prova fisica con `0.2.1-alpha` ha registrato sei consegne GATT e 43 frammenti. Il display del controller provato mostrava circa 120 caratteri dei campioni ASCII lunghi. Nella vista di dettaglio sono stati osservati più righe e scorrimento. Resa, ordine e capacità del feed dipendono dal firmware. [Dati e procedura A/B](docs/prove-telefono.md#confronto-ab-a-mtu-23)
- Riconnessione, inoltro a telefono bloccato e convivenza con Xbox o PC vanno provati nella beta con il proprio telefono e firmware. Android e il produttore del telefono possono limitare l’accesso alle notifiche e l’esecuzione in background. [Prove in background](docs/prove-telefono.md#3-verifica-le-notifiche-android) · [FAQ](docs/faq.md)
- Rimappatura P1–P4, Pro‑Aim, analogici, grilletti, vibrazione, audio ed effetti RGB sono modificabili nei profili locali. Le letture di stato, display, alimentazione e luminosità dipendono dalle risposte disponibili. Il Laboratorio serve per osservare funzioni come risveglio, apertura automatica o icone. Aggiornamento firmware e ripristino di fabbrica sono fuori dal perimetro del progetto. [Matrice Control Center 2](docs/matrice-control-center-2.md)

## Privacy e aggiornamenti

Le notifiche vengono elaborate sul telefono e inoltrate al controller associato. L’APK è privo del permesso Internet e di telemetria. **Altro → Impostazioni → Informazioni e privacy** descrive dati e permessi. I link GitHub si aprono nel browser su richiesta. [Informativa](docs/privacy.md)

## Build e test

Usa JDK 17, Android SDK Platform 36 e Android Build Tools 35.0.0. Imposta `ANDROID_HOME` o seleziona l’SDK in Android Studio. La prima build scarica Gradle e le dipendenze Maven.

```sh
./gradlew :core:test :app:testDebugUnitTest :app:testReleaseUnitTest :app:lintDebug :app:lintRelease :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

L’APK di debug usa la chiave della macchina di build. Per aggiornare una release pubblica usa l’APK firmato in GitHub Releases. Stealth Link si installa accanto all’app ufficiale. Tieni attiva una sola sessione companion durante le prove fisiche.

## Documentazione e contributi

- [Guida per telefono e controller](docs/prove-telefono.md) · [FAQ](docs/faq.md) · [Risultati dei test](docs/risultati-test.md)
- [Protocollo Bluetooth](docs/protocollo-bluetooth.md) · [Architettura](docs/architettura.md) · [Confronto con Control Center 2](docs/matrice-control-center-2.md)
- [Note della beta](docs/releases/v0.5.0-beta.1.md) · [Changelog](CHANGELOG.md) · [Firma Android](docs/firma-release.md)
- [Segnala un problema](https://github.com/petto10/stealth-link/issues/new/choose) · [Contribuire](CONTRIBUTING.md) · [Sicurezza](SECURITY.md) · [Stato della licenza](docs/licenza.md)

Stealth Link è un progetto indipendente, senza affiliazione con Turtle Beach o Microsoft. L’immagine del controller identifica il dispositivo compatibile. I marchi visibili appartengono ai rispettivi titolari.
