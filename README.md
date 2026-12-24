# Jarvis Launcher

An original Android launcher inspired by iOS-style design language, with an Iron-Man/JARVIS-inspired AI core. All artwork (icons, wallpapers, arc reactor) is original and generated in-app — no Apple assets are used.

**Developer Gautam Jangid**

## Features

- **Home launcher** — paged app grid, frosted dock, search (with web fallback), page indicator, live clock widget, battery-ring widget, recent-apps row, notification badges on icons, all-apps drawer (swipe up), custom iOS-style status bar with live battery, notification shade with quick toggles, per-notification dismiss and clear-all. Set as default launcher from Settings (with a first-run banner).
- **Gestures** — swipe down anywhere for the shade, swipe up for the app drawer, double-tap the clock to summon JARVIS, long-press the arc reactor for quick actions (torch, screenshot, DND, airplane mode).
- **Hidden apps** — long-press any app to hide it; unlock with PIN (SHA-256 stored) or fingerprint/face via BiometricPrompt.
- **App lock** — lock any app behind PIN/biometrics before it opens.
- **Volume HUD** — pressing the hardware volume keys shows an iOS-style overlay with sliders for Media, Ringtone, Notifications, Calls, and Alarm (AccessibilityService + overlay window).
- **JARVIS AI** — arc-reactor button in the dock centre. Tap for a pulse animation, then speak (Hindi and English supported natively, plus other locales). Streaming responses appear above the JARVIS icon; replies are spoken with a UK-English voice (configurable rate/pitch, 24h-aware greeting). Chat history persists.
- **Multi-provider LLM** — API keys + optional model override for OpenAI, OpenRouter, Groq, Mistral, Anthropic, and Google Gemini; choose primary and fallback providers; streaming with automatic failover.
- **Agentic actions (Skydive-style)** — JARVIS can open apps, dial, send SMS, set alarms, open URLs/settings, toggle Wi-Fi/Bluetooth/DND, adjust volume, tap on-screen text, swipe, take screenshots, and go home — via the AccessibilityService.
- **Routines** — save named JARVIS commands and re-run them from quick chips in the JARVIS sheet.
- **Lock screen** — optional iOS-inspired lock screen with large clock, live notification count, swipe-up unlock, and fingerprint/face unlock (BiometricPrompt).
- **Customisation** — 12 themes, custom accent colour, auto day/night theme, 12 procedural gradient wallpapers (iOS-dark default), icon shapes (squircle/rounded/circle), icon tinting, icon size, labels, grid columns, dock blur, hide dock, custom dock apps (up to 4), 24-hour clock.
- Splash screen and About credit: **Developer Gautam Jangid**. Distinctive arc-reactor adaptive app icon.

## Build the APK

Requires JDK 17 and Android Studio (or Android SDK + Gradle 8.10+):

```bash
git clone https://github.com/alexbutcher624/jarvis-launcher.git
cd jarvis-launcher
gradle wrapper        # generates gradlew on first run (or open in Android Studio)
./gradlew assembleRelease
```

The APK is produced at `app/build/outputs/apk/release/app-release-unsigned.apk`
(sign it in Android Studio via *Build > Generate Signed Bundle / APK*).

## First-run setup

1. Set **Jarvis Launcher** as your default home app (banner on home, or Settings → Set as default launcher).
2. Grant **Draw over other apps**, **Notification access**, and **Accessibility** permissions from Settings.
3. Add at least one provider API key under Settings → JARVIS AI and pick primary/fallback providers.

## Tech

Kotlin, Jetpack Compose, Material 3, DataStore, OkHttp (SSE streaming), SpeechRecognizer, TextToSpeech, BiometricPrompt, AccessibilityService, NotificationListenerService, WindowManager overlays. See `docs/ARCHITECTURE.md`.
