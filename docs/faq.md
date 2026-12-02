# FAQ · Stealth Link

[English](#english)

## Italiano

**Dove trovo l’APK e come aggiorno?** Scarica l’APK firmato e `SHA256SUMS.txt` dagli **Assets** della pre-release. Verifica il file scaricato. Android aggiorna una precedente versione firmata con lo stesso certificato. Se usavi una build debug, esporta prima i profili, rimuovi la build debug, installa la beta e poi importa i profili. [GitHub Releases](https://github.com/petto10/stealth-link/releases) · [Installazione passo per passo](prove-telefono.md#1-installa-e-prova-il-simulatore)

**Il controller compare come gamepad, ma Social resta in attesa.** Apri **App Link** sullo Stealth Ultra e verifica la voce associata per Social. Alcuni dispositivi mostrano `STEALTH ANCS` e una voce separata per le impostazioni. Aggiorna l’elenco nell’app, scegli la voce appropriata e usa **Guida al collegamento** dalla Home. Per un primo test puoi usare **Connessione solo notifiche**. [Associazione](prove-telefono.md#2-associa-lo-stealth-ultra)

**Android impedisce di abilitare l’accesso alle notifiche.** Apri le informazioni di Stealth Link nelle impostazioni Android e cerca **Consenti impostazioni con restrizioni**. Il percorso dipende dalla versione e dal produttore del telefono. Controlla prima l’origine dell’APK. [Guida Android](https://support.google.com/android/answer/12623953)

**Invia prova funziona, ma un’app non appare o non inoltra.** Verifica l’accesso alle notifiche in Android, genera un avviso e apri le regole della sorgente nella scheda **Notifiche**. Controlla che l’inoltro per quella sorgente sia attivo, che l’app abbia il permesso di mostrare le notifiche e che un eventuale filtro non escluda l’avviso. Se il Laboratorio ha le prove del protocollo abilitate, disattivale per riprendere l’inoltro reale. Android può omettere il testo per notifiche sensibili, profili di lavoro e alcune app. [Prove con notifiche Android](prove-telefono.md#3-verifica-le-notifiche-android)

**Il collegamento si interrompe al risveglio o a schermo bloccato.** Riattiva il controller, controlla Bluetooth e usa **Ripristina collegamento** con l’associazione esistente. Confronta la modalità normale e **Connessione solo notifiche** separatamente. Annota se Android ha attivato il risparmio energetico, se il telefono era bloccato e se il controller era collegato a un PC. [Prove di connessione](prove-telefono.md#separa-social-dalle-disconnessioni)

**Perché il testo visibile è più corto del messaggio inviato?** La diagnostica conta ciò che passa via GATT. Il firmware decide quanto mostrare nel feed e nel dettaglio. Prova il campione sintetico, apri il dettaglio e confronta i caratteri visibili. Una soglia osservata su un controller può cambiare con firmware, glifi e impaginazione. [Prove di lunghezza](prove-telefono.md#confronto-ab-a-mtu-23)

**Posso usare tutte le impostazioni di Control Center 2?** La matrice distingue i campi leggibili, i profili locali e le scritture sperimentali. Gli esperimenti del Laboratorio servono a verificare funzioni del display come risveglio, icone e apertura automatica. [Matrice Control Center 2](matrice-control-center-2.md)

**Perché la batteria o lo slot attivo non compaiono?** La Home mostra questi valori dopo una lettura riuscita. Disattiva **Connessione solo notifiche**, apri **Altro → Configurazione** e rileggi. Alcuni firmware non espongono la caratteristica standard per la batteria, quindi può restare indisponibile. [Prove di configurazione](prove-telefono.md#5-configurazione-e-profili)

**Come invio un riscontro utile?** Indica versione della beta, Android, modello del telefono, firmware noto, passi ripetibili ed esito. Per un problema sul display, separa esito GATT, feed e dettaglio. Usa notifiche sintetiche ed esporta da **Altro → Diagnostica**. Controlla che l’estratto o la foto non contenga nomi, contenuti personali o indirizzi Bluetooth. [Moduli per le segnalazioni](https://github.com/petto10/stealth-link/issues/new/choose) · [Riservatezza](privacy.md)

## English

**Where is the APK, and how do I upgrade?** Download the signed APK and `SHA256SUMS.txt` from the prerelease Assets. Verify the download. Android can update an earlier version signed by the same certificate. If you have a debug build, export local profiles before uninstalling it, then install the beta and import them. [GitHub Releases](https://github.com/petto10/stealth-link/releases)

**The controller is paired for gaming, but Social is waiting.** Open **App Link** on the controller and check the bonded Social device. Some units show `STEALTH ANCS` and a separate settings device. Refresh the list in Stealth Link, select the appropriate entry, and open the connection guide from Home. **Notifications-only connection** is useful for a first test. [Pairing guide in Italian](prove-telefono.md#2-associa-lo-stealth-ultra)

**Android is blocking notification access.** Open Stealth Link's app information in Android Settings and look for **Allow restricted settings**. Availability varies with Android and the phone manufacturer. Verify the APK source first. [Android restricted settings help](https://support.google.com/android/answer/12623953)

**Send test works, but another app is missing or its alerts aren’t forwarded.** Check notification access in Android, have the source app post an alert, then open its rules under **Notifications**. Check that forwarding is enabled, that the source app can post notifications, and that your filters allow the event. Turn off experimental protocol tests in the Lab to resume real notification forwarding. Android can withhold content from sensitive notifications, work profiles, and some apps. [Android notification tests in Italian](prove-telefono.md#3-verifica-le-notifiche-android)

**The link drops after sleep or with the screen locked.** Wake the controller, check Bluetooth and use **Recover connection** with the existing pairing. Compare normal and Notifications-only modes in separate runs. Record whether the phone was locked, battery saver was active or the controller was connected to a PC.

**Why is the visible text shorter than the sent text?** Diagnostics show what was sent through GATT. The firmware controls the feed and detail view. Use a synthetic sample and compare both views. The visible limit can vary with handset, controller firmware, characters and layout. [Length tests](prove-telefono.md#confronto-ab-a-mtu-23)

**Does it replace every Control Center 2 feature?** The comparison lists readable values, local profile controls and experimental writes separately. The Lab is for testing display features such as wake, icons and auto-opening. [Comparison in Italian](matrice-control-center-2.md)

**Why is the battery or active slot missing?** Home shows these values after a successful read. Turn off **Notifications-only connection**, open **More → Configuration**, and read the settings again. Battery level can stay unavailable if the controller does not expose the standard readout. [Configuration tests in Italian](prove-telefono.md#5-configurazione-e-profili)

**What should a useful report include?** Include the beta version, Android version, phone model, controller firmware if known, and repeatable steps. For a display issue, describe the GATT result, the feed and detail view separately. Use synthetic text and export from **More → Diagnostics**. Review any excerpt or screenshot for names, personal content and Bluetooth addresses before posting. [Issue forms](https://github.com/petto10/stealth-link/issues/new/choose) · [Privacy](privacy.md)
