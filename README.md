<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="branding/svg/caltrack-lockup-horizontal-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset="branding/svg/caltrack-lockup-horizontal-color.svg">
    <img alt="CalTrack AI" src="branding/svg/caltrack-lockup-horizontal-color.svg" width="360">
  </picture>
</p>

<p align="center">
  <strong>AI-powered Android calorie &amp; weight tracker built with Jetpack Compose, Gemini, and Firebase.</strong>
</p>

<p align="center">
  <a href="https://github.com/Debbbzxc/CalTrack-AI/releases/latest">
    <img alt="Get it on GitHub" src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" height="70">
  </a>
  <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/Debbbzxc/CalTrack-AI">
    <img alt="Get it on Obtainium" src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" height="70">
  </a>
</p>

<p align="center">
  Download the latest APK from <a href="https://github.com/Debbbzxc/CalTrack-AI/releases/latest">GitHub Releases</a> or install &amp; auto-update via <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/Debbbzxc/CalTrack-AI">Obtainium</a>.
</p>

## Screenshots

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="screenshots/dashboard-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="screenshots/dashboard-light.png">
    <img alt="Daily Dashboard" src="screenshots/dashboard-light.png" width="195">
  </picture>
  &nbsp;
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="screenshots/history-calories-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="screenshots/history-calories-light.png">
    <img alt="7-Day Calorie History" src="screenshots/history-calories-light.png" width="195">
  </picture>
  &nbsp;
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="screenshots/weight-trend-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="screenshots/weight-trend-light.png">
    <img alt="Weight Trend" src="screenshots/weight-trend-light.png" width="195">
  </picture>
  &nbsp;
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="screenshots/settings-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="screenshots/settings-light.png">
    <img alt="Settings &amp; Theme Switcher" src="screenshots/settings-light.png" width="195">
  </picture>
</p>

## Features

- **Natural-language AI food logging** — Type meals in plain text (e.g. *"200g chicken breast and 1 cup cooked rice"*), powered by the Gemini REST API (defaults to `gemini-3.5-flash-lite`, configurable in **Settings**) with USDA-aligned calorie estimates. See [`GEMINI_API_KEY_GUIDE.md`](GEMINI_API_KEY_GUIDE.md) for key setup.
- **Inline review, swipe-to-delete & manual entry** — Edit, adjust, or remove AI-parsed items before saving, swipe to delete logged meals with undo, or add/edit entries manually.
- **TDEE & goal calculator** — Onboarding wizard (Mifflin-St Jeor) calculates BMR, TDEE, and daily calorie targets (Lose / Maintain / Gain) in Metric or Imperial units, and can be recalculated anytime from **Settings**.
- **Daily dashboard, 7-day history & weight trends** — Track progress with the `CalorieRing` gauge, browse previous days via the date pill, review 7-day calorie averages and target adherence, and log body weight trends.
- **Liquid Glass UI & theme switcher** — iOS 26–inspired Liquid Glass floating tab bar and frosted-glass surfaces powered by Haze, grouped surfaces, reduce-motion support, and an in-app **System / Light / Dark** theme selector.
- **Offline-first with cloud sync** — Local persistence via Room & DataStore (excluded from Android cloud backup/device transfer), with optional Firebase Auth (verified Email/Password & Google Sign-In) and Cloud Firestore sync.
- **Encrypted API key storage & zero-knowledge sync** — Local Gemini API keys are encrypted with Android Keystore (AES-256-GCM) and can optionally sync across devices using client-side PBKDF2-HMAC-SHA256 + AES-256-GCM encryption.
- **Backup, export & sample data** — Export your data to JSON or CSV (with spreadsheet formula sanitization), restore from backups anytime, or import sample records from [`seed/`](seed/).

## Tech Stack

- **Language & UI:** Kotlin 2.1, Jetpack Compose (BOM 2024.12.01), Material 3, Haze 1.5.2 (Liquid Glass / frosted blur)
- **Local storage:** Room 2.6 (KSP), DataStore Preferences, Android Keystore (AES-256-GCM)
- **AI:** Google Gemini REST API (`generativelanguage.googleapis.com`, default `gemini-3.5-flash-lite`)
- **Cloud & Auth:** Firebase Authentication, Credential Manager (Google Sign-In), Cloud Firestore
- **Min / Target SDK:** Android 8.0 (API 26) / Android 15 (API 35)

## Getting Started

### Prerequisites

- Android Studio (Ladybug or newer) or JDK 17 + Android SDK 35
- A [Google AI Studio](https://aistudio.google.com/) Gemini API key — see [`GEMINI_API_KEY_GUIDE.md`](GEMINI_API_KEY_GUIDE.md) (can also be entered later in **Settings → Gemini AI**)

### Local Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/Debbbzxc/CalTrack-AI.git
   cd CalTrack-AI
   ```

2. Configure `local.properties` in the project root:
   ```properties
   sdk.dir=/path/to/Android/Sdk
   GEMINI_API_KEY=your_gemini_api_key_here
   ```
   *(Optional for debug builds; release builds intentionally leave `BuildConfig.GEMINI_API_KEY` empty so keys are never embedded in distributed APKs — users enter their own key in **Settings → Gemini AI**.)*

3. *(Optional)* Enable Firebase Auth & Firestore sync:
   - Place your Firebase `google-services.json` in `app/google-services.json` (the Gradle build skips the Google Services plugin automatically if this file is absent).
   - Deploy the included security rules from [`firestore.rules`](firestore.rules) (enforces verified-email, owner-only access and field validation).

4. Build and run unit tests:
   ```bash
   ./gradlew assembleDebug
   ./gradlew testDebugUnitTest
   ```

5. *(Optional)* Try sample data:
   - Import [`seed/caltrack-seed.json`](seed/caltrack-seed.json) or [`seed/caltrack-seed.csv`](seed/caltrack-seed.csv) from **Settings → Cloud Sync & Backup** to populate sample meals and weight history for testing.

## Project Structure

```text
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/java/com/caltrack/ai/
│       │   ├── data/        # Room DB, DAOs, DataStore, Firestore sync, encryption
│       │   ├── domain/      # Gemini client, TDEE calculator, JSON/CSV backup codec
│       │   └── ui/          # Compose screens, Liquid Glass components, theme, ViewModel, UiPreviews.kt
│       └── test/            # JUnit unit tests
├── branding/                # Official SVG/PNG logos, app icons & brand-guidelines.md
├── screenshots/             # Light & dark Compose preview screenshots
├── seed/                    # Sample JSON & CSV backup datasets
├── GEMINI_API_KEY_GUIDE.md  # Step-by-step Gemini API key setup guide
└── firestore.rules          # Cloud Firestore security rules
```

## Branding

Official logos, app icon exports, and usage rules live in [`branding/`](branding/) (see [`branding/brand-guidelines.md`](branding/brand-guidelines.md)).
