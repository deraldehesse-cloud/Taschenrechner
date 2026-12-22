# Taschenrechner (VoiceCalc)

## Dokumentation & Google-Drive-Sync

- **Master-Quelle:** Die aktuellen Stände von `VoiceCalc_Übersicht` und `VoiceCalcV2_Bedienungsanleitung` liegen im Google-Drive-Ordner `projekt-taschenrechner/Voice_Cal.`. In Drive nur lesen, nichts umsortieren oder ändern.
- **Zuordnung:**
  - `VoiceCalc_Übersicht` → `docs/VoiceCalc_Uebersicht.md`
  - `VoiceCalcV2_Bedienungsanleitung` → `docs/VoiceCalcV2_Bedienungsanleitung.md`
- **Workflow bei Releases / Doku-Updates:**
  1. Neueste Stände beider Dateien direkt aus Google Drive lesen (Export als Markdown).
  2. Mit `docs/VoiceCalc_Uebersicht.md` und `docs/VoiceCalcV2_Bedienungsanleitung.md` abgleichen (Diff prüfen).
  3. Aktualisierte Markdown-Dateien committen und nach GitHub (`main`) pushen.
- **Beim Abgleich beachten:** Inhalt kommt immer aus Drive, im Repo wird nur die Formatierung korrigiert (Zeilenumbrüche, Tabellen, unnötige Backslashes). Fehler im Text in Drive beheben, nicht nur hier. Nennt die README einen Versionsstand der Doku, mitziehen.
- **Öffentliches Repo:** Vor dem Push prüfen, dass die Dokumente nichts Vertrauliches enthalten.
- **Logo:** `docs/assets/attic_guy_productions_dark.png` ist eine Kopie des Hauptlogos aus dem Cluster-Repo (`assets/branding/`).

## Arbeitsweise

- Bei größeren Aufgaben immer mindestens einen eigenen **Sonnet-Sub-Agenten** parallel einsetzen (z. B. Code-Review, Parser-Prüfung, Tests oder ein Teilbereich), statt alles allein an Antigravity abzugeben.
