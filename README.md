# TechReader

TechReader ist ein inoffizieller Android-Reader für deutsche Tech-Nachrichten. Die App bündelt **Golem.de**, **heise online**, **Notebookcheck** und **PlanetFOSS** in einer gemeinsamen Übersicht.

<p align="center">
  <img src="app/src/main/ic_techreader-web.png" width="128" alt="TechReader Icon">
</p>

## Funktionen

- Gemeinsame, horizontal scrollbare Tabs für alle unterstützten Nachrichtenquellen
- Quellenspezifische Aufbereitung der Artikel und Vorschaubilder
- Offline-Artikel für [Golem.de-Pur-Abonnenten](https://account.golem.de/faq)
- Geteilte Ansicht für Tablets
- Dunkelmodus
- Einstellbarer Aktualisierungszeitraum, Artikelumfang und Sync nur über WLAN
- Werbefilter mit separatem Schalter **„heise+ Artikel einblenden“**
- Korrekte UTF-8-Darstellung bei Notebookcheck und Teaserbilder für PlanetFOSS
- Optimierte Bilddarstellung bei heise; Video-Teaser und deren Klickflächen werden ausgeblendet

## Installation

Die APK steht im [aktuellsten GitHub-Release](https://github.com/sengst/android-reader/releases/latest) zum Download bereit. Für die Installation muss Android **4.4 (API 19)** oder neuer verwendet werden und die Installation aus dieser Quelle erlaubt sein.

> **Hinweis zur Signatur:** Die GitHub-APK ist mit dem im Projekt enthaltenen Debug-Keystore signiert. Sie ist für Tests und Sideloading gedacht, nicht als produktive Play-Store-Signatur.

Die Paket-ID lautet `com.sengst.techradar`. Bei einem Upgrade von einer Version mit der früheren ID `de.eknoes.inofficialgolem` muss die alte App vor der Installation deinstalliert werden, da Android es als unterschiedliche Anwendung behandelt.

## Eigener Build

Voraussetzungen:

- JDK 17
- Android SDK 34

```bash
git clone https://github.com/sengst/android-reader.git
cd android-reader
./gradlew test assemble
```

Unter Windows stattdessen:

```bat
gradlew.bat test assemble
```

Die erzeugte APK liegt anschließend unter:

```text
app/build/outputs/apk/release/app-release.apk
```

## Lizenz und Hinweise

TechReader ist ein inoffizielles Projekt. Die Namen und Marken der eingebundenen Nachrichtenquellen gehören ihren jeweiligen Inhabern. Details zur Lizenz stehen in [LICENSE.md](LICENSE.md).
