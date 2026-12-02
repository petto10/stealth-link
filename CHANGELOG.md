# Changelog

## 0.5.0-beta.1

- Nuova icona adattiva e variante monocromatica per le icone a tema. Interfaccia verde e azzurra su fondi chiari o antracite, Home con stato Social, batteria quando disponibile, slot attivo e azioni rapide.
- Guida al primo avvio, percorso di recupero con l’associazione esistente e prova sintetica dalla Home. Informativa sulla privacy nell’app e link a GitHub Releases e Issues.
- I tentativi Bluetooth restano distanziati anche con eventi di risveglio ripetuti. Il server correla la scadenza con l’istante del callback e scarta i record Social quando la sottoscrizione si interrompe, mantenendo la riserva temporanea sugli UID della sessione.
- L’inoltro controlla i campi del mittente e della conversazione nel filtro euristico dei codici sensibili. Gli aggiornamenti illeggibili cancellano il vecchio contenuto in coda e i nomi filtrati non riappaiono come titolo di riserva.
- Il confronto dei profili richiede valori attuali per le modifiche sperimentali e segnala i campi non trasferibili. Nuove letture dopo cambio slot o esiti incerti evitano di mostrare valori vecchi come correnti.
- README in italiano e inglese, FAQ, informativa sulla privacy, moduli GitHub Issues e documenti per contributi e sicurezza.

[Note della prima beta](https://github.com/petto10/stealth-link/releases/tag/v0.5.0-beta.1) · [Confronto con Control Center 2](https://github.com/petto10/stealth-link/blob/v0.5.0-beta.1/docs/matrice-control-center-2.md) · [Prove per telefono e controller](https://github.com/petto10/stealth-link/blob/v0.5.0-beta.1/docs/prove-telefono.md)

## 0.4.0-alpha

- Sezioni di configurazione per pulsanti, analogici e grilletti, RGB, audio, vibrazione, display e alimentazione. Stato esplicito di supporto per i valori letti e le operazioni sperimentali.
- Modifiche sperimentali con anteprima, conferma e rilettura. Gestione dell’esito parziale e ripristino esplicito per i valori precedenti disponibili.
- Duplicazione e modifica dei profili locali, backup dei valori leggibili e confronto con il controller. Compatibilità con i backup precedenti.
- Collegamento manuale a GitHub Releases nelle impostazioni. Conservate notifiche estese, paginazione, filtri, Solo notifiche e Laboratorio della 0.3.

[Note 0.4.0-alpha in italiano e inglese](docs/releases/v0.4.0-alpha.md) · [Matrice Control Center 2](docs/matrice-control-center-2.md)

## 0.3.0-alpha

- Testo esteso come impostazione iniziale, con limite di 110 byte UTF‑8 per pagina e 25 ms fra frammenti. Pagine numerate attive nel testo esteso, disattivabili globalmente o per app, con limite selezionabile da due a quattro.
- Titoli numerati con priorità al mittente, opzioni per righe compatte e invio dell’ultima pagina per prima.
- Preferenze esplicite di trasporto conservate durante l’aggiornamento. I campioni del Laboratorio mantengono i propri limiti e intervalli.
- Ripristino manuale del collegamento con la stessa associazione Bluetooth e nuova navigazione Home, Notifiche, Profili e Altro.
- Pannello Configurazione in sola lettura, con letture facoltative di energia, LED di carica, batteria e revisioni. Rinomina e selezione dei profili locali.
- Analizzato il log della 0.2.1 con sei consegne GATT complete e 43 frammenti. Documentate le foto del dettaglio con una soglia visibile intorno a 120 caratteri ASCII e aggiunto il confronto controllato ASCII e più righe nel Laboratorio.

[Note 0.3.0-alpha in italiano e inglese](docs/releases/v0.3.0-alpha.md)

## 0.2.1-alpha

- Prove di lunghezza del corpo da 12 a 255 byte e campioni distinti per ASCII, accenti, emoji e ritorni a capo.
- Ritmo sperimentale dei frammenti da 0 a 300 ms, osservazione delle richieste tardive e fallback facoltativo in avvisi brevi numerati.
- Connessione solo notifiche per isolare Social dal client GATT delle impostazioni.
- Marcatore manuale per l’apertura del dettaglio, con esiti GATT e tempi correlabili per prova.
- Guida aggiornata con le osservazioni sul display della 0.2.0 e l’analisi dei frammenti e delle disconnessioni.

[Note 0.2.1-alpha in italiano e inglese](docs/releases/v0.2.1-alpha.md)

## 0.2.0-alpha

- Trasporto Social esteso sperimentale sul collegamento protetto. Per impostazione iniziale, ogni attributo usa un singolo frame e le conversazioni mostrano il messaggio più recente.
- Confronto sullo stesso campione con e senza frammentazione. Simulatore con MTU 23, 64 e 185 e anteprima dei byte decodificati.
- Diagnostica numerica con MTU Social distinto dall’MTU del client impostazioni, lunghezze richieste ed emesse, contatori e dimensioni dei frammenti.
- Aggiornamento della guida con il riscontro fisico a MTU 23 sulla versione 0.1 e la procedura A/B per verificare la ricomposizione sulla nuova versione.

[Note 0.2.0-alpha in italiano e inglese](docs/releases/v0.2.0-alpha.md)

## 0.1.0-alpha

Prima versione con notifiche Social, simulatore, Laboratorio del display, diagnostica locale e impostazioni del controller in sola lettura. [Note 0.1.0-alpha](docs/releases/v0.1.0-alpha.md) · [Pre-release](https://github.com/petto10/stealth-link/releases/tag/v0.1.0-alpha)
