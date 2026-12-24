# Architecture

```
com.jarvis.launcher
├── JarvisApplication          — singletons: SettingsRepository, InstalledAppsRepository, TTS
├── MainActivity               — launcher activity (HOME), immersive, splash → HomeScreen
├── ai/
│   ├── AiProvider             — provider registry (OpenAI-compat, Anthropic, Gemini)
│   ├── AiEngine               — streaming HTTP chat with SSE parsing per provider kind
│   ├── AgentExecutor          — turns JARVIS's JSON action into device actions
│   └── JarvisViewModel        — speech in → LLM (primary/fallback) → TTS out, history, routines
├── data/                      — AppInfo, InstalledAppsRepository, SettingsRepository (DataStore),
│                              LauncherTheme (12), Wallpaper (12 procedural)
├── service/
│   ├── JarvisAccessibilityService — volume-key HUD trigger + agentic taps/swipes/screenshots
│   ├── JarvisNotificationListener + NotificationRepository/Clearer — shade data, badges, dismiss
│   ├── VolumeOverlayService   — overlay window with the 5-slider iOS volume HUD
│   └── BootReceiver
└── ui/
    ├── home/                  — HomeScreen, AppGrid (+badges), Dock (+arc reactor), StatusBar,
    │                          NotificationShade, AppDrawer, ClockWidget, BatteryRingWidget
    ├── jarvis/                — ArcReactor animation, JarvisSheet (chat + mic + chips)
    ├── lockscreen/            — LockScreenActivity (biometric + swipe-up)
    ├── settings/              — SettingsActivity (appearance, hidden/locked apps, JARVIS, permissions, about)
    ├── volume/                — VolumePanel composable
    └── splash/                — SplashScreen with credit
```

Data flow: DataStore (`SettingsRepository`) is the single source of truth for settings; `InstalledAppsRepository` exposes a `StateFlow` of installed apps filtered by hidden set; `NotificationRepository` is fed by the notification listener. JARVIS replies may end with a one-line JSON action which `AgentExecutor` performs (intents, settings, accessibility taps).
