# Architettura · Stealth Link

Stealth Link 0.4 collega il listener Android a un motore Kotlin puro e a un trasporto selezionabile. Un servizio Android di tipo `connectedDevice` mantiene il collegamento reale indipendente dall’Activity. La sessione reale si attiva dall’interfaccia e rimane soggetta alle regole del sistema e del produttore del telefono.

| Componente | Compito |
|---|---|
| `core/social` | Modello dei messaggi, filtri, formati compatto ed esteso, deduplicazione e accorpamento con scadenza. |
| `core/protocol` | Codec Social, correlazione UID, scelta dei limiti per record, frammenti e simulatore con MTU configurabile. |
| `app/ble` | Server GATT Social e client GATT delle impostazioni, identità del peer e sottoscrizioni, servizio foreground, timeout, riconnessione, diagnostica numerica e operazioni di configurazione con rilettura. |
| `PhoneNotificationListener` | Estrazione degli extra, contenuto MessagingStyle e forme alternative, esclusione di categorie e codici riconosciuti come sensibili. |
| `CompanionController` | Stato condiviso tra UI, listener e trasporti. Applica le preferenze, serializza le consegne e scarta i dati in coda sulle transizioni di privacy. |
| `app/ui` | Material 3, navigazione Home, Notifiche, Profili e Altro, risorse italiane e inglesi. |
| `app/profiles` | Profili in memoria locale, duplicazione, modifica e profilo attivo locale. Validazione, archivio JSON versionato, backup dei valori effettivamente leggibili e confronto con il controller. |
| `app/configuration` | Modello delle letture, comandi consentiti, anteprima di modifiche, validazione e verifica prima e dopo ciascuna scrittura. |

## Compatibilità Social

Il telefono è il server GATT per Social e il client GATT per le impostazioni. Le nuove installazioni usano il testo esteso con limite iniziale di 110 byte UTF‑8 per pagina e 25 ms fra frammenti. La suddivisione è inizialmente attiva nel testo esteso, con un massimo di quattro pagine e un consenso per app disattivabile. L’aggiornamento conserva una scelta di trasporto già effettuata. Il profilo compatibile usa una risposta a singolo frame per attributo. Entrambi mantengono l’evento di aggiunta, la categoria Social e lo schema UID con otto bit variabili. Il record mantiene la modalità scelta e il server dimensiona i frame in base al proprio callback MTU. Il client delle impostazioni può chiedere un MTU quando l’opzione estesa è attiva e il client usa lo stesso peer approvato. I due canali riportano separatamente l’MTU. [Protocollo Bluetooth](protocollo-bluetooth.md)

**Connessione solo notifiche** registra il server Social e salta il client delle impostazioni. In modalità normale il client delle impostazioni ha un proprio ciclo di riconnessione. Con **Impostazioni su richiesta** lo stesso client si apre quando necessario. Il server resta registrato quando il client fallisce, così un tentativo delle impostazioni non ricrea il servizio Social. Sullo stesso collegamento fisico Android può comunque riportare eventi a entrambi i ruoli. L’attesa Social è passiva quando il controller è spento o sospeso. In Home, **Ripristina collegamento** ricrea il server Social, conserva la selezione e l’associazione del peer e lascia in uso il client delle impostazioni già connesso.

Il Laboratorio invia lo stesso campione A/B con due modalità di trasporto. Può cambiare il ritardo tra frammenti o inviare più notifiche sintetiche numerate. Le prove a pari byte con ASCII e più righe cambiano solo lo spazio finale di ogni sequenza in un ritorno a capo. Le prove di identificatore e nome app, categorie, aggiornamento e rimozione usano campioni sintetici. Il simulatore emette le richieste e ricompone le risposte a MTU 23, 64 o 185. Apertura del feed, scorrimento, risveglio e altri comportamenti del display si misurano sul controller. [Guida A/B](prove-telefono.md#confronto-ab-a-mtu-23)

## Percorso delle notifiche

1. Il listener estrae i campi disponibili da `MessagingStyle` e dagli extra Android. Il motore applica le regole per sorgente, canale, conversazione e contatto prima di formare la notifica. Il titolo può includere il nome dell’app. Il corpo compatto conserva il messaggio più recente. Il formato esteso può includerne fino a tre, dal più recente, separati da ` · `. Conserva i ritorni a capo del testo originale quando **Righe compatte** è disattivato. Il mittente segue il contenuto quando aggiunge informazione e ha priorità nei titoli delle pagine.
2. La coda tiene in memoria fino a 32 eventi, usa una finestra di 350 ms per accorpare gli aggiornamenti e scade il contenuto in attesa dopo 30 secondi. La deduplicazione delle conversazioni usa identificatori derivati e limitati per cinque minuti. Gli aggiornamenti sostituiscono una voce in coda conservandone l’ordine. Il tentativo di consegna di esito ambiguo rimane segnato nella deduplicazione.
3. Il trasporto invia un evento Social alla volta e conserva il record per le richieste di titolo e corpo. Le risposte rispettano il limite chiesto dal controller e il budget applicativo del record. Le pagine numerate richiedono testo esteso, opzione globale e regola dell’app. Sono consegnate una alla volta come notifiche distinte, fino al limite scelto tra due e quattro. L’ordine di invio è reversibile per il feed che mostra per primi gli avvisi più recenti. In caso di esito ambiguo, la consegna si ferma e le pagine già inviate non vengono ripubblicate automaticamente. In modalità estesa ogni risposta è divisa in frammenti ATT e inviata in ordine aspettando i callback GATT. I record ordinari scadono dopo 30 secondi. I campioni di lunghezza possono rispondere a nuove richieste fino a 120 secondi entro la stessa sessione e la capacità della cache. La visualizzazione richiede una verifica sul display.

## Protezione e diagnostica

L’app richiede un peer associato scelto dall’utente, sottoscrizioni alle caratteristiche e protezione GATT per i dati personali, sia in modalità compatta sia estesa. L’opzione legacy senza protezione dei singoli attributi è circoscritta ai campioni sintetici del Laboratorio. Le notifiche reali restano in RAM con scadenza, vengono espulse al cambio delle regole e sono oscurate o eliminate quando si blocca il telefono se la modalità riservata è attiva. Il filtro dei codici è euristico e si aggiunge alla protezione applicata da Android. La diagnostica esportata registra MTU, attributi richiesti, byte e frammenti, esiti GATT e contatori. Esclude contenuti delle notifiche, identificatori di app e notifiche, regole, nomi dei profili e indirizzi Bluetooth.

## Impostazioni e profili

Il client GATT delle impostazioni conserva lo snapshot osservato. Le operazioni disponibili includono slot attivo (`11 BB`), nomi (`D1 09`), sistema (`D1 06`), le letture facoltative `C2` e `C4` e le caratteristiche GATT standard esposte dal controller per batteria e revisioni. L’assenza di un campo resta rappresentata come tale nel backup e nel confronto. [Protocollo delle impostazioni](protocollo-bluetooth.md#impostazioni-del-controller)

La scrittura sperimentale accetta selezione dello slot, rinomina dello slot attivo e livello del LED di carica. L’utente accetta il gruppo dopo aver visto i valori precedenti e richiesti. La transazione controlla i valori precedenti, invia ciascun comando in sequenza e richiede una nuova lettura. Il risultato distingue campi confermati, incerti e non tentati. Un eventuale ripristino è una nuova transazione esplicita dei soli campi confermati con valori precedenti disponibili. Lo stato verificato nella sessione e la persistenza dopo spegnimento si verificano separatamente.

I profili locali possono essere creati, duplicati e modificati. Il backup di un controller incorpora i valori di configurazione realmente osservati e i metadati degli slot letti. Il confronto rappresenta corrispondenze, differenze e valori presenti su un solo lato. Mapping, analogici, motori, audio e RGB hanno un modello locale anche quando nessuna lettura del firmware è conosciuta. Il profilo attivo locale resta una scelta sul telefono. [Matrice con Control Center 2](matrice-control-center-2.md)

## Dati locali

Le regole si salvano come preferenze private. Le notifiche e le bozze di test hanno vita limitata all’app in esecuzione. I profili risiedono nella directory esclusa dal backup Android. L’utente sceglie manualmente la destinazione dei file esportati. Il manifest dell’APK non richiede `INTERNET` e l’app non include SDK di telemetria.
