# Bedienungsanleitung: Taschenrechner / VoiceCalc (v1.2.4)

**Taschenrechner (VoiceCalc v1.2.4, Build 7)** ist eine native Android-App im funktionalen Retro-Hardware-Look mit **Voice-First-Bedienung**. Sie läuft ab Android 8.0 (`minSdk = 26`, inklusive Android 12 und neueren Versionen), speichert deinen Rechenverlauf sowie eigene Variablen dauerhaft auf dem Gerät und lässt sich wahlweise vollständig über das Tastenfeld oder per deutscher Spracheingabe steuern.

Die Oberfläche dreht das klassische Taschenrechner-Verhältnis bewusst um: Rund **45 % des Bildschirms** gehören dem großen olivgrünen LCD-Display mit scrollbarem Verlauf, während die wichtigsten Sprach- und Schnellfunktionen direkt im Daumenbereich in der Mitte liegen.

Alle **6 Rechenmodule** (Wissenschaftlich, Prozent/MwSt, Einheiten-Umrechner, Programmierer, Variablen & Speicher, Bruchrechnung) sowie die **Quersumme** funktionieren per Sprache jederzeit und unabhängig vom gerade gewählten Tab – die **5 Modus-Tasten** am oberen Rand passen vor allem die dynamische Funktionsreihe und Spezialanzeigen wie `HEX`/`BIN` an.

---

## 1. Aufbau der Oberfläche (Retro-Hardware-Look & Voice-First-Layout)

Die Gestaltung orientiert sich an klassischem deutschem Industriedesign, bei dem jede Funktionsgruppe über Form, Platzierung und eine klare, zurückhaltende Farbcodierung sofort erkennbar ist. Alle Tasten geben beim Antippen ein kurzes haptisches Feedback. Die Farbcodierung der Tasten und Anzeigen folgt einer festen Logik, damit du zentrale Aktionen auch einhändig ohne Suchen triffst:

| Element / Zone | Farbe & Gestaltung | Bedeutung im Alltag |
| :--- | :--- | :--- |
| **Modus-Tabs (`STD`–`VAR`)** | Dunkelgrau; aktiver Tab **Gelb** | Zeigt den aktiven Bedienmodus und schaltet die Funktionsreihe um. |
| **`FREE`-Schalter & LED** | **Grau** = aus, **Grün** = bereit, **Rot** = hört aktiv zu | Steuert den Hands-Free-Modus (Dauer-Zuhören) und zeigt den Mikrofonstatus. |
| **Retro-LCD (oben/unten)** | Olivgrün mit dunkler Monospace-Schrift | Oberhalb der Linie: scrollbarer Verlauf (bis zu 40 Einträge) + Lösch-Icon; unterhalb: Sprachtext (`»`), aktive Eingabe, großes Ergebnis und Nebenanzeige (`HEX/BIN`, `BRUCH`, `Gehört:`). |
| **`SPRECHEN` (Push-to-Talk)** | **Grün** (bereit) / **Orange-Rot** (`HÖRE ZU…`) | Gedrückt halten zum Sprechen, loslassen zum sofortigen Ausrechnen. |
| **`AC` (Alles löschen)** | **Signal-Rot** | Kurz tippen löscht die Eingabe; Doppel-Tippen oder lang drücken löscht zusätzlich den Verlauf. |
| **`=` (Ausrechnen)** | **Gelb** mit dunkler Schrift | Wertet die aktuelle Eingabe aus und übernimmt sie in den Verlauf. |
| **Ziffern & Operatoren** | Ziffern dunkelgrau, Operatoren & Funktionen warmgrau | Klare optische Trennung zwischen Zahleneingabe und Rechenfunktionen. |

Seit Version `v1.2.0` verzichtet das LCD im Ruhezustand bewusst auf doppelte Statuszeilen wie das frühere `BEREIT (STD)`: Die Eingabezeile bleibt leer, bis du etwas eintippst, sprichst oder ein Hinweis erscheint.

---

## 2. Tasten- und Verlaufsbedienung

Das Zusammenspiel aus Tastenfeld, `ANS`, Löschfunktionen und dem dauerhaften Rechenverlauf ist auf schnelles Weiterrechnen ausgelegt. Sowohl dein Verlauf (bis zu **40 Einträge**) als auch gespeicherte Variablen bleiben über Jetpack DataStore dauerhaft auf dem Gerät erhalten – auch wenn du die App schließt oder das Smartphone neu startest.

### Alle Lösch- und Schnellfunktionen im Überblick

| Taste / Element | Aktion | Wirkung |
| :--- | :--- | :--- |
| **Rücklösch-Taste (`⌫`)** | Kurz tippen | Löscht genau das letzte Zeichen der aktuellen Eingabe. |
| **`AC` (einmal kurz)** | 1× antippen | Leert die aktive Eingabe, das aktuelle Ergebnis (`0`), die Nebenanzeige und die Sprachzeile. **Der Verlauf oberhalb der Linie bleibt erhalten.** |
| **`AC` (Doppel-Tipp)** | 2× innerhalb von **1,5 Sekunden** tippen | Leert die aktuelle Eingabe **und den gesamten Rechenverlauf** (inklusive dauerhaft gespeicherter Einträge). |
| **`AC` (Long-Press)** | Taste gedrückt halten | Gleiche Wirkung wie Doppel-`AC`: löscht Eingabe und kompletten gespeicherten Verlauf. |
| **Lösch-Icon (Mülleimer)** | Oben rechts im LCD antippen | Erscheint automatisch, sobald Verlauf vorhanden ist, und leert den gesamten Verlauf mit einem Tipp. |
| **`ANS`** | Kurz tippen | Fügt das letzte Rechenergebnis (`ans`) in die laufende Eingabe ein, um damit weiterzurechnen. |

### Weiterrechnen, Verlaufsübernahme und Fehlermeldungen

Nach einem Druck auf `=` passt sich das Verhalten direkt an deine nächste Eingabe an: Tippst du eine **neue Ziffer**, beginnt automatisch eine frische Rechnung; tippst du stattdessen direkt einen **Operator** (`+`, `-`, `×`, `÷`), setzt die App automatisch das letzte Ergebnis (`ans`) davor und rechnet nahtlos weiter. Genauso komfortabel funktioniert der scrollbare Verlauf oberhalb der Trennlinie: Ein Tipp auf einen früheren Eintrag übernimmt dessen Zahlenwert sofort in die aktive Eingabe. Bei Einheiten-Ergebnissen (z. B. `88,9 mm`) entfernt die App das Einheitenkürzel dabei automatisch, damit du mit der Zahl direkt weiterrechnen kannst (`+ 10 =`).

Auch bei Klammern und Eingabefehlern verhält sich die App alltagstauglich. Fehlt am Ende einer Formel eine schließende Klammer – etwa bei `sin(30` gefolgt von `=` –, ergänzt VoiceCalc die Klammer automatisch und liefert sofort `0,5`; erst überzählige schließende Klammern (`)`) lösen eine Fehlermeldung aus. Bei fehlerhaften Eingaben erscheinen statt technischer Fehlermeldungen klare deutsche Hinweise im LCD: `Durch 0 nicht möglich`, `Klammer nicht geschlossen`, `Ungültige Eingabe` (beispielsweise bei doppelten Operatoren wie `5 + * 3`, Eingaben über 300 Zeichen oder Verschachtelungen über 50 Klammerebenen), `Unbekannte Variable: ` (bei Tastatureingabe), `Ergebnis zu groß` (bei Zahlenüberlauf) oder `Nicht verstanden` (bei unauswertbarer Spracheingabe). Der nächste Tastendruck setzt das Feld automatisch sauber zurück.

---

## 3. Die 5 Modi und 6 Rechenmodule (+ Quersumme)

Über die fünf Tabs am oberen Rand wechselst du zwischen **`STD`**, **`SCI`**, **`PROG`**, **`UNIT`** und **`VAR`**. Dadurch ändert sich die dynamische Funktionsreihe direkt über dem Ziffernblock sowie im `PROG`-Modus die parallele Zahlenbasis-Anzeige im LCD. Für die Praxis besonders hilfreich: **Per Sprachbefehl erkennt die zentrale Rechen-Engine alle 6 Module und die Quersumme jederzeit automatisch – du musst vor dem Sprechen nicht erst den Tab wechseln.**

| Rechenmodul | Zugehöriger Modus / Tasten | Funktionsumfang & Besonderheiten | Beispiel-Sprachbefehle |
| :--- | :--- | :--- | :--- |
| **1. Wissenschaftlich** | **`SCI`** (`sin(`, `cos(`, `tan(`, `√(`, `^`, `log(`, `ln(`, `π`) | Trigonometrie in **Grad** (`sin(30) = 0,5`), Quadratwurzel, rechtsassoziative Potenzen (`2^3^2 = 512`), Zehner- und natürlicher Logarithmus, `π`, `e`, Punkt-vor-Strich und Klammern. | *„Wurzel aus 144 plus 2 hoch 8“* (`268`), *„Sinus von 30 Grad“* (`0,5`), *„die Wurzel daraus“* |
| **2. Prozent & MwSt** | **`STD`** (`%`, `+19%`) | Smarte Rabatt- und Aufschlagslogik: `250 - 15%` ergibt `212,5` (statt `249,85`), `100 + 19%` ergibt `119`. Unterstützt auch *„X % von Y“* sowie Währungsangaben (`€`, `Euro`). | *„250 Euro minus 15 Prozent“*, *„120 plus 19 Prozent Mehrwertsteuer“*, *„10 Prozent von 200“*, *„19,99 Euro mal 2“* |
| **3. Einheiten-Umrechner** | **`UNIT`** (`mm→in`, `in→mm`, `°C→°F`, `kg→lb`, `UNIT`) | **Länge:** `mm`, `cm`, `m`, `km`, `in`/`Zoll`, `ft`/`Fuß` · **Temperatur:** `°C`, `°F`, `K` · **Gewicht:** `mg`, `g`, `kg`/`Kilo`, `lb`/`Pfund`, `oz`/`Unzen` · **Daten:** `B`, `KB`, `MB`, `GB` (Faktor 1.024). | *„3,5 Zoll in Millimeter“* (`88,9 mm`), *„22 Grad Celsius in Fahrenheit“* (`71,6 °F`), *„10 Fuß in Meter“*, *„2 Gigabyte in Megabyte“* (`2048 mb`) |
| **4. Programmierer** | **`PROG`** (`0x`, `0b`, `AND`/`&`, `OR`/`\|`, `xor`, `<<`, `>>`, Hex-Ziffern) | Live-Anzeige in `DEC`, `HEX` und `BIN` im LCD. Unterstützt Hex- (`0xFF`, `0x1F`) und Binärzahlen (`0b1010`) sowie Bit-Operationen. `0x1F` bleibt vor der Mal-Regel für `x` geschützt. | *„255 in Hex“* (`0xFF` + `HEX: FF \| BIN: 11111111`), *„12 bitweise und 7“* (`4`), *„10 in Binär“* |
| **5. Variablen & Speicher** | **`VAR`** (`x`, `y`, `z`, `=`, `STO`) | Eigene benannte Variablen definieren (`x = 15`, `preis = 19,99`), in beliebigen Formeln verwenden und dauerhaft über App-Neustarts hinweg speichern. `STO` sichert das aktuelle Ergebnis. | *„Setze x gleich 15“*, *„Speichere preis gleich 19,99“*, *„x mal 4 plus 10“* (`70`) |
| **6. Bruchrechnung** | **`STD`** (`a/b`) | Wandelt Dezimalzahlen automatisch in gekürzte Brüche um (Nebenanzeige `BRUCH: 3/4`). Die **`a/b`**-Taste schaltet das Ergebnis direkt zwischen Bruch und Dezimalzahl um. | *„Drei Viertel plus ein Achtel als Bruch“* (`7/8`), *„0,75 als Bruch“* (`3/4`), *„ein halb plus 0,5“* (`1`) |
| **Zusatz: Quersumme** *(neu in v1.2.4)* | Sprachbefehl / Funktion `quersumme(x)` | Summiert alle Ziffern einer Zahl; Vorzeichen und Komma werden ignoriert (`1234 → 10`, `1462,5 → 18`, `-42 → 6`). | *„Quersumme von 1234“* (`10`), *„Quersumme aus 1462,5“* (`18`), *„die Quersumme daraus“* |

---

## 4. Sprachsteuerung (Push-to-Talk, Hands-Free & Fehlerdiagnose)

Die Sprachsteuerung nutzt Androids integrierten `SpeechRecognizer` auf Deutsch (`de-DE`) und fragt beim ersten Sprachstart einmalig die Mikrofon-Berechtigung (`RECORD_AUDIO`) ab. Lehnst du diese Berechtigung ab oder ist auf einem Gerät kein Sprachdienst eingerichtet, stürzt die App nicht ab – das komplette Tastenfeld bleibt uneingeschränkt bedienbar.

### Push-to-Talk und Hands-Free im Vergleich

Für Einzelrechnungen oder laute Umgebungen nutzt du **Push-to-Talk (`SPRECHEN`)**: Halte den grünen Button gedrückt, bis er orange-rot aufleuchtet (`HÖRE ZU…`) und die rote Status-LED angeht, sprich deine Aufgabe aus und lass los. Schon während des Sprechens erscheint das Live-Transkript (`» ...`) im LCD, beim Loslassen rechnet die App sofort aus.

Für freihändiges Arbeiten in Serie – etwa in der Werkstatt, beim Einkauf oder am Schreibtisch – schaltest du oben rechts **`FREE` (Hands-Free)** per kurzem Tipp ein. Die LED leuchtet grün im Bereitschaftszustand und rot, solange das Mikrofon aktiv zuhört. Nach jedem Ergebnis und auch nach kurzen Sprechpausen startet die Aufnahme automatisch neu. Wechselst du in eine andere App oder sperrst den Bildschirm, pausiert ein Lifecycle-Observer das Mikrofon sauber im Hintergrund; bei anhaltenden Netzwerk- oder Audiofehlern bremst ein Backoff-Schutz die Neustarts ab, statt den Akku zu belasten.

### Weiterrechnen, Alltagssprache und Steuerbefehle

Du musst nicht starr diktieren. Der Sprach-Normalizer blendet typische Füllwörter (*„was ist“*, *„wie viel ist“*, *„rechne“*, *„ähm“*, *„bitte“*) sowie Währungszusätze (*„Euro“*, `€`) aus und löst sowohl Zahlwörter (*„acht mal acht“*, *„zwanzig“*, *„halb“*, *„viertel“*) als auch typische Eigenheiten der Android-Spracherkennung (wie `8 x 8` mit Buchstaben-`x`, `8 : 2`, Gedankenstriche `–`/`−` oder Tausenderpunkte wie `1.000 + 500`) zuverlässig auf. Tausenderpunkte gelten dabei nur für Spracheingaben – über das Tastenfeld bleibt `1.5` bzw. `1,5` stets eine Dezimalzahl.

Zum **Weiterrechnen mit dem letzten Ergebnis (`ANS`)** funktionieren drei natürliche Muster:

* **Direkt mit Operator beginnen:** *„mal 3“*, *„plus 25“*, *„geteilt durch 2“* → die App setzt automatisch `ans` davor.
* **Bezugsphrasen nutzen:** *„und das mal 3“*, *„das Ergebnis geteilt durch 2“*, *„davon 20 Prozent“*.
* **Funktionen auf `ans` anwenden (seit v1.2.4):** *„die Quersumme daraus“*, *„Quersumme davon“*, *„die Wurzel daraus“*, *„Wurzel davon“*.

Feste **Sprach-Steuerbefehle** werden gezielt am ersten Erkennungsvorschlag geprüft, damit sie nicht versehentlich über einen Nebenvorschlag auslösen:

| Gesprochener Befehl | Wirkung |
| :--- | :--- |
| *„Stopp“*, *„Stop“*, *„Pause“*, *„Aufhören“* | Schaltet den **Hands-Free-Modus (`FREE`)** wieder aus. |
| *„Löschen“*, *„Alles löschen“*, *„Reset“*, *„AC“* | Leert die aktuelle Eingabe und setzt das Ergebnis auf `0`. |
| *„Verlauf löschen“* | Löscht den gesamten Rechenverlauf (inklusive gespeichertem Verlauf). |

### Multi-Kandidaten-Erkennung und die `Gehört:`-Zeile

Da Androids Spracherkennung beim schnellen Sprechen gelegentlich Operatoren verschluckt (etwa `"8 2"` statt `"8 / 2"`), holt VoiceCalc seit `v1.2.2` bis zu **5 alternative Erkennungsvorschläge** gleichzeitig ab (`EXTRA_MAX_RESULTS = 5`). Die App testet jeden Kandidaten der Reihe nach *zur Probe* – verworfene Vorschläge (wie ein fehlverstandenes *„setze x gleich …“*) verändern dabei keine gespeicherten Variablen – und übernimmt automatisch den **ersten mathematisch auswertbaren Vorschlag**.

Schlagen alle Vorschläge fehl, erscheint im LCD **`Nicht verstanden`** und direkt darunter die kleine, markier- und kopierbare Zeile **`Gehört: "Kandidat 1" | "Kandidat 2" | ...`**. Damit erkennst du sofort, ob Android deine Stimme akustisch falsch verstanden hat oder ob dem Parser noch ein bestimmter deutscher Ausdruck fehlt.

### Offline-Spracherkennung auf Deutsch einrichten

Androids Standard-`SpeechRecognizer` streamt Sprache je nach Gerätekonfiguration oft an Google-Server, funktioniert aber auch offline, sobald das deutsche Sprachpaket heruntergeladen wurde. Die genauen Menübezeichnungen können je nach Smartphone-Hersteller leicht variieren:

1. **Android 13 und neuer:** Öffne die Android-*Einstellungen* → *System* → *Sprache & Region* → *Sprache* → *On-Device-Erkennung* → *Sprache hinzufügen* und lade **Deutsch** im WLAN herunter.
2. **Ältere Android-Versionen (z. B. Android 12):** Öffne laut Nutzer- und Google-Hinweisen die **Google App** → Profilbild oben rechts → *Einstellungen* → *Sprache* → *Offline-Spracherkennung* und lade dort **Deutsch** herunter.

---

## 5. Automatische In-App-Updates

VoiceCalc bringt ab Version `v1.1.0` (aktuell `v1.2.4`) einen eingebauten **In-App-Updater** mit, damit neue Versionen direkt aus der App heraus installiert werden können.

### Ablauf eines Updates in v1.2.4

1. **Hintergrund-Prüfung beim Start:** Einmal pro App-Start prüft VoiceCalc still per HTTPS, ob ein neueres Release vorliegt. Ist das Gerät offline, bricht der Check geräuschlos ohne Fehlermeldung ab.
2. **Update-Hinweis:** Bei neuerer Version erscheint ein dezenter Hinweis (`UPD` bzw. der Dialog *„Update verfügbar“*).
3. **Download & Installation:** Nach Bestätigung lädt die App die signierte `.apk` herunter und startet den Android-Paketinstaller.

**Aktueller Statushinweis für dein Setup:** In `v1.2.4` fragt der Updater anonym die öffentliche GitHub-Releases-API (`deraldehesse-cloud/Taschenrechner`) ab. Solange das Repository auf **privat** gestellt ist, liefert dieser anonyme Abruf kein Release zurück und die App überspringt den Check still im Hintergrund. Sobald das Repo wieder öffentlich ist, ein eigener Update-Endpunkt genutzt wird oder die Verteilung über den Google Play Store erfolgt, greifen Updates wieder automatisch.

### Berechtigungen, Play-Store-Unterschiede und Signaturkonflikte

**Einmalige Freigabe für APK-Updates:** Seit Android 8.0 wird die Erlaubnis *„Unbekannte Apps installieren“* (`REQUEST_INSTALL_PACKAGES`) nicht mehr pauschal fürs ganze System, sondern gezielt **pro App** erteilt. Während für die Erstinstallation der Browser oder Dateimanager diese Freigabe benötigt, muss sie für spätere **In-App-Updates** einmalig der **Taschenrechner-App selbst** gewährt werden. Android führt dich beim ersten Update meist direkt in die passende Ansicht; manuell findest du sie (je nach Hersteller leicht abweichend benannt) unter *Einstellungen → Apps → Spezieller App-Zugriff → Unbekannte Apps installieren* bzw. unter *Sicherheit*. Sind die Schalter auf einem Samsung-Gerät ausgegraut, verweisen Hinweise aus der Samsung-Community auf die Option *Automatische Sperre* unter *Sicherheit und Datenschutz*, die Installationen aus fremden Quellen blockieren kann.

**Stille Updates (Android 12+) vs. Google Play Store:** Technisch erlaubt Android ab Version 12 (API 31+) bei direkter APK-Verteilung über die `PackageInstaller`-API (`USER_ACTION_NOT_REQUIRED` + `UPDATE_PACKAGES_WITHOUT_USER_ACTION`) sogar automatische Selbst-Updates ohne Antippen, sofern *„Unbekannte Apps installieren“* erlaubt ist, ein aktuelles `targetSdk` genutzt wird und sich die App bereits einmal selbst aktualisiert hat (*Installer of Record*). Entscheidest du dich hingegen für eine Veröffentlichung im **Google Play Store**, muss der eingebaute APK-Updater samt `REQUEST_INSTALL_PACKAGES` aus dem Play-Build entfernt werden: Googles Richtlinien verbieten Apps im Play Store jede Selbstaktualisierung außerhalb des Play Stores und beschränken `REQUEST_INSTALL_PACKAGES` auf enge Kernfunktionen wie Browser oder Dateimanager. Im Play Store übernimmt Google Play die Updates stattdessen automatisch – optional ergänzt durch die offiziellen *Google Play In-App Updates* im flexiblen oder sofortigen Modus.

**Signaturkonflikt beim Kanalwechsel:** Android prüft bei jedem Update streng die *Same-Signer-Regel*: Eine neue Version darf eine installierte App nur überschreiben, wenn beide mit exakt demselben kryptografischen Zertifikat signiert sind. Wechselt man zwischen unterschiedlich signierten Paketen – etwa von einer lokal signierten Sideload-APK auf eine über *Google Play App Signing* ausgelieferte Store-Version –, bricht Android die Installation mit `INSTALL_FAILED_UPDATE_INCOMPATIBLE` ab. In diesem Fall reicht es, die alte Version einmal zu deinstallieren und neu zu installieren; beachte dabei, dass lokal gespeicherter Verlauf und Variablen durch die Deinstallation verloren gehen.

---

## 6. Kompakte Tipps & Fehlerbehebung für den Alltag

| Problem / Frage | Ursache | Schnelle Lösung |
| :--- | :--- | :--- |
| **Alter Verlauf oberhalb der Linie geht nicht weg** | Einfaches Tippen auf `AC` leert absichtlich nur die aktive Eingabe. | **`AC` zweimal schnell tippen** (innerhalb von 1,5 s), **`AC` lang gedrückt halten**, auf das **Mülleimer-Icon** oben rechts im LCD tippen oder *„Verlauf löschen“* sprechen. |
| **LCD zeigt `Nicht verstanden` bei Spracheingabe** | Keiner der bis zu 5 Android-Vorschläge war mathematisch auswertbar. | Prüfe die kleine **`Gehört:`-Zeile** direkt unter der Meldung: Steht dort falscher Text, deutlicher sprechen (`SPRECHEN` bis zum Wortende gedrückt halten); steht dort der richtige Text, fehlt die Formulierung noch im Parser und lässt sich per Screenshot/Kopie schnell nachrüsten. |
| **Sprache reagiert ohne Internet nicht** | Deutsches Offline-Sprachpaket fehlt auf dem Gerät. | Deutsches On-Device-Sprachpaket in den Android- bzw. Google-Spracheinstellungen im WLAN nachladen. Das Tastenfeld rechnet immer vollständig offline. |
| **Hands-Free hört ungewollt weiter zu** | `FREE`-Modus ist noch aktiv (grüne/rote LED oben rechts). | Kurz auf **`FREE`** tippen oder einfach *„Stopp“* bzw. *„Pause“* sagen. |
| **Update lässt sich nicht installieren (Schalter grau / Fehler)** | Fehlende App-Freigabe, Samsung *Automatische Sperre* oder Signaturwechsel. | *Unbekannte Apps installieren* für Taschenrechner erlauben (bei Samsung ggf. *Automatische Sperre* prüfen). Bei Wechsel zwischen Sideload und Play Store alte App einmalig deinstallieren und neu installieren. |
| **Kein Update-Hinweis trotz neuer Version** | Gerät ist offline oder das GitHub-Repository steht aktuell auf *privat*. | Internetverbindung prüfen; bei privatem Repo bleibt der anonyme GitHub-Update-Check stumm, bis wieder ein öffentlicher Release-Kanal oder der Play Store aktiv ist. |
