<p align="center">
    <img src="Resources/Icon.png" alt="Project Icon" width="250" />
</p>

<p align="center">
    <img src="https://img.shields.io/github/v/release/Kankoda/Langlot-Android?color=forestgreen&sort=semver" alt="Version" />
    <a href="https://kankoda.com/sdks/langlot"><img src="https://img.shields.io/badge/license-commercial-red.svg" alt="Commercially Licensed" /></a>
</p>


# Langlot for Android

Langlot is an on-device autocomplete & autocorrection SDK for Android, as well as for [all major Apple platforms][Apple].

Langlot suggests words and fixes typos while the user types, and can predict the next word before it's typed. It supports many languages and runs entirely on-device, which means that it's fast, works offline, and never sends what the user types to a server.



## Installation

Langlot's release binaries are attached to the releases in this repository. Add an Ivy repository that points to the release downloads to your `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        exclusiveContent {
            forRepository {
                ivy("https://github.com/Kankoda/Langlot-Android/releases/download") {
                    patternLayout { artifact("[revision]/[artifact].[ext]") }
                    metadataSources { gradleMetadata() }
                }
            }
            filter { includeGroup("com.kankoda") }
        }
    }
}
```

Then add Langlot to your app's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.kankoda:langlot:1.0.0")
}
```

This package requires a license to be used. You can sign up for a free or paid license from the [website][Website], then register it as described below.



## Supported Platforms

Langlot requires Android 7.0 (API 24) or later, Java 17, and Kotlin 2.3 or later.

Langlot is also available for all major Apple platforms. See the [Apple repository][Apple] for more information.



## Getting Started

You must first use your license to unlock the SDK:

```kotlin
import com.kankoda.langlot.Langlot
import com.kankoda.langlot.licenses.LanglotLicenseType

Langlot.registerLicense(context, LanglotLicenseType.Gumroad("your-license-key"))
```

This is a suspending function, which validates the license key and throws an error if the license is invalid. Call it from a coroutine when your app starts, before you set a language.

You can then create a Langlot instance, set a language, and start making predictions on any text:

```kotlin
import com.kankoda.langlot.Langlot
import com.kankoda.langlot.LanglotLanguage

val langlot = Langlot(context)

langlot.setLanguage(LanglotLanguage.EnglishUS) { progress ->
    // Optional download progress, from 0 to 1
}

val candidates = langlot.predict("helo")
```

Setting a language is also a suspending function, which downloads the language file the first time the language is used. Downloaded languages are stored on the device, and work offline from then on.

Each candidate has a `text` and a `backspaceCount`, which is the number of characters to remove before inserting the text. A candidate where `isAutocorrect` is true should be applied automatically when the user ends the word.

Langlot adds the `INTERNET` permission to your app, since it's needed to validate licenses and to download language files. The text that the user types is never sent anywhere.



## Languages

Langlot supports the following languages:

| Language               | Symbol                | Identifier | Language file |
|------------------------|-----------------------|------------|---------------|
| Croatian               | `Croatian`            | `hr`       | `hr`          |
| Czech                  | `Czech`               | `cs`       | `cs`          |
| Danish                 | `Danish`              | `da`       | `da`          |
| Dutch                  | `Dutch`               | `nl`       | `nl`          |
| English                | `English`             | `en`       | `en_US`       |
| English (Australia)    | `EnglishAustralia`    | `en_AU`    | `en_GB`       |
| English (Canada)       | `EnglishCanada`       | `en_CA`    | `en_US`       |
| English (South Africa) | `EnglishSouthAfrica`  | `en_ZA`    | `en_GB`       |
| English (UK)           | `EnglishGB`           | `en_GB`    | `en_GB`       |
| English (US)           | `EnglishUS`           | `en_US`    | `en_US`       |
| Finnish                | `Finnish`             | `fi`       | `fi`          |
| French                 | `French`              | `fr`       | `fr`          |
| German                 | `German`              | `de`       | `de`          |
| Hungarian              | `Hungarian`           | `hu`       | `hu`          |
| Icelandic              | `Icelandic`           | `is`       | `is`          |
| Italian                | `Italian`             | `it`       | `it`          |
| Latvian                | `Latvian`             | `lv`       | `lv`          |
| Lithuanian             | `Lithuanian`          | `lt`       | `lt`          |
| Norwegian (Bokmål)     | `NorwegianBokmal`     | `nb`       | `nb`          |
| Polish                 | `Polish`              | `pl`       | `pl`          |
| Portuguese (Brazil)    | `PortugueseBR`        | `pt_BR`    | `pt_BR`       |
| Portuguese (Portugal)  | `PortuguesePT`        | `pt_PT`    | `pt_PT`       |
| Romanian               | `Romanian`            | `ro`       | `ro`          |
| Slovak                 | `Slovak`              | `sk`       | `sk`          |
| Slovenian              | `Slovenian`           | `sl`       | `sl`          |
| Spanish                | `Spanish`             | `es`       | `es`          |
| Swedish                | `Swedish`             | `sv`       | `sv`          |

The symbols are `LanglotLanguage` values, like `LanglotLanguage.Swedish`. Each language uses a language file with a dictionary and a language model. Some languages share a language file.



## Documentation

The [online documentation][Documentation] has a thorough getting-started guide, detailed feature articles, code samples, etc.

> [!NOTE]
> The documentation covers the Apple SDK, which has very similar APIs. Android-specific documentation will be added later.



## Demo App

The `Demo` folder has a demo app that lets you test Langlot. Open the folder in Android Studio to run it.

Note that the demo license only works for the demo's application ID. Use your own license if you change it.



## Contact

This package is developed by [Kankoda][Kankoda] in Stockholm, Sweden. Feel free to [reach out][Email] if you have any questions or feedback, or if you need support integrating this package into your app.



## Commercial License

This package requires a license to be used. You can sign up on the [product website][Website] or the [online license store][LicenseStore].



[Email]: mailto:info@kankoda.com
[Kankoda]: https://kankoda.com
[Website]: https://kankoda.com/sdks/langlot
[Apple]: https://github.com/Kankoda/Langlot

[Documentation]: https://kankoda.github.io/Langlot/
[LicenseStore]: https://kankoda.gumroad.com/l/langlot
