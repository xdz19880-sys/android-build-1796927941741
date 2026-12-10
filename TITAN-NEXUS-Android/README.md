# TITAN NEXUS Android — Starter 0.1.0

A Kotlin + Jetpack Compose starter for a local-first hybrid personal AI assistant.

## Current implementation
- Native Android Compose interface.
- MVVM-style ViewModel and UI state.
- Pluggable `NexusBrain` interface.
- Safe local prototype response engine (no network calls, no permissions).
- Dark NEXUS dashboard and conversation screen.

## Important
This is a source-code starter, not a finished autonomous AI. The current `LocalPrototypeBrain`
is a deterministic demo, not an LLM. No cloud provider, model weights, vector memory, camera,
microphone, accessibility automation, or background agent is connected yet.

## Open
1. Install Android Studio with Android SDK 35 and JDK 17.
2. Open this folder as an existing Gradle project.
3. Let Gradle sync.
4. Run the `app` configuration on an Android 8.0+ device or emulator.

## Roadmap
- 0.2: local model adapter (llama.cpp / MediaPipe, depending on target device).
- 0.3: Room memory with user-controlled save, search, edit, and delete.
- 0.4: hybrid model router and opt-in cloud adapter.
- 0.5: tool registry and approval-gated task execution.
- 0.6: document and image understanding.
- 0.7: audit log, permissions center, encrypted local storage.

## Security principles
- Local-first by default.
- Explicit consent before cloud transmission.
- No hidden collection or background surveillance.
- Confirm before destructive, financial, messaging, or account actions.
- Keep an auditable record of agent actions.
