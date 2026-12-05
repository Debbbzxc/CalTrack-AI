<div align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="screenshots/banner-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="screenshots/banner-light.png">
    <img src="screenshots/banner-light.png" alt="Chompmunk — AI-powered Android calorie & weight tracker" width="100%" />
  </picture>

  <br /><br />

  <p>
    <strong>Log meals in plain English. Track calories &amp; weight offline-first with Google Gemini.</strong>
  </p>

  <p>
    <a href="https://github.com/Debbbzxc/Chompmunk/releases/latest">
      <img src="https://img.shields.io/github/v/release/Debbbzxc/Chompmunk?style=flat-square&color=D48814&label=Release" alt="Latest Release" />
    </a>
    <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-4B9634?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.1" />
    <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-2B1422?style=flat-square&logo=jetpackcompose&logoColor=F2B441" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Gemini%20AI-BYOK-646B9C?style=flat-square&logo=googlegemini&logoColor=white" alt="Google Gemini BYOK" />
  </p>

  <p>
    <a href="#screenshots">Screenshots</a> &nbsp;·&nbsp;
    <a href="#how-it-works">How It Works</a> &nbsp;·&nbsp;
    <a href="#features">Features</a> &nbsp;·&nbsp;
    <a href="#privacy--security">Privacy &amp; Security</a> &nbsp;·&nbsp;
    <a href="#get-started">Get Started</a> &nbsp;·&nbsp;
    <a href="#building-from-source">Build from Source</a>
  </p>

  <br />

  <p>
    <a href="https://github.com/Debbbzxc/Chompmunk/releases/latest">
      <img src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" alt="Get it on GitHub" height="62" />
    </a>
    &nbsp;
    <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/Debbbzxc/Chompmunk">
      <img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="62" />
    </a>
  </p>
</div>

---

## Screenshots

<sub>Previews automatically adapt to your GitHub Light or Dark theme.</sub>

<table>
  <tr>
    <td align="center" width="25%">
      <strong>Today</strong><br />
      <sub>Calorie ring &amp; AI prompt bar</sub>
    </td>
    <td align="center" width="25%">
      <strong>7-Day Calories</strong><br />
      <sub>Weekly bars &amp; adherence</sub>
    </td>
    <td align="center" width="25%">
      <strong>Weight Trend</strong><br />
      <sub>Body-weight curve over time</sub>
    </td>
    <td align="center" width="25%">
      <strong>Settings</strong><br />
      <sub>Theme, Gemini AI &amp; Sync</sub>
    </td>
  </tr>
  <tr>
    <td align="center">
      <picture>
        <source media="(prefers-color-scheme: dark)" srcset="screenshots/dashboard-dark.png">
        <source media="(prefers-color-scheme: light)" srcset="screenshots/dashboard-light.png">
        <img alt="Today Dashboard" src="screenshots/dashboard-light.png" width="195">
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
        <img alt="Settings" src="screenshots/settings-light.png" width="195">
      </picture>
    </td>
  </tr>
</table>

---

## How It Works

1. **Describe what you ate** — Type naturally into the bottom prompt bar (e.g., *"200g grilled chicken breast, 1 cup cooked rice, and a flat white"*).
2. **Review before saving** — Chompmunk sends your prompt directly to the Google Gemini REST API using your own API key and returns structured, USDA-aligned items you can edit or dismiss inline.
3. **Track daily & long-term progress** — Confirmed meals update your `CalorieRing` immediately offline, roll into 7-day calorie averages alongside your weight trend, and optionally sync to Cloud Firestore.

---

## Features

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>Natural-Language AI Logging</h3>
      Bring your own Google Gemini API key—no subscriptions or middleman servers. Defaults to <code>gemini-3.5-flash-lite</code> and lets you switch model IDs anytime in <strong>Settings → Gemini AI</strong>.
    </td>
    <td width="50%" valign="top">
      <h3>Full Manual Control</h3>
      Edit or remove AI-parsed items before committing. Add meals manually with <code>+</code>, tap any logged entry to adjust details, or swipe to delete with confirmation and undo.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>Personalized TDEE &amp; Goals</h3>
      Guided onboarding calculates BMR and TDEE (Mifflin-St Jeor) for <strong>Lose</strong>, <strong>Maintain</strong>, or <strong>Gain</strong> goals in Metric or Imperial units—recalculable anytime from Settings.
    </td>
    <td width="50%" valign="top">
      <h3>Chomp Ring Identity &amp; Liquid Glass UI</h3>
      Features the <strong>Chomp Ring</strong> vector brand mark (with Android 13+ adaptive &amp; monochrome themed icons), frosted-glass navigation chrome powered by Haze, an in-app <strong>System / Light / Dark</strong> switcher, and an expressive Chompmunk companion that respects Android's <em>Reduce Motion</em> setting.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>Offline-First + Optional Cloud Sync</h3>
      Room and DataStore serve as the local source of truth so logging works without a connection. Sign in with verified Email/Password or Google Sign-In to sync across devices via Cloud Firestore.
    </td>
    <td width="50%" valign="top">
      <h3>Portable Backups &amp; Sample Data</h3>
      Export or restore your complete meal and weight history as JSON or CSV (with spreadsheet formula sanitization), or try the app immediately with sample datasets in <a href="seed/"><code>seed/</code></a>.
    </td>
  </tr>
</table>

---

## Privacy & Security

Chompmunk is designed around **Bring Your Own Key (BYOK)** and local-first ownership:

| Protection | Implementation |
|---|---|
| **Encrypted local API key** | Your Gemini API key is encrypted at rest using Android Keystore (`AES-256-GCM`). |
| **Zero-knowledge key sync** | Optional cross-device key sync encrypts your key on-device with your passphrase (`PBKDF2WithHmacSHA256` + `AES-256-GCM`) before it ever leaves the device. |
| **Strict cloud isolation** | [`firestore.rules`](firestore.rules) enforces verified-email, owner-only access and field-level schema validation. |
| **No accidental key leaks** | Local data is excluded from Android Auto Backup and device transfer, and release builds strip `BuildConfig.GEMINI_API_KEY`. |

---

## Get Started

1. **Install the APK** — Download the latest release from [GitHub Releases](https://github.com/Debbbzxc/Chompmunk/releases/latest) or add Chompmunk to [Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/Debbbzxc/Chompmunk) for automatic update tracking.
2. **Connect Google Gemini** — Open **Settings → Gemini AI** and paste your API key from [Google AI Studio](https://aistudio.google.com/app/api-keys). Need a walkthrough? See [`GEMINI_API_KEY_GUIDE.md`](GEMINI_API_KEY_GUIDE.md).
3. *(Optional)* **Load sample data** — Import [`seed/chompmunk-seed.json`](seed/chompmunk-seed.json) or [`seed/chompmunk-seed.csv`](seed/chompmunk-seed.csv) under **Settings → Cloud Sync & Backup**.

---

## Building from Source

### Prerequisites

- **Android Studio** (Ladybug or newer) or **JDK 17** + **Android SDK 35**
- *(Optional)* A Gemini API key from [Google AI Studio](https://aistudio.google.com/app/api-keys)

### Local Build & Tests

1. **Clone the repository**
   ```bash
   git clone https://github.com/Debbbzxc/Chompmunk.git
   cd Chompmunk
   ```

2. **Create `local.properties`** in the project root
   ```properties
   sdk.dir=/path/to/Android/Sdk
   # Optional for debug builds (stripped in release builds)
   GEMINI_API_KEY=your_gemini_api_key_here
   ```

3. *(Optional)* **Enable Firebase Auth & Cloud Firestore**
   - Drop your Firebase `google-services.json` (configured for `com.chompmunk.app`) into `app/google-services.json`. If omitted, Gradle automatically skips the Google Services plugin so local builds still succeed.
   - Deploy [`firestore.rules`](firestore.rules) to your Firebase project.

4. **Build debug APK & run unit tests**
   ```bash
   ./gradlew assembleDebug
   ./gradlew testDebugUnitTest
   ```

<details>
<summary><strong>Signed release builds</strong></summary>

Set the following environment variables, then run `./gradlew assembleRelease`:

- `KEYSTORE_PATH`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

</details>

---

## Tech Stack

| Layer | Stack |
|---|---|
| **Language & UI** | Kotlin `2.1.0`, Jetpack Compose (BOM `2024.12.01`), Material 3, Haze `1.5.2` |
| **Local Storage & Crypto** | Room `2.6.1` (KSP), DataStore Preferences `1.1.1`, Android Keystore (`AES-256-GCM`) |
| **AI Integration** | Google Gemini REST API (`generativelanguage.googleapis.com`) |
| **Cloud & Auth** | Firebase BOM `33.7.0` (Auth, Firestore), Android Credential Manager `1.3.0` (Google Sign-In) |
| **Platform** | Min SDK `26` (Android 8.0) · Target & Compile SDK `35` (Android 15) · AGP `8.7.3` |

<details>
<summary><strong>Project Structure</strong></summary>

```text
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── java/com/chompmunk/app/
│       │   │   ├── data/        # Room DB, DAOs, DataStore, Firestore sync, AES-GCM ciphers
│       │   │   ├── domain/      # Gemini REST client, TDEE calculator, JSON/CSV backup codec
│       │   │   └── ui/          # Compose screens, Liquid Glass & mascot components, theme, ViewModel
│       │   └── res/             # App icons, mascot drawables, backup & extraction rules
│       └── test/                # JUnit unit tests
├── logo-kit/                    # Chomp Ring master SVGs, icon variants, presentation board & brand guidelines
├── screenshots/                 # Adaptive README banners & light/dark UI previews rendered from Compose previews
├── seed/                        # Sample JSON & CSV datasets for import/testing
├── GEMINI_API_KEY_GUIDE.md      # Step-by-step guide to creating & adding a Gemini API key
└── firestore.rules              # Cloud Firestore security & validation rules
```

</details>
