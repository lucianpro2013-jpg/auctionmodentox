# Entox Auction (Minecraft 26.2, Fabric)
Autor: **Entox_**

## Jar bauen
1. Neues GitHub-Repository anlegen und den **Inhalt** dieses Ordners hochladen (inklusive `.github`).
2. Tab **Actions** → "Build Mod Jar" abwarten.
3. Unten beim Lauf das Artifact `entox-auction-jar` herunterladen. Die Jar ohne `-sources` ist die Mod.

Fehlt `.github` nach dem Upload: in GitHub "Add file → Create new file", Name `.github/workflows/build.yml`, Inhalt einfügen.

## Installieren
Fabric Loader 0.19.3+, Fabric API für 26.2, Jar in `.minecraft/mods`.

## Giveaway
Im Menü "Giveaway" wählen. Mitspieler schicken dir `/msg DeinName !join`. Jeder zählt einmal, die Teilnahme ist kostenlos, gezogen wird zufällig.

## Benutzen
K drücken, Item wählen, Dauer und Mindestgebot einstellen, starten.
Mitspieler zahlen dir per `/pay`. Alle Zahlungen einer Runde werden pro Spieler addiert.
Das Item übergibst du selbst an den Gewinner.

Das Zahl-Muster (Regex mit `name` und `amount`) muss zur Zahlungsnachricht deines Servers passen.
