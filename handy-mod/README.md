# Handy Mod (Fabric, Minecraft 26.3)

Ein Handy-Menü, das du wie das Inventar per Tastendruck öffnest. Es gibt kein Item und kein Rezept.

**Taste: `P`** (in den Steuerungs-Einstellungen unter „Handy Mod“ änderbar). Geschlossen wird mit `Esc` oder dem Knopf „Schließen“.

Das Menü kann:

- Uhrzeit (echte Uhrzeit deines Computers) und deine Koordinaten anzeigen
- **Nachrichten** senden: Spielername und Text eingeben, das Handy schickt sie per `/msg`
- **Kamera**: schließt das Menü und speichert ein Foto im Ordner `screenshots`
  (Dateiname `handy_<Datum>_<Uhrzeit>.png`)

Die Mod läuft nur auf dem Client. Du musst sie also nicht auf dem Server installieren,
und sie funktioniert auch auf fremden Servern.

## Voraussetzungen

- Java 25 (JDK)
- Zum Spielen: Minecraft 26.3, Fabric Loader 0.19.5 oder neuer, Fabric API für 26.3

## Lunar Client und NoRisk Client

Die Mod ist reine Client-Fabric-Mod: keine Mixins, keine Zugriffe auf Launcher-Interna, nur
Fabric API und Minecraft-Klassen. Dadurch kollidiert sie nicht mit den eigenen Patches der Clients.

**Lunar Client** (Fabric-Mods ab 1.16.5)
1. Lunar Client starten, links die Version **26.3** waehlen.
2. Unten rechts auf das Zahnrad/Profil, oben **Mods** waehlen.
3. `handymod-1.0.1.jar` per Drag and Drop in das Fenster ziehen (oder ueber das Ordner-Symbol in den Mods-Ordner kopieren).
4. Die Fabric API bringt das Fabric-Add-on von Lunar selbst mit, du musst sie nicht extra hinzufuegen.
   Falls Lunar trotzdem "fabric-api fehlt" meldet, die Fabric API fuer 26.3 zusaetzlich in denselben Ordner legen.

**NoRisk Client** (Profil "NRC 26.3", Fabric)
1. Im Launcher das Fabric-Profil fuer 26.3 oeffnen.
2. Bei den Mods des Profils "Eigene Mods hinzufuegen" waehlen (oder die JAR in den `mods`-Ordner des Profils legen).
3. Falls die Fabric API im Profil noch nicht installiert ist, sie ueber die Mod-Suche (Modrinth) hinzufuegen.

Aenderungen gegenueber 1.0.0: Abhaengigkeiten in `fabric.mod.json` gelockert (Loader ab 0.17.0, Minecraft ab 26.3
statt nur `~26.3`), damit die Versionspruefung nicht an den eigenen Loader-Staenden der Clients scheitert.
Der Mod-Menu-Eintrag wird als Client-Mod markiert.

## Wichtig: Zip ist keine Mod

Diese Zip ist nur der Quellcode. In Lunar/NoRisk (und Minecraft) darf nur die gebaute `.jar` hinein,
sonst kommt z.B. "manifest.json fehlt" (der Client haelt die Zip dann fuer ein Modpack).
Ohne lokale Installation: Projekt auf GitHub hochladen, unter "Actions" den Build `build` laufen lassen
und die Datei `handymod-jar` herunterladen (darin liegt die JAR).

## Bauen

```
./gradlew build        # Windows: gradlew.bat build
```

Die fertige Mod liegt danach unter `build/libs/handymod-1.0.1.jar`
(die Datei mit `-sources` im Namen wird nicht gebraucht).
Diese JAR zusammen mit der Fabric API in den `mods`-Ordner von Minecraft legen.

Zum Ausprobieren in der Entwicklungsumgebung: `./gradlew runClient`.

## Versionen anpassen

Alle Versionen stehen in `gradle.properties`. Aktuelle Werte findest du auf
https://fabricmc.net/develop/ . Für eine andere Minecraft-Version `minecraft_version`,
`loader_version`, `loom_version` und `fabric_api_version` ändern.

## Hinweise

- Dieses Projekt wurde ohne Internetzugang erstellt und deshalb **nicht kompiliert oder im Spiel getestet**.
  Minecraft 26.x ändert die interne API oft. Falls der Build bei einem Import oder Methodennamen
  fehlschlägt, ist das meist eine kleine Anpassung (zum Beispiel der Import von `KeyMappingHelper`
  in `HandyModClient.java` oder `GuiGraphicsExtractor` in `PhoneScreen.java`).
- Die Kamera sucht die Screenshot-Funktion von Minecraft per Reflection, weil sie sich zwischen
  26.1, 26.2 und 26.3 verschoben hat. Wird sie nicht gefunden, erscheint eine Chat-Meldung
  statt eines Absturzes.

## Struktur

```
src/main/java/de/handymod/client/
  HandyModClient.java   Start, Tastenbelegung
  PhoneScreen.java      Handy-Menü
  PhoneCamera.java      Kamera
src/main/resources/
  fabric.mod.json
  assets/handymod/lang/ Sprachen (de, en)
```
