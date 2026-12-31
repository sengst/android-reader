# TechReader

TechReader ist ein inoffizieller Android-Reader für deutsche Tech-Nachrichten. Die App bündelt zehn Quellen – **Golem.de**, **heise online**, **Notebookcheck**, **PlanetFOSS**, **futurezone.at**, **computerbase.de**, **t3n.de**, **winfuture.de**, **netzwelt.de** und **basicthinking.de** – in einer gemeinsamen Material-Design-Übersicht.

<p align="center">
  <img src="app/src/main/ic_techreader-web.png" width="128" alt="TechReader Icon">
</p>

## Funktionen

- Material-3-Design mit Light-/Dark-Farben, MaterialToolbar, Tabs und Artikel-Cards; Card-Stil **Elevated**, **Filled** oder **Outlined**, eigene Card-Hintergrund- und Schriftfarben, Quellenleiste wahlweise im bisherigen oder Material-3-App-Bar-Stil, optional klassische Liste ohne Cards
- Eigene Impressumsübersicht mit Links für alle zehn Nachrichtenquellen
- Horizontal scrollbare, in den Einstellungen auswählbare Tabs für alle zehn Nachrichtenquellen
- Festlegbare Reihenfolge der Quellen-Tabs über eine eigene Auf-/Ab-Übersicht
- Optionale quellenbezogene Akzentfarben mit visuellem HSV-Farbpicker sowie lokal gebündelte Logos und Homepage-Links in der Feedübersicht
- Standardmäßig aktiv sind Golem.de, heise online, Notebookcheck und PlanetFOSS; die sechs neuen Quellen sind optional
- Golem-Karrierewelt-Werbeblöcke werden in Feed und Artikelansicht ausgeblendet
- Quellenspezifische Aufbereitung der Artikel, Kategorien und Vorschaubilder
- Offline-Artikel für [Golem.de-Pur-Abonnenten](https://account.golem.de/faq)
- Geteilte Ansicht für Tablets
- Globale Mobil-/Desktopansicht für alle Nachrichtenquellen; der Systemstandard erhält das bisherige Verhalten
- Dunkelmodus
- Einstellbarer Aktualisierungszeitraum, Artikelumfang und Sync nur über WLAN
- Quellenbezogene Werbefilter für Kategorien, Titelmarker und gewerbliche Linkpfade
- Eigener Bereich **„Quelleneinstellungen“** mit Werbefilter sowie Schaltern für **Golem (G+)**, **heise+** und **t3n+**; alle Plus-Artikel sind standardmäßig ausgeblendet
- Korrekte UTF-8-Darstellung bei Notebookcheck und Teaserbilder für PlanetFOSS
- Optimierte Bilddarstellung bei heise; Video-Teaser und deren Klickflächen werden ausgeblendet

## Installation

Die APK steht im [aktuellsten GitHub-Release](https://github.com/sengst/android-reader/releases/latest) zum Download bereit. Für die Installation muss Android **4.4 (API 19)** oder neuer verwendet werden und die Installation aus dieser Quelle erlaubt sein.

> **Hinweis zur Signatur:** Die GitHub-APK ist mit dem im Projekt enthaltenen Debug-Keystore signiert. Sie ist für Tests und Sideloading gedacht, nicht als produktive Play-Store-Signatur.

Die Paket-ID lautet `com.sengst.techreader`. Bei einem Upgrade von einer Version mit der früheren ID `de.eknoes.inofficialgolem` **oder `com.sengst.techradar`** muss die alte App vor der Installation deinstalliert werden, da Android es als unterschiedliche Anwendung behandelt.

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

## Datenschutz

Die [Datenschutzerklärung von TechReader](PRIVACY.md) erläutert Feed-Abrufe, WebView-Cookies, lokale Speicherung und den Golem-Pur-Token. Sie ist in der App auch offline unter **Einstellungen → Datenschutzerklärung** verfügbar.

## Herkunft, Änderungen und Lizenz

TechReader basiert auf der [Golem.de Android App von Soenke Huster (`eknoes`)](https://github.com/eknoes/golem-android-reader). TechReader ist eine von `sengst` ab Dezember 2026 umfangreich veränderte und erweiterte Version; die Änderungen umfassen unter anderem das TechReader-Branding, zusätzliche Nachrichtenquellen, die Paket-ID `com.sengst.techreader` und Verbesserungen an Darstellung und Navigation. Stand dieses Änderungshinweises ist der **30. Dezember 2026**. Die ursprüngliche Autorschaft bleibt durch diesen Hinweis und die Git-Historie dokumentiert.

TechReader einschließlich dieser Änderungen steht unter der **GNU General Public License, Version 3 (GPL-3.0)**. Der vollständige Lizenztext steht in [LICENSE.md](LICENSE.md). Den zum jeweiligen Release gehörenden Quelltext stellt GitHub zusammen mit dem Release bereit; er kann auch über dieses Repository und die oben beschriebenen Build-Schritte erzeugt werden.

Die eingesetzten Drittanbieter-Komponenten und deren Copyright- und Lizenzhinweise sind in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) aufgeführt. Die vollständigen Lizenztexte liegen zusätzlich unter [licenses/](licenses/).

TechReader ist ein inoffizielles Projekt. Die Namen und Marken der eingebundenen Nachrichtenquellen gehören ihren jeweiligen Inhabern.
