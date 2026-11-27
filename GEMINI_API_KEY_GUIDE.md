# How to Create and Add a Gemini API Key

CalTrack AI uses your own Google Gemini API key to parse natural-language meal entries into calorie estimates. Follow the steps below to create a key in Google AI Studio and add it to the app.

## 1. Create a Gemini API Key

1. Open [Google AI Studio API Keys](https://aistudio.google.com/app/api-keys) in your browser (you can also tap **Get a Gemini API key in Google AI Studio** inside the app's Gemini AI settings).
2. Sign in with your Google account and accept the Google AI Studio terms if prompted.
3. Click **Create API key**.
4. Choose an existing Google Cloud project or create a new one, then confirm to generate the key.
5. Copy the generated key — it starts with `AIza...`.

> Keep your API key private. Do not share it publicly or commit it to a Git repository.

## 2. Add the Key in CalTrack AI

1. Open **CalTrack AI** and go to **Settings**.
2. Tap **Gemini AI**.
3. Under the **Gemini API Key** section, paste your `AIza...` key into the **API Key** field.
4. Tap **Save Key**.
5. The status pill will switch to **Active**, confirming your key is saved and ready for AI food logging.

Your key is stored locally on your device and encrypted with Android Keystore (AES-256-GCM).

## Optional: Sync Your Key Across Devices

If you are signed in to Cloud Sync:

1. In **Settings → Gemini AI**, scroll to **Encrypted Key Sync**.
2. Enter a **Sync Passphrase** (at least 6 characters).
3. Tap **Encrypt & Sync**.

Your key is encrypted on-device before being uploaded to Firestore. On another device, enter the same passphrase and tap **Restore Key**.

## Optional: Developers Building From Source

If you build the app locally, you can also provide a default key in `local.properties` in the project root:

```properties
GEMINI_API_KEY=your_gemini_api_key_here
```

Any key saved in **Settings → Gemini AI** overrides the `local.properties` value.
