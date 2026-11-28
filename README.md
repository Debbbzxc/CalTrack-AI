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
  <img src="screenshots/dashboard.jpg" alt="Daily Dashboard" width="250" />
  &nbsp;
  <img src="screenshots/history-calories.jpg" alt="7-Day Calorie History" width="250" />
  &nbsp;
  <img src="screenshots/weight-trend.jpg" alt="Weight Trend" width="250" />
</p>

## Features

- **Natural-language AI food logging** — Type meals in plain text (e.g. *"200g chicken breast and 1 cup cooked rice"*), powered by the Gemini API with USDA-aligned calorie estimates.
- **Inline review & manual entry** — Edit, adjust, or remove AI-parsed items before saving, or add/edit entries manually.
- **TDEE & goal calculator** — Onboarding wizard calculates BMR, TDEE, and daily calorie targets (Lose / Maintain / Gain) in Metric or Imperial units.
- **Daily dashboard & 7-day history** — Track progress with the `CalorieRing` gauge, browse previous days, and log body weight trends.
- **Offline-first with cloud sync** — Local persistence via Room & DataStore (excluded from Android cloud backup/device transfer), with optional Firebase Auth (verified Email/Password & Google Sign-In) and Firestore sync.
- **Zero-knowledge API key sync** — Optionally sync your Gemini API key across devices using client-side PBKDF2-HMAC-SHA256 + AES-256-GCM encryption.
- **Backup & export** — Export your data to JSON or CSV (with spreadsheet formula sanitization) and restore from backups anytime.
- **Material 3 light & dark themes** — Adaptive Emerald & Citrus Amber palette with frosted-glass bars (via Haze), following the official brand guidelines.

## Tech Stack

- **Language & UI:** Kotlin 2.1, Jetpack Compose, Material 3, Haze (frosted glass)
- **Local storage:** Room (KSP), DataStore Preferences
- **AI:** Google Gemini REST API (`generativelanguage.googleapis.com`)
- **Cloud & Auth:** Firebase Authentication, Credential Manager (Google Sign-In), Cloud Firestore
- **Min / Target SDK:** Android 8.0 (API 26) / Android 15 (API 35)

## Getting Started

### Prerequisites

- Android Studio (Ladybug or newer) or JDK 17 + Android SDK 35
- A [Google AI Studio](https://aistudio.google.com/) Gemini API key (can also be entered later in **Settings**)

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
   *(Optional for debug builds; release builds intentionally leave `BuildConfig.GEMINI_API_KEY` empty so keys are never embedded in distributed APKs — users enter their own key in **Settings**.)*

3. *(Optional)* Enable Firebase Auth & Firestore sync:
   - Place your Firebase `google-services.json` in `app/google-services.json` (the Gradle build skips the Google Services plugin automatically if this file is absent).
   - Deploy the included security rules from [`firestore.rules`](firestore.rules) (enforces verified-email, owner-only access and field validation).

4. Build and run unit tests:
   ```bash
   ./gradlew assembleDebug
   ./gradlew testDebugUnitTest
   ```

## Project Structure

```text
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/java/com/caltrack/ai/
│       │   ├── data/        # Room DB, DAOs, DataStore, Firestore sync, encryption
│       │   ├── domain/      # Gemini client, TDEE calculator, JSON/CSV backup codec
│       │   └── ui/          # Compose screens, components, theme, ViewModel
│       └── test/            # JUnit unit tests
├── branding/                # Official SVG/PNG logos, app icons & brand-guidelines.md
├── screenshots/             # App screenshots
└── firestore.rules          # Cloud Firestore security rules
```

## Branding

Official logos, app icon exports, and usage rules live in [`branding/`](branding/) (see [`branding/brand-guidelines.md`](branding/brand-guidelines.md)).
