# NXY CLIENT (Fabric, Minecraft Java 1.21.11)

Premium-Client fuer die **eigene private Testumgebung**: ClickGUI, 29 Module, Keybinds, Config-Profile, HUD-Editor.

## Bauen (ohne lokale Installation: GitHub Actions)
1. Neues GitHub-Repo anlegen, den **Inhalt** dieses Ordners hochladen (inkl. `.github`).
2. Tab **Actions** -> Workflow `build` laeuft automatisch (oder "Run workflow").
3. Fertig: Artifact **nxy-client-jar** herunterladen, entpacken.
   Nimm die Datei `nxy-client-1.0.0.jar` (NICHT `-sources`).

## Bauen lokal
- JDK 21 + Gradle 9.2+ installieren, im Projektordner: `gradle build`
- Jar liegt in `build/libs/nxy-client-1.0.0.jar`

## Installieren
1. Fabric Loader fuer 1.21.11 installieren (fabricmc.net/use).
2. **Fabric API** passend zu 1.21.11 in `.minecraft/mods`.
3. `nxy-client-1.0.0.jar` ebenfalls in `.minecraft/mods`.

## Bedienung
- **Rechte Shift**: ClickGUI auf/zu (frei einstellbar unter *Einstellungen*).
- Schalter links in der Modulzeile = an/aus, `*` = Favorit, Klick auf die Zeile = Einstellungen rechts.
- Pro Modul: Keybind-Button (Taste druecken, ENTF/Backspace = loeschen, ESC = abbrechen), Reset, eigene Kategorie.
- Doppelte Keybinds werden abgelehnt (Hinweis als Benachrichtigung).
- **CHEATS WEG**: roter Button oben in der GUI (nur sichtbar solange ein Modul aktiv ist) oder Hotkey **Ende**. Alle Module gehen aus, Werte werden zurueckgesetzt und alle Cheat-Module (Movement, ESP, Tracers, Fullbright) sind danach im Menue komplett verschwunden und ihre Tasten tot (Ghost-Modus, bleibt nach Neustart). Zurueck: Hotkey nochmal druecken oder Einstellungen -> "Ghost-Modus beenden". Configs bleiben erhalten.
- **Configs**: Profile laden/speichern/neu/umbenennen/loeschen, Import aus Zwischenablage, Export (Zwischenablage + `config/nxy-client/export`).
- **Einstellungen**: Transparenz, GUI-Groesse, Animationen, Akzentfarben, Tasten, HUD-Editor, eigene Kategorien.
- Alles wird automatisch gespeichert: `.minecraft/config/nxy-client/profiles/<name>.json`.

## Hinweise
- ESP, Tracers, Nametags und Chest ESP zeichnen 2D-Overlays per eigener Projektion (kein Eingriff in die Render-Pipeline). Bei starken FOV-Effekten (Sprinten/Speed-Trank) kann die Position leicht abweichen.
- Der Client ist fuer private Welten/eigene Server gedacht. Fly, Speed, NoClip usw. fuehren auf fremden Servern zu Kicks/Bans.
- Falls der Build wegen Versionsnummern scheitert: aktuelle Werte (Loader, Loom, Fabric API) auf https://fabricmc.net/develop eintragen -> `gradle.properties`.
- Falls Compile-Fehler an Minecraft-Klassen auftreten (Mojang-Mappings 1.21.11), liegen die Stellen meist in `util/Input.java` (`window.handle()`), `NxyClient.java` (HudRenderCallback) und `FovUtil`/`Fullbright` (Options). Fehlermeldung an Claude schicken.


## AutoFarm Bot (Singleplayer-Testwelten)

Die World-Kategorie enthält nun das Modul `AutoFarm Bot`. Über `BLOCK SELECTOR`
können registrierte Minecraft-Blöcke gesucht und mehrfach ausgewählt werden.
Die Auswahl wird in der Modul-Config gespeichert. AutoTool wählt ein Werkzeug
aus dem Hotbar-Inventar; Auto Walk und Auto Mine lassen sich separat konfigurieren.

**Sicherheitsgrenze:** Der Bot schaltet sich außerhalb einer eigenen
Einzelspielerwelt automatisch ab. Die Bewegung nutzt einfache direkte Steuerung
und ist kein vollständiger Hindernis-/Pathfinding-Algorithmus.

## Build-Fehlerkorrektur für Minecraft 1.21.11

Die Kompatibilitätsfehler aus dem GitHub-Actions-Log wurden im Quellcode angepasst:
- `ResourceLocation` wurde durch `Identifier` ersetzt (Minecraft 1.21.11).
- GUI-Eingaben verwenden `MouseButtonEvent`, `CharacterEvent` und `KeyEvent`.
- `Direction.getNearest` wird mit den in 1.21.11 erwarteten Integer-Richtungswerten und Fallback aufgerufen.

Build lokal oder in GitHub Actions mit `./gradlew build` (bzw. `gradle build`) ausführen.
