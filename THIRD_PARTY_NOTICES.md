# Drittanbieter- und Lizenzhinweise

Stand: **30. Dezember 2026**

Diese Übersicht gehört zu TechReader und soll zusammen mit dem Quelltext und der APK weitergegeben werden. TechReader selbst steht unter GPL-3.0; siehe [LICENSE.md](LICENSE.md). Die folgenden Komponenten haben eigene Lizenzen.

## Im APK enthaltene Bibliotheken

Die Versionsangaben beziehen sich auf die unmittelbar in `app/build.gradle` deklarierten Abhängigkeiten. Transitive Abhängigkeiten werden von Gradle in der jeweils aufgelösten Version eingebunden. Die vollständige Auflösung kann mit `./gradlew app:dependencies --configuration releaseRuntimeClasspath` angezeigt werden.

| Komponente | Version / Einbindung | Lizenz | Copyright- und Projekthinweis |
|---|---|---|---|
| AndroidX AppCompat | 1.6.1 | Apache-2.0 | The Android Open Source Project; Jahreszahlen in den einzelnen Quelldateien |
| AndroidX Preference | 1.1.1 | Apache-2.0 | The Android Open Source Project; Jahreszahlen in den einzelnen Quelldateien |
| AndroidX Legacy Support V4 | 1.0.0 | Apache-2.0 | The Android Open Source Project; Jahreszahlen in den einzelnen Quelldateien |
| AndroidX Fragment KTX | 1.6.1 | Apache-2.0 | The Android Open Source Project; Jahreszahlen in den einzelnen Quelldateien |
| Transitive AndroidX- und ConstraintLayout-Bibliotheken | Durch Gradle aufgelöste Versionen | Apache-2.0 | The Android Open Source Project; Details in den jeweiligen Quellarchiven |
| Material Components for Android | 1.12.0 | Apache-2.0 | The Android Open Source Project; Jahreszahlen in den einzelnen Quelldateien |
| AndroidX SwipeRefreshLayout | 1.1.0 | Apache-2.0 | The Android Open Source Project; Jahreszahlen in den einzelnen Quelldateien |
| Volley | 1.2.1 | Apache-2.0 | The Android Open Source Project; Jahreszahlen in den einzelnen Quelldateien |
| Kotlin Standard Library / Stdlib JDK7 | 1.9.10 | Apache-2.0 | JetBrains s.r.o. und Kotlin Programming Language contributors; Jahreszahlen in den einzelnen Quelldateien |
| Error Prone Annotations | Transitiv über Material Components | Apache-2.0 | The Error Prone Authors; Jahreszahlen in den einzelnen Quelldateien |
| JetBrains Annotations | Transitiv über Kotlin | Apache-2.0 | JetBrains s.r.o. und weitere in den Quelldateien genannte Autoren |

Der vollständige **Apache License 2.0**-Text liegt in [licenses/Apache-2.0.txt](licenses/Apache-2.0.txt).

Quellen der unmittelbar eingebundenen Bibliotheken:

- [AndroidX](https://github.com/androidx/androidx)
- [Material Components for Android 1.12.0](https://github.com/material-components/material-components-android/tree/1.12.0)
- [AndroidX SwipeRefreshLayout](https://github.com/androidx/androidx)
- [Volley 1.2.1](https://github.com/google/volley/tree/1.2.1)
- [Kotlin 1.9.10](https://github.com/JetBrains/kotlin/tree/v1.9.10)
- [Error Prone](https://github.com/google/error-prone)
- [JetBrains Annotations](https://github.com/JetBrains/java-annotations)

## Ausschließlich für Tests verwendete Komponenten

Die folgenden Bibliotheken werden nur für lokale Tests verwendet und sind **nicht Bestandteil der erzeugten APK**:

| Komponente | Version | Lizenz | Copyright- und Projekthinweis |
|---|---|---|---|
| JUnit | 4.13.2 | EPL-1.0 | [JUnit-Projekt](https://github.com/junit-team/junit4/tree/r4.13.2); Lizenztext in [licenses/EPL-1.0.txt](licenses/EPL-1.0.txt) |
| Hamcrest Core (transitiv über JUnit) | 1.3 | BSD-3-Clause | Copyright (c) 2000-2006, www.hamcrest.org; Lizenztext in [licenses/BSD-3-Clause-Hamcrest.txt](licenses/BSD-3-Clause-Hamcrest.txt) |
| Robolectric | 4.12.2 | MIT; einzelne Dateien Apache-2.0 | Copyright (c) 2010 Xtreme Labs, Pivotal Labs and Google Inc.; Details in [licenses/Robolectric-LICENSE.txt](licenses/Robolectric-LICENSE.txt) |

## Build-Werkzeuge

Android Gradle Plugin 8.2.0, Kotlin Gradle Plugin 1.9.10, Gradle 8.2, JDK 17 und das Android SDK werden zum Erzeugen des Builds verwendet. Sie werden nicht als Anwendungsbibliotheken in die APK übernommen.

Der **Gradle Wrapper 8.2** ist als `gradle/wrapper/gradle-wrapper.jar` im Quelltext-Repository enthalten, aber nicht in der APK. Er steht unter Apache-2.0; Copyright-Hinweise der Gradle-Autoren stehen im [Gradle-Quelltext](https://github.com/gradle/gradle/tree/v8.2.0). Es gilt der oben verlinkte vollständige Apache-Lizenztext.

## Quellenlogos und Marken

Die lokal gebündelten Quellenlogos sind Marken der jeweiligen Nachrichtenanbieter und keine eigene Open-Source-Lizenz von TechReader. Ihre Originalquellen, die Größenänderung und die farbliche Anpassung des Golem-Logos sind in [SOURCE_LOGOS.md](SOURCE_LOGOS.md) dokumentiert. Die Verwendung dient ausschließlich der Kennzeichnung der ausgewählten Quellen; Marken- und sonstige Rechte bleiben bei den jeweiligen Inhabern.
