<div align="center">
  <img src="app/src/main/res/drawable-nodpi/chompmunk_mascot.png" alt="Chompmunk mascot" width="132" />
  <h1>Chompmunk</h1>
  <p><strong>AI-powered Android calorie &amp; weight tracker with a friendly mascot, Liquid Glass UI, and offline-first sync.</strong></p>

  <p>
    <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-4B9634?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.1" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-B56B00?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/AI-Google%20Gemini-646B9C?style=flat-square&logo=googlegemini&logoColor=white" alt="Google Gemini" />
  </p>

  <p>
    <a href="https://github.com/Debbbzxc/Chompmunk/releases/latest">
      <img src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" alt="Get it on GitHub" height="64" />
    </a>
    <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/Debbbzxc/Chompmunk">
      <img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="64" />
    </a>
  </p>
</div>

---

## Screenshots

*Previews automatically adapt to your GitHub Light or Dark theme.*

<table>
  <tr>
    <td align="center"><strong>Today</strong></td>
    <td align="center"><strong>7-Day Calories</strong></td>
    <td align="center"><strong>Weight Trend</strong></td>
    <td align="center"><strong>Settings</strong></td>
  </tr>
  <tr>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="screenshots/dashboard-dark.png">
        <source media="(prefers-color-scheme: light)" srcset="screenshots/dashboard-light.png">
        <img alt="Daily Dashboard" src="screenshots/dashboard-light.png" width="195">
      </picture>
    </td>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="screenshots/history-calories-dark.png">
        <source media="(prefers-color-scheme: light)" srcset="screenshots/history-calories-light.png">
        <img alt="7-Day Calorie History" src="screenshots/history-calories-light.png" width="195">
      </picture>
    </td>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="screenshots/weight-trend-dark.png">
        <source media="(prefers-color-scheme: light)" srcset="screenshots/weight-trend-light.png">
        <img alt="Weight Trend" src="screenshots/weight-trend-light.png" width="195">
      </picture>
    </td>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="screenshots/settings-dark.png">
        <source media="(prefers-color-scheme: light)" srcset="screenshots/settings-light.png">
        <img alt="Settings and Theme Switcher" src="screenshots/settings-light.png" width="195">
      </picture>
    </td>
  </tr>
</table>

---

## What Chompmunk Does

- **Natural-language meal logging** — Type what you ate in plain text (e.g. *"200g grilled chicken breast and 1 cup cooked rice"*). Chompmunk calls the Google Gemini REST API (default `gemini-3.5-flash-lite`, configurable in **Settings → Gemini AI**) to estimate USDA-aligned portions and calories.
- **Review before saving & manual control** — Edit, adjust, or dismiss AI-parsed items inline before confirming. Add entries manually anytime, tap any meal to edit it, or swipe to delete with confirmation and undo.
- **Personalized TDEE & calorie targets** — A guided onboarding flow calculates BMR, TDEE (Mifflin-St Jeor), and daily targets for **Lose**, **Maintain**, or **Gain** goals in Metric or Imperial units—recalculable anytime from **Settings**.
- **At-a-glance daily & weekly tracking** — Monitor remaining calories with the `CalorieRing` gauge, jump across dates with the date pill, check 7-day averages and target adherence, and chart body-weight trends over time.
- **Expressive mascot & Liquid Glass UI** — Features an animated Chompmunk companion (respecting Android's *Reduce Motion* accessibility setting), frosted-glass navigation chrome powered by Haze, and an in-app **System / Light / Dark** theme switcher.
- **Offline-first with optional cloud sync** — Everything is stored locally in Room and DataStore first. Sign in with verified Email/Password or Google Sign-In to sync meals, weight history, and profile preferences via Cloud Firestore.
- **Portable backups & sample datasets** — Export or restore full history in JSON or CSV (with spreadsheet formula sanitization), or import ready-made sample data from [`seed/`](seed/).

---

## Security & Privacy

- **Encrypted API keys at rest** — Your Gemini API key is encrypted locally using Android Keystore (`AES-256-GCM`).
- **Zero-knowledge cross-device key sync** — Optionally sync your API key across devices protected by a passphrase you choose (`PBKDF2WithHmacSHA256` + `AES-256-GCM`) before it ever reaches Firestore.
- **Strict cloud isolation** — Included [`firestore.rules`](firestore.rules) enforce verified-email, owner-only access and strict field-level schema validation.
- **No accidental key leaks** — Local storage is excluded from Android Auto Backup/device transfer, and release builds intentionally strip `BuildConfig.GEMINI_API_KEY`.

---

## Quick Start (Users)

1. **Install the APK** from [GitHub Releases](https://github.com/Debbbzxc/Chompmunk/releases/latest) or track updates automatically via [Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/Debbbzxc/Chompmunk).
2. **Add your Gemini API key** in **Settings → Gemini AI** — follow the step-by-step instructions in [`GEMINI_API_KEY_GUIDE.md`](GEMINI_API_KEY_GUIDE.md).
3. *(Optional)* **Try sample data** — Import [`seed/chompmunk-seed.json`](seed/chompmunk-seed.json) or [`seed/chompmunk-seed.csv`](seed/chompmunk-seed.csv) from **Settings → Cloud Sync & Backup**.

---

## Building From Source

### Prerequisites

- Android Studio (Ladybug or newer) or **JDK 17** + **Android SDK 35**
- *(Optional)* A [Google AI Studio](https://aistudio.google.com/app/api-keys) Gemini API key

### Setup & Build

1. **Clone the repository**
   ```bash
   git clone https://github.com/Debbbzxc/Chompmunk.git
   cd Chompmunk
   ```

2. **Configure `local.properties`** in the project root
   ```properties
   sdk.dir=/path/to/Android/Sdk
   # Optional for debug builds (ignored in release builds)
   GEMINI_API_KEY=your_gemini_api_key_here
   ```

3. *(Optional)* **Enable Firebase Auth & Cloud Firestore**
   - Place your Firebase `google-services.json` (configured for `com.chompmunk.app`) in `app/google-services.json`. If absent, the Gradle script automatically skips the Google Services plugin so local builds still succeed.
   - Deploy [`firestore.rules`](firestore.rules) to your Firebase project.

4. **Build & run unit tests**
   ```bash
   ./gradlew assembleDebug
   ./gradlew testDebugUnitTest
   ```

5. *(Optional)* **Signed release builds** — Set `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` in your environment, then run `./gradlew assembleRelease`.

---

## Tech Stack

| Layer | Technologies |
|---|---|
| **Language & UI** | Kotlin 2.1, Jetpack Compose (BOM `2024.12.01`), Material 3, Haze `1.5.2` |
| **Local Storage & Crypto** | Room `2.6.1` (KSP), DataStore Preferences, Android Keystore (`AES-256-GCM`) |
| **AI** | Google Gemini REST API (`generativelanguage.googleapis.com`) |
| **Cloud & Auth** | Firebase Authentication, Android Credential Manager (Google Sign-In), Cloud Firestore |
| **Platform** | Min SDK 26 (Android 8.0) · Target / Compile SDK 35 (Android 15) |

---

## Project Layout

```text
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── java/com/chompmunk/app/
│       │   │   ├── data/        # Room DB, DAOs, DataStore, Firestore sync, AES-GCM ciphers
│       │   │   ├── domain/      # Gemini REST client, TDEE calculator, JSON/CSV backup codec
│       │   │   └── ui/          # Compose screens, Liquid Glass & mascot components, theme, ViewModel, previews
│       │   └── res/             # App icons, mascot drawables, backup & extraction rules
│       └── test/                # JUnit unit tests
├── screenshots/                 # Light & dark UI previews rendered from Compose previews
├── seed/                        # Sample JSON & CSV datasets for import/testing
├── GEMINI_API_KEY_GUIDE.md      # End-user guide to creating & adding a Gemini API key
└── firestore.rules              # Cloud Firestore security & validation rules
```
