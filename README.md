# Jarvis Launcher

An original Android launcher inspired by iOS-style design language, with an Iron-Man/JARVIS-inspired AI core. All artwork (icons, wallpapers, arc reactor) is original and generated in-app — no Apple assets are used.

**Developer Gautam Jangid**

## Features

- **Home launcher** — paged app grid, frosted dock, search, page indicator, live clock widget, notification badges on icons, swipe-up/all-apps drawer, live battery in the status bar; set as default launcher from Settings.
- **App management** — long-press an app for Hide / App info / Uninstall.
- **Custom system-style UI** — hides the Android status bar and draws its own iOS-style status bar, notification shade with quick toggles, and control-centre-style panel.
- **Hidden apps** — long-press any app to hide it; unlock with a PIN (SHA-256 stored) via the lock icon next to search. Biometric unlock is available on the lock screen.
- **Volume HUD** — pressing the hardware volume keys shows an iOS-style overlay panel with sliders for Media, Ringtone, Notifications, Calls, and Alarm (via AccessibilityService + overlay window).
- **JARVIS AI** — arc-reactor button in the centre of the dock. Tap for a pulse animation, then speak (Hindi and English supported natively, plus other locales). Streaming responses appear above the JARVIS icon; replies are spoken with a UK-English voice (configurable rate/pitch).
- **Multi-provider LLM** — add API keys for OpenAI, OpenRouter, Groq, Mistral, Anthropic, and Google Gemini; choose a primary and a fallback provider. Streaming with automatic failover.
- **Agentic actions** — JARVIS can open apps, dial numbers, send SMS, set alarms, open URLs/settings, toggle Wi-Fi/Bluetooth/DND, and adjust volume; on-screen taps are performed through the AccessibilityService (Skydive-style).
- **Lock screen** — optional iOS-inspired lock screen with large clock, fingerprint/face unlock (BiometricPrompt) and preview from Settings.
- **Customisation** — 12 themes, custom accent colour, 12 procedural gradient wallpapers (iOS-dark default), icon shapes (squircle/rounded/circle), icon tinting, icon size, labels, grid columns, dock blur, custom dock apps (up to 4).
- **App lock** — lock any app behind the PIN/biometrics before it opens.
- **Widgets** — live clock widget and battery-ring widget on the home screen.
- Splash screen and About credit: **Developer Gautam Jangid**. Distinctive arc-reactor adaptive app icon.

## Build the APK

Requires JDK 17 and Android Studio (or Android SDK + Gradle 8.10+):

```bash
git clone https://github.com/alexbutcher624/jarvis-launcher.git
cd jarvis-launcher
gradle wrapper        # generates gradlew on first run (or open in Android Studio)
./gradlew assembleRelease
```

The signed APK is produced at `app/build/outputs/apk/release/app-release-unsigned.apk`
(sign it in Android Studio via *Build > Generate Signed Bundle / APK*).

## First-run setup

1. Set **Jarvis Launcher** as your default home app (Settings → Set as default launcher, or Android's chooser on first Home press).
2. Grant **Draw over other apps**, **Notification access**, and **Accessibility** permissions from Settings.
3. Add at least one provider API key under Settings → JARVIS AI and pick primary/fallback providers.

## Tech

Kotlin, Jetpack Compose, Material 3, DataStore, OkHttp (SSE streaming), SpeechRecognizer, TextToSpeech, BiometricPrompt, AccessibilityService, NotificationListenerService, WindowManager overlays.
