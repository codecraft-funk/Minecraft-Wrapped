# Minecraft Wrapped

Ein Fabric-Mod für **Minecraft Java 26.3**, der dir zeigt, was du in einer Welt oder auf einem Server alles gemacht hast. Als Folien zum Durchklicken, mit gepixelten Farbverläufen.

## So geht's

1. Welt oder Server betreten
2. **J** drücken (änderbar unter Optionen → Steuerung)
3. Klicken, Leertaste oder Pfeil rechts: weiter. Pfeil links: zurück. Esc: schließen

Die Werte ploppen nacheinander auf. Wer nicht warten will, klickt einmal, dann sind alle da.

## Was du siehst

Jedes Öffnen ist anders:

1. **6 zufällige Facts** aus Zeit, Strecke, Blöcke und Items, Kampf, Alltag, Erfolge und Fazit. Direkt hintereinander wiederholt sich möglichst nichts.
2. **Deine Abschlusskarte** für den Screenshot (F2)
3. **Ein geheimer Fact:** eine Aufgabe für etwas, das du in dieser Welt noch nie gemacht hast. Erledige sie und drück nochmal J, dann ist der Fact freigeschaltet.

Angezeigt wird nur, wozu es auch Daten gibt.

## Gut zu wissen

- Der Mod muss nur bei dir installiert sein, nicht auf dem Server.
- Gezeigt wird alles, was du dort jemals gemacht hast. Minecraft speichert kein Datum dazu, deshalb gibt es keine Zahlen für ein einzelnes Jahr.
- Jede Welt und jeder Server hat eigene Zahlen.
- Erde, Stein, Bruchstein, Tiefenschiefer, Bruchtiefenschiefer und Netherrack zählen nicht als Lieblingsblock. Es zählen nur ganze Blöcke. Die Liste steht in `Kapitel.java`.

## Nur ausprobieren

Du brauchst **Minecraft Java Edition** (nicht Bedrock).

1. Lad den [Fabric Installer](https://fabricmc.net/use/installer/) herunter, wähl **Client** und Minecraft **26.3** und klick auf **Installieren**.
2. Lad die [Fabric API](https://modrinth.com/mod/fabric-api) für 26.3 herunter.
3. Lad hier unter [**Releases**](../../releases/latest) die Datei `minecraft-wrapped-1.2.0.jar` herunter.
4. Leg beide Dateien in deinen `mods`-Ordner. Falls es ihn noch nicht gibt, leg ihn an:

   | System | So kommst du hin |
   |---|---|
   | **Windows** | `Windows-Taste + R` drücken und `%appdata%\.minecraft` eingeben |
   | **macOS** | Im Finder **Gehe zu → Gehe zum Ordner …** und `~/Library/Application Support/minecraft` eingeben |
   | **Linux** | `~/.minecraft` |

5. Starte im Launcher das Profil mit **fabric-loader** im Namen, geh in eine Welt und drück **J**.

## Selbst nachbauen

Du brauchst **Java 25 (JDK)** und [IntelliJ IDEA](https://www.jetbrains.com/idea/download/).

1. Klick oben auf dieser Seite auf **Code → Download ZIP** und entpack die Datei.
2. Öffne den entpackten Ordner in IntelliJ und warte, bis unten rechts nichts mehr lädt. Das dauert beim ersten Mal ein paar Minuten.
3. Öffne unten das **Terminal** und starte Minecraft mit dem Mod:

   ```bash
   ./gradlew runClient      # macOS und Linux
   .\gradlew.bat runClient  # Windows
   ```

4. Ändere etwas im Code, schließ Minecraft und starte es nochmal. Ein guter Anfang sind die Farben in `Kapitel.java`.
5. Wenn dir alles gefällt, baust du deine eigene Mod-Datei. Sie liegt danach in `build/libs/`:

   ```bash
   ./gradlew build          # macOS und Linux
   .\gradlew.bat build      # Windows
   ```

**Zum Verstehen** lies die Dateien am besten in dieser Reihenfolge: `WrappedMod.java` (Taste J), `Statistik.java` (Zahlen auslesen), `Verlauf.java` (Hintergrund), `Kapitel.java` (Facts und Zufall). Was die anderen machen, steht weiter unten bei „Der Code“.

## Bau deinen eigenen Hintergrund

![Sechs Beispiele: Ringe, Spirale, Strahlen, Karo, Lava und Herz](bilder/hintergruende.gif)

Jeder Hintergrund besteht nur aus **zwei Farben**. Jedes Pixel bekommt eine Zahl zwischen 0 und 1, und jedes Feld im Muster hat ein Level. Ist die Zahl höher als das Level, nimmt das Pixel die helle Farbe, sonst die dunkle. Wenn du die Rechnung für die Zahl änderst, bekommst du ein anderes Bild.

### Nur die Farben ändern

Die Farben stehen oben in `Kapitel.java`:

```java
static final Verlauf.Farben BLAU = new Verlauf.Farben(0xFF2350E8, 0xFFDE70F0, Verlauf.Form.WELLE);
```

Zuerst kommt die dunkle Farbe, dann die helle, dann die Form. Such dir eine Farbe mit einem Color Picker aus und schreib ihren Code hinter `0xFF`, aus `#2350E8` wird also `0xFF2350E8`. Auf der dunklen Farbe steht weiße Schrift, nimm deshalb keine zu helle.

### Eine neue Form einbauen, zum Beispiel die Spirale

**1.** Gib der Form in `Verlauf.java` einen Namen:

```java
enum Form { WELLE, RINGE, STREIFEN, AUFSTEIGEND, SPIRALE }
```

**2.** Such weiter unten in `Verlauf.java` die Stelle mit `return switch (form) {` und füg den Baustein für die Spirale (siehe unten) direkt unter dieser Zeile ein.

**3.** Trag die Form in `Kapitel.java` bei einer Farbe ein. `BLAU` ist die Startseite, da siehst du sie sofort:

```java
static final Verlauf.Farben BLAU = new Verlauf.Farben(0xFF2350E8, 0xFFDE70F0, Verlauf.Form.SPIRALE);
```

**4.** Starte das Spiel wie oben mit `runClient`, geh in eine Welt und drück **J**.

### Die Bausteine

`u` geht von links (0) nach rechts (1), `v` von oben (0) nach unten (1), und `zeit` läuft in Sekunden immer weiter. Ohne `zeit` würde sich nichts bewegen.

Die **Ringe** sind schon im Mod (`Verlauf.Form.RINGE`). Für die anderen nimmst du diese Bausteine:

<details>
<summary><b>Spirale</b>: Ringe, die sich mit dem Winkel verschieben</summary>

```java
case SPIRALE -> {
	float x = (u - 0.5f) * 3.2f;
	float y = (v - 0.5f) * 2f;
	float abstand = (float) Math.hypot(x, y);
	float winkel = (float) Math.atan2(y, x);
	yield 0.5f + 0.5f * sin(abstand * 11 + winkel * 2 - zeit);
}
```

**Probier mal:** `winkel * 2` bestimmt, wie viele Arme die Spirale hat. Nimm nur ganze Zahlen, sonst gibt es links einen Riss. Farben wie im Bild: `0xFFA52846, 0xFFFFA55A`
</details>

<details>
<summary><b>Strahlen</b>: vor allem der Winkel zählt, leicht verdreht</summary>

```java
case STRAHLEN -> {
	float x = (u - 0.5f) * 3.2f;
	float y = (v - 0.5f) * 2f;
	float abstand = (float) Math.hypot(x, y);
	float winkel = (float) Math.atan2(y, x);
	yield 0.5f + 0.5f * sin(winkel * 8 + sin(abstand * 6 - zeit) * 1.2f + zeit);
}
```

**Probier mal:** Setz statt `1.2f` eine `0f` ein, dann werden die Strahlen gerade. Farben wie im Bild: `0xFF0E5C8C, 0xFF3EF0F0`
</details>

<details>
<summary><b>Karo</b>: zwei Wellen, malgenommen</summary>

```java
case KARO -> {
	float x = (u - 0.5f) * 3.2f;
	float y = (v - 0.5f) * 2f;
	yield 0.5f + 0.5f * sin(x * 8 + zeit) * sin(y * 8 + zeit);
}
```

**Probier mal:** Mach aus beiden `8` eine `16`, dann werden die Karos halb so groß. Farben wie im Bild: `0xFF0A6955, 0xFF78EB96`
</details>

<details>
<summary><b>Lava</b>: vier Wellen, zusammengezählt</summary>

```java
case LAVA -> {
	float x = (u - 0.5f) * 3.2f;
	float y = (v - 0.5f) * 2f;
	float abstand = (float) Math.hypot(x, y);
	float summe = sin(x * 4 + zeit) + sin(y * 3.6f - zeit)
			+ sin((x + y) * 3 + zeit) + sin(abstand * 6 - zeit);
	yield 0.5f + 0.5f * summe / 2.6f;
}
```

**Probier mal:** Nimm bei einer Welle `zeit * 2`, dann wird die Lava unruhiger. Farben wie im Bild: `0xFF1B2A6B, 0xFFFFC24A`
</details>

<details>
<summary><b>Herz</b>: Ringe mit einem Abstand, der wie ein Herz geformt ist</summary>

```java
case HERZ -> {
	float x = Math.abs((u - 0.5f) * 3.2f) * 1.15f;
	float y = (0.5f - v) * 2f * 1.15f + 0.12f;
	float herz = (float) Math.hypot(x, y - 0.62f * (float) Math.sqrt(x + 0.02f));
	yield 0.5f + 0.5f * sin(herz * 11 - zeit);
}
```

**Probier mal:** Aus `- zeit` wird `+ zeit`, dann laufen die Herzen nach innen. Farben wie im Bild: `0xFF2350E8, 0xFFDE70F0`
</details>

### Deine eigene Form

Kopier einen Baustein, gib ihm einen neuen Namen und änder immer nur eine Zahl auf einmal. So siehst du sofort, was sie macht. Im schlimmsten Fall sieht es komisch aus, dann machst du die letzte Änderung einfach rückgängig.

## Der Code

| Datei | Was sie macht |
|---|---|
| `WrappedMod.java` | Startpunkt, belegt die Taste J |
| `Statistik.java` | Liest die Zahlen aus, findet den größten Wert und die Top 3 |
| `Erfolge.java` | Zählt die geschafften Fortschritte |
| `Kapitel.java` | Baut alle Seiten und wählt zufällige aus |
| `Seite.java` | Bauplan für eine Seite und ihre Zeilen |
| `Geheimfakt.java` | Liste der Aufgaben, die einen Fact freischalten |
| `Text.java` | Macht aus Ticks Stunden und aus Zentimetern Kilometer |
| `SeitenMaler.java` | Zeichnet eine Seite und lässt die Werte aufploppen |
| `Verlauf.java` | Entscheidet für jedes Pixel, welche der zwei Farben es bekommt |
| `WrappedScreen.java` | Klicken, Übergang und Ton |

## Lizenz

MIT, siehe [LICENSE](LICENSE). Gebaut von Nicole für **CodeCraft**.
