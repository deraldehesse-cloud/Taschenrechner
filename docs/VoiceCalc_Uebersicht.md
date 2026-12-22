# **Übersicht: Taschenrechner / VoiceCalc (v1.3.1)**

**Taschenrechner (VoiceCalc v1.3.1, Build 10)** ist eine zweisprachige (**Deutsch & Englisch**), native Android-App im funktionalen Retro-Hardware-Look mit **Voice-First-Bedienung**. Sie läuft ab Android 8.0 (minSdk = 26, inklusive Android 12 und neueren Versionen), speichert deinen Rechenverlauf, eigene Variablen sowie deine gewählte Sprache dauerhaft auf dem Gerät und lässt sich wahlweise vollständig über das Tastenfeld oder per Spracheingabe steuern.

Die Oberfläche dreht das klassische Taschenrechner-Verhältnis bewusst um: Rund **45 % des Bildschirms** gehören dem großen olivgrünen LCD-Display mit scrollbarem Verlauf, während die wichtigsten Sprach- und Schnellfunktionen direkt im Daumenbereich in der Mitte liegen. Alle **6 Rechenmodule** (Wissenschaftlich, Prozent/MwSt, Einheiten-Umrechner, Programmierer, Variablen & Speicher, Bruchrechnung) sowie die **Quersumme** und die **Verlaufssumme** funktionieren per Sprache jederzeit und unabhängig vom gerade gewählten Tab – die **5 Modus-Tasten** am oberen Rand passen vor allem die dynamische Funktionsreihe und Spezialanzeigen wie HEX/BIN an.

## **1. Aufbau der Oberfläche (Retro-Hardware-Look, Splash-Screen & Voice-First-Layout)**

Beim echten **Kaltstart** der App erscheint für rund **1,1 Sekunden** das dunkle **Attic Guy Production**-Logo (mit Frankfurter Nacht-Skyline auf rein schwarzem Hintergrund und 10 % Seitenabstand je Seite) als nahtloser Splash-Screen. Beim Drehen des Geräts oder beim Zurückwechseln aus dem Hintergrund poppt der Startbildschirm nicht erneut auf.

Die Gestaltung orientiert sich an klassischem deutschem Industriedesign, bei dem jede Funktionsgruppe über Form, Platzierung und eine klare, zurückhaltende Farbcodierung sofort erkennbar ist. Alle Tasten geben beim Antippen ein kurzes haptisches Feedback.

Die Farbcodierung der Tasten und Anzeigen folgt einer festen Logik, damit du zentrale Aktionen auch einhändig ohne Suchen triffst:

| Element / Zone | Farbe & Gestaltung | Bedeutung im Alltag |
| :---- | :---- | :---- |
| Modus-Tabs (STD–VAR) | Dunkelgrau; aktiver Tab Gelb | Zeigt den aktiven Bedienmodus und schaltet die Funktionsreihe um. |
| DE/EN-Umschalter | Kompakter Schalter oben neben FREE | Wechselt zwischen Deutsch und Englisch (UI-Texte, Fehlermeldungen, Dezimalzeichen und Spracherkennung) und speichert die Wahl dauerhaft. |
| FREE-Schalter & LED | Grau = aus, Grün = bereit, Rot = hört aktiv zu | Steuert den Hands-Free-Modus (Dauer-Zuhören) und zeigt den Mikrofonstatus. |
| Retro-LCD (oben/unten) | Olivgrün mit dunkler Monospace-Schrift | Oberhalb der Linie: scrollbarer Verlauf (bis zu 40 Einträge) + Lösch-Icon; unterhalb: Sprachtext (»), aktive Eingabe, großes Ergebnis und Nebenanzeige (HEX/BIN, BRUCH, Gehört: / Heard:). |
| SPRECHEN / SPEAK | Grün (bereit) / Orange-Rot (HÖRE ZU… / LISTENING…) | Kurz tippen für eine automatische Einzelaufnahme oder gedrückt halten (Push-to-Talk) für längere Ansagen. |
| AC (Alles löschen) | Signal-Rot | Kurz tippen löscht die Eingabe; Doppel-Tippen oder lang drücken löscht zusätzlich den Verlauf. |
| = (Ausrechnen) | Gelb mit dunkler Schrift | Wertet die aktuelle Eingabe aus und übernimmt sie in den Verlauf. |
| Ziffern & Operatoren | Ziffern dunkelgrau, Operatoren & Funktionen warmgrau | Klare optische Trennung zwischen Zahleneingabe und Rechenfunktionen. |

Seit Version v1.2.0 verzichtet das LCD im Ruhezustand bewusst auf doppelte Statuszeilen wie das frühere BEREIT (STD): Die Eingabezeile bleibt leer, bis du etwas eintippst, sprichst oder ein Hinweis erscheint.

Damit auch auf kompakten Displays oder Geräten mit stark vergrößerter Systemschrift (etwa bei Samsung-Smartphones mit 3-Tasten-Navigationsleiste oder Anzeigezoom) keine Tasten unten abgeschnitten werden, begrenzt VoiceCalc seit v1.3.1 die Systemschrift-Skalierung gezielt (Tasten bis maximal **110 %**, Display bis **130 %**), verkleinert zu lange Beschriftungen sowie das Ergebnis auf niedrigen Bildschirmen automatisch und hält den Abstand zu Navigationsleiste und Bildschirmtastatur frei.

## **2. Tasten- und Verlaufsbedienung**

Das Zusammenspiel aus Tastenfeld, ANS, Löschfunktionen und dem dauerhaften Rechenverlauf ist auf schnelles Weiterrechnen ausgelegt. Sowohl dein Verlauf (bis zu **40 Einträge**) als auch gespeicherte Variablen bleiben über Jetpack DataStore dauerhaft auf dem Gerät erhalten – auch wenn du die App schließt oder das Smartphone neu startest.

### **Alle Lösch- und Schnellfunktionen im Überblick**

| Taste / Element | Aktion | Wirkung |
| :---- | :---- | :---- |
| Rücklösch-Taste (⌫) | Kurz tippen | Löscht genau das letzte Zeichen der aktuellen Eingabe. |
| AC (einmal kurz) | 1× antippen | Leert die aktive Eingabe, das aktuelle Ergebnis (0), die Nebenanzeige und die Sprachzeile. Der Verlauf oberhalb der Linie bleibt erhalten. |
| AC (Doppel-Tipp) | 2× innerhalb von 1,5 Sekunden tippen | Leert die aktuelle Eingabe und den gesamten Rechenverlauf (inklusive dauerhaft gespeicherter Einträge). |
| AC (Long-Press) | Taste gedrückt halten | Gleiche Wirkung wie Doppel-AC: löscht Eingabe und kompletten gespeicherten Verlauf. |
| Lösch-Icon (Mülleimer) | Oben rechts im LCD antippen | Erscheint automatisch, sobald Verlauf vorhanden ist, und leert den gesamten Verlauf mit einem Tipp. |
| ANS | Kurz tippen | Fügt das letzte Rechenergebnis (ans) in die laufende Eingabe ein, um damit weiterzurechnen. |

### **Weiterrechnen, Verlauf summieren und Fehlermeldungen**

Nach einem Druck auf = passt sich das Verhalten direkt an deine nächste Eingabe an: Tippst du eine **neue Ziffer**, beginnt automatisch eine frische Rechnung; tippst du stattdessen direkt einen **Operator** (+, -, ×, ÷), setzt die App automatisch das letzte Ergebnis (ans) davor und rechnet nahtlos weiter. Genauso komfortabel funktioniert der scrollbare Verlauf oberhalb der Trennlinie: Ein Tipp auf einen früheren Eintrag übernimmt dessen Zahlenwert sofort in die aktive Eingabe. Bei Einheiten-Ergebnissen (z. B. 88,9 mm) entfernt die App das Einheitenkürzel dabei automatisch, damit du mit der Zahl direkt weiterrechnen kannst (+ 10 =).

Seit v1.3.1 kannst du alle bisherigen Ergebnisse im Verlauf auch direkt per Sprache aufaddieren (z. B. „Addiere alles zusammen“ oder „add everything together“). Die Gesamtsumme wird als neuer Eintrag im Verlauf abgelegt. **Wichtig:** Die Verlaufssumme zählt wirklich alle vorhandenen numerischen Einträge – einschließlich früherer Summen. Führst du den Befehl zweimal direkt hintereinander aus, verdoppelt sich der Wert; leere den Verlauf vorher, wenn du eine neue Summenliste beginnen möchtest. Bei leerem Verlauf meldet die App sauber „Verlauf ist leer“.

Auch bei Klammern und Eingabefehlern verhält sich die App alltagstauglich. Fehlt am Ende einer Formel eine schließende Klammer – etwa bei sin(30 gefolgt von = –, ergänzt VoiceCalc die Klammer automatisch und liefert sofort 0,5; erst überzählige schließende Klammern lösen eine Fehlermeldung aus. Bei fehlerhaften Eingaben erscheinen statt technischer Fehlermeldungen klare Hinweise in der gewählten Sprache (DE / EN) im LCD: Durch 0 nicht möglich (Cannot divide by 0), Klammer nicht geschlossen, Ungültige Eingabe (Invalid input, z. B. bei doppelten Operatoren, Eingaben über 300 Zeichen oder Verschachtelungen über 50 Klammerebenen), Unbekannte Variable (bei Tastatureingabe), Ergebnis zu groß (Result too large), Verlauf ist leer oder Nicht verstanden (Not understood). Der nächste Tastendruck setzt das Feld automatisch sauber zurück.

## **3. Die 5 Modi und 6 Rechenmodule (+ Quersumme & Verlaufssumme)**

Über die fünf Tabs am oberen Rand wechselst du zwischen **STD**, **SCI**, **PROG**, **UNIT** und **VAR**. Dadurch ändert sich die dynamische Funktionsreihe direkt über dem Ziffernblock sowie im PROG-Modus die parallele Zahlenbasis-Anzeige im LCD. Für die Praxis besonders hilfreich: **Per Sprachbefehl erkennt die zentrale Rechen-Engine alle 6 Module sowie Quersumme und Verlaufssumme jederzeit automatisch – du musst vor dem Sprechen nicht erst den Tab wechseln.**

| Rechenmodul | Zugehöriger Modus / Tasten | Funktionsumfang & Besonderheiten | Beispiel-Sprachbefehle |
| :---- | :---- | :---- | :---- |
| 1. Wissenschaftlich | SCI (sin(, cos(, tan(, √(, ^, log(, ln(, π) | Trigonometrie in Grad (sin(30) = 0,5), Quadratwurzel, rechtsassoziative Potenzen (2^3^2 = 512), Quadrat (^2) & Kubik (^3), Zehner- und natürlicher Logarithmus, π, e, Punkt-vor-Strich und Klammern. | „Wurzel aus 144 plus 2 hoch 8“ (268), „sieben Quadrat ist gleich“ (49), „5 zum Quadrat“ (25), „3 Kubik“ (27), „Sinus von 30 Grad“ (0,5) |
| 2. Prozent & MwSt | STD (%, +19%) | Smarte Rabatt- und Aufschlagslogik: 250 - 15% ergibt 212,5 (statt 249,85), 100 + 19% ergibt 119. Unterstützt auch „X % von Y“ sowie Währungsangaben (€, Euro). | „250 Euro minus 15 Prozent“, „120 plus 19 Prozent Mehrwertsteuer“, „10 Prozent von 200“, „19,99 Euro mal 2“ |
| 3. Einheiten-Umrechner | UNIT (mm→in, in→mm, °C→°F, kg→lb, UNIT) | Länge: mm, cm, m, km, in/Zoll, ft/Fuß · Temperatur: °C, °F, K · Gewicht: mg, g, kg/Kilo, lb/Pfund, oz/Unzen · Daten: B, KB, MB, GB (Faktor 1.024). | „3,5 Zoll in Millimeter“ (88,9 mm), „22 Grad Celsius in Fahrenheit“ (71,6 °F), „10 Fuß in Meter“, „2 Gigabyte in Megabyte“ (2048 mb) |
| 4. Programmierer | PROG (0x, 0b, AND/&, OR, xor, <<, >>, Hex-Ziffern) | Live-Anzeige in DEC, HEX und BIN im LCD. Unterstützt Hex- (0xFF, 0x1F) und Binärzahlen (0b1010) sowie Bit-Operationen. 0x1F bleibt vor der Mal-Regel für x geschützt. | „255 in Hex“ (0xFF, HEX: FF / BIN: 11111111), „12 bitweise und 7“ (4), „10 in Binär“ |
| 5. Variablen & Speicher | VAR (x, y, z, =, STO) | Eigene benannte Variablen definieren (x = 15, preis = 19,99), in beliebigen Formeln verwenden und dauerhaft über App-Neustarts hinweg speichern. STO sichert das aktuelle Ergebnis. | „Setze x gleich 15“, „Speichere preis gleich 19,99“, „x mal 4 plus 10“ (70) |
| 6. Bruchrechnung | STD (a/b) | Wandelt Dezimalzahlen automatisch in gekürzte Brüche um (BRUCH: 3/4); a/b schaltet Bruch ↔ Dezimal um. Unterstützt zusammengeschriebene & gebeugte Brüche (einhalb, anderthalb, zweieinhalb, dreiviertel, alle Nenner von halbe bis zehntel). Nach gesprochenem „geteilt durch“ wird ein kompaktes 3/5 automatisch als geklammerter Bruch (3/5) behandelt. | „drei halbe mal 5/6 x 9/8“, „einhalb geteilt durch 3/5 + 7/9 x 22“, „drei viertel von 8“ (6), „Drei Viertel plus ein Achtel als Bruch“ (7/8) |
| Zusatz: Quersumme & Verlaufssumme | Sprachbefehl / Funktion quersumme(x) | Quersumme: Summiert alle Ziffern (Vorzeichen/Komma ignoriert: 1462,5 → 18). Verlaufssumme: Addiert alle numerischen Ergebnisse des aktuellen Verlaufs. | „Quersumme von 1234“ (10), „die Quersumme daraus“, „Addiere alles zusammen“, „Gesamtsumme“ |

## **4. Sprachsteuerung (Tap-to-Speak, Push-to-Talk, Hands-Free & DE/EN)**

Die Sprachsteuerung nutzt Androids integrierten SpeechRecognizer wahlweise auf **Deutsch (de-DE)** oder **Englisch (en-US)** und fragt beim ersten Sprachstart einmalig die Mikrofon-Berechtigung (RECORD_AUDIO) ab. Lehnst du diese Berechtigung ab oder ist auf einem Gerät kein Sprachdienst eingerichtet, stürzt die App nicht ab – das komplette Tastenfeld bleibt uneingeschränkt bedienbar.

### **Drei Wege zum Sprechen: Tap-to-Speak, Push-to-Talk und Hands-Free**

1. **Tap-to-Speak (kurz tippen – neu ab v1.3.1):** Tippe einmal kurz auf den grünen Button **SPRECHEN / SPEAK**. Die App startet eine einzelne Sprachaufnahme, erkennt automatisch das Sprechende und rechnet sofort aus – ideal für kurze Rechnungen wie „1 + 1“, ohne den Knopf festhalten zu müssen. Ein zweiter Tipp während der Aufnahme bricht ab.
2. **Push-to-Talk (gedrückt halten):** Halte **SPRECHEN / SPEAK** für längere oder komplexe Ausdrücke gedrückt, bis der Button orange-rot aufleuchtet (HÖRE ZU… / LISTENING…) und die rote Status-LED angeht, sprich deine Aufgabe aus und lass los. Selbst wenn du versehentlich loslässt, bevor das Mikrofon vollständig bereit war, läuft die Aufnahme seit v1.3.1 sauber weiter, damit kein Anfang oder Ende mehr abgeschnitten wird.
3. **Hands-Free (FREE – Dauer-Zuhören):** Für freihändiges Arbeiten in Serie – etwa in der Werkstatt, beim Einkauf oder am Schreibtisch – schaltest du oben rechts **FREE** per kurzem Tipp ein. Die LED leuchtet grün im Bereitschaftszustand und rot, solange das Mikrofon aktiv zuhört. Nach jedem Ergebnis und auch nach kurzen Sprechpausen startet die Aufnahme automatisch neu. Wechselst du in eine andere App oder sperrst den Bildschirm, pausiert ein Lifecycle-Observer das Mikrofon sauber im Hintergrund; bei anhaltenden Netzwerk- oder Audiofehlern bremst ein Backoff-Schutz die Neustarts ab, statt den Akku zu belasten.

### **Weiterrechnen, Alltagssprache und Steuerbefehle**

Du musst nicht starr diktieren. Der deutsche Sprach-Normalizer blendet typische Füllwörter („was ist“, „wie viel ist“, „rechne“, „ähm“, „bitte“) sowie Währungszusätze („Euro“, €) aus, schneidet ein abschließendes =, „ist gleich“ oder „gleich“ am Satzende automatisch ab (z. B. „7 hoch 2 =“ → 49, ohne Zuweisungen wie „setze x gleich 5“ zu stören) und löst Zahlwörter, Potenzen („Quadrat“, „zum Quadrat“, „Kubik“), Brüche („einhalb“, „drei halbe“, „zweieinhalb“, „dreiviertel“) sowie typische Eigenheiten der Android-Spracherkennung (8 x 8, 8 : 2, –/−, Tausenderpunkte wie 1.000 + 500) zuverlässig auf. Tausenderpunkte gelten dabei nur für Spracheingaben – über das Tastenfeld bleibt 1.5 bzw. 1,5 stets eine Dezimalzahl.

Zum **Weiterrechnen mit dem letzten Ergebnis (ANS)** funktionieren drei natürliche Muster:

* **Direkt mit Operator beginnen:** „mal 3“, „plus 25“, „geteilt durch 2“ → die App setzt automatisch ans davor.
* **Bezugsphrasen nutzen:** „und das mal 3“, „das Ergebnis geteilt durch 2“, „davon 20 Prozent“ (EN: „of that“, „from that“).
* **Funktionen auf ans anwenden:** „die Quersumme daraus“, „Quersumme davon“, „die Wurzel daraus“, „Wurzel davon“, „das Quadrat daraus“.

Feste **Sprach-Steuerbefehle** werden gezielt am ersten Erkennungsvorschlag geprüft, damit sie nicht versehentlich über einen Nebenvorschlag auslösen:

| Gesprochener Befehl (DE) | Gesprochener Befehl (EN) | Wirkung |
| :---- | :---- | :---- |
| „Stopp“, „Stop“, „Pause“, „Aufhören“ | „stop“ | Schaltet den Hands-Free-Modus (FREE) wieder aus. |
| „Löschen“, „Alles löschen“, „Reset“, „AC“ | „clear“ | Leert die aktuelle Eingabe und setzt das Ergebnis auf 0. |
| „Verlauf löschen“ | „clear history“ | Löscht den gesamten Rechenverlauf (inklusive gespeichertem Verlauf). |
| „Addiere alles zusammen“, „Alles zusammenrechnen“, „Alles addieren“, „Summe aller Ergebnisse“, „Gesamtsumme“ | „add everything together“, „add all together“, „sum all results“, „total of all“ | Summiert alle numerischen Ergebnisse im aktuellen Rechenverlauf. |

### **Englische Spracheingabe & Sprachwechsel (DE / EN)**

Über den kompakten **DE/EN**-Schalter oben neben FREE stellst du die App jederzeit auf Englisch um (dauerhaft im DataStore gespeichert). Dabei wechseln alle Beschriftungen und Fehlermeldungen auf Englisch, das Dezimalzeichen schaltet auf **Punkt** (. statt ,), und der SpeechRecognizer hört auf **en-US**.

Der englische Sprach-Parser deckt neben Grundrechenarten („plus“, „minus“, „times“, „multiplied by“, „divided by“, „over“), Prozent („percent“, „percent of“), Wurzeln („square root of“) und „digit sum“ (Quersumme) auch typische englische Spracherkennungs-Sonderfälle ab:

* **Abschließendes equals / is / =:** „7 squared equals“ → 49.
* **Dezimalpunkt, oh & Tausender-Komma:** 1,000 als 1000, „point five“ → 0.5, „three point oh five“ → 3.05.
* **Brüche & over:** „a half“, „three halves“ (3/2), „three quarters“, „three over four“ (3/4).
* **Potenzen mit Ordinalzahlen:** „2 to the 8th“ (2^8), „2 to the 3rd“ (2^3), „5 to the 2nd“ (5^2).
* **Umgangssprache & Homophone:** „10 take away 3“ (10 - 3), „subtract 3 from 10“ (10 - 3), „a hundred“, „a thousand“, „half of 50“, „double 25“ / „twice 25“, „pie“ → pi.

### **Multi-Kandidaten-Erkennung und die Gehört:-Zeile**

Da Androids Spracherkennung beim schnellen Sprechen gelegentlich Operatoren verschluckt (etwa „8 2“ statt „8 / 2“), holt VoiceCalc bis zu **5 alternative Erkennungsvorschläge** gleichzeitig ab (EXTRA_MAX_RESULTS = 5). Die App testet jeden Kandidaten der Reihe nach zur Probe – verworfene Vorschläge (wie ein fehlverstandenes „setze x gleich …“) verändern dabei keine gespeicherten Variablen – und übernimmt automatisch den **ersten mathematisch auswertbaren Vorschlag**.

Schlagen alle Vorschläge fehl, erscheint im LCD **Nicht verstanden** (bzw. Not understood) und direkt darunter die kleine, markier- und kopierbare Zeile **Gehört: "Kandidat 1" / "Kandidat 2" / ...** (bzw. Heard:). Damit erkennst du sofort, ob Android deine Stimme akustisch falsch verstanden hat oder ob dem Parser noch ein bestimmter Ausdruck fehlt.

### **Offline-Spracherkennung auf Deutsch (und Englisch) einrichten**

Androids Standard-SpeechRecognizer streamt Sprache je nach Gerätekonfiguration oft an Google-Server, funktioniert aber auch offline, sobald das jeweilige Sprachpaket heruntergeladen wurde:

1. **Android 13 und neuer:** Öffne die Android-Einstellungen → System → Sprache & Region → Sprache → On-Device-Erkennung → Sprache hinzufügen und lade **Deutsch** (und bei Bedarf **Englisch (US)**) im WLAN herunter.
2. **Ältere Android-Versionen (z. B. Android 12):** Öffne die **Google App** → Profilbild oben rechts → Einstellungen → Sprache → Offline-Spracherkennung und lade dort **Deutsch** herunter.

## **5. Automatische In-App-Updates**

VoiceCalc bringt ab Version v1.1.0 (aktuell v1.3.1) einen eingebauten **In-App-Updater** mit, damit neue Versionen direkt aus der App heraus installiert werden können.

1. **Hintergrund-Prüfung beim Start:** Einmal pro App-Start prüft VoiceCalc still per HTTPS, ob ein neueres Release vorliegt. Ist das Gerät offline, bricht der Check geräuschlos ohne Fehlermeldung ab.
2. **Update-Hinweis:** Bei neuerer Version erscheint ein dezenter Hinweis (UPD bzw. der Dialog „Update verfügbar“).
3. **Download & Installation:** Nach Bestätigung lädt die App die signierte .apk herunter und startet den Android-Paketinstaller.

**Statushinweis zum Update-Kanal:** Der Updater fragt anonym die öffentliche GitHub-Releases-API (deraldehesse-cloud/Taschenrechner) ab. Da das Repository öffentlich geschaltet ist, greifen Updates automatisch beim App-Start.

**Einmalige Freigabe für APK-Updates:** Für In-App-Updates muss die Android-Berechtigung „Unbekannte Apps installieren“ einmalig der Taschenrechner-App gewährt werden (Einstellungen → Apps → Spezieller App-Zugriff → Unbekannte Apps installieren; bei Samsung ggf. „Automatische Sperre“ unter Sicherheit und Datenschutz prüfen). Bei einem späteren Wechsel zwischen Sideload-APK und einer Google-Play-Store-Version ist wegen unterschiedlicher App-Signaturen eine einmalige Neuinstallation nötig.

## **6. Kompakte Tipps & Fehlerbehebung für den Alltag**

| Problem / Frage | Ursache | Schnelle Lösung |
| :---- | :---- | :---- |
| Alter Verlauf oberhalb der Linie geht nicht weg | Einfaches Tippen auf AC leert absichtlich nur die aktive Eingabe. | AC zweimal schnell tippen (innerhalb von 1,5 s), AC lang gedrückt halten, auf das Mülleimer-Icon oben rechts im LCD tippen oder „Verlauf löschen“ / „clear history“ sprechen. |
| Kurze Spracheingaben (z. B. „1 + 1“) wurden abgeschnitten | Zu frühes Loslassen beim reinen Push-to-Talk. | Einfach einmal kurz auf SPRECHEN / SPEAK tippen (Tap-to-Speak) – die Aufnahme beendet sich nach dem Sprechen automatisch. Auch frühes Loslassen beim Gedrückthalten läuft seit v1.3.1 sauber durch. |
| „Addiere alles zusammen“ verdoppelt das Ergebnis | Die Verlaufssumme zählt alle numerischen Einträge mit, auch frühere Summen. | Vor einer neuen Summen-Serie den Verlauf kurz leeren (Doppel-AC, Mülleimer-Icon oder „Verlauf löschen“). |
| LCD zeigt Nicht verstanden / Not understood | Keiner der bis zu 5 Android-Vorschläge war mathematisch auswertbar, oder falsche Sprache (DE/EN) ist aktiv. | Prüfe oben rechts den DE/EN-Schalter und lies die kleine Gehört:- / Heard:-Zeile direkt unter der Meldung. |
| Sprache reagiert ohne Internet nicht | Offline-Sprachpaket fehlt auf dem Gerät. | Deutsches (und ggf. englisches) On-Device-Sprachpaket in den Android- bzw. Google-Spracheinstellungen im WLAN nachladen. Das Tastenfeld rechnet immer vollständig offline. |
| Hands-Free hört ungewollt weiter zu | FREE-Modus ist noch aktiv (grüne/rote LED oben rechts). | Kurz auf FREE tippen oder einfach „Stopp“, „Pause“ bzw. „stop“ sagen. |
| Update lässt sich nicht installieren | Fehlende App-Freigabe, Samsung Automatische Sperre oder Signaturwechsel. | Unbekannte Apps installieren für Taschenrechner erlauben (bei Samsung ggf. Automatische Sperre prüfen). Bei Wechsel zwischen Sideload und Play Store alte App einmalig deinstallieren und neu installieren. |
| Kein Update-Hinweis trotz neuer Version | Gerät ist offline oder das GitHub-Repository steht vorübergehend auf privat. | Internetverbindung prüfen; bei öffentlichem Repo erscheint der Hinweis automatisch beim nächsten App-Start. |
