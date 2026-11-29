# MrBully architecture

MrBully is an Android app with a Compose UI, an Accessibility Service for foreground app events, and a WorkManager job for daily check-in reminders. The event log and settings live on the device. Groq provides optional generated text and audio.

```mermaid
flowchart TD
    UI[Compose screens] --> Repo[LocalRepository]
    Event[Android window event] --> Service[Accessibility Service]
    Service -->|selected package and strict mode| Repo
    Service -->|display intervention| Notify[Shared notification delivery]
    Service --> Audio[Remote audio or device TTS]
    Work[WorkManager periodic worker] -->|profile and optional reminder text| Repo
    Work --> Notify
    Repo --> Room[(Room)]
    Repo --> Prefs[(DataStore and encrypted key storage)]
    Repo -->|optional| Groq[Groq]
```

## Intervention lifecycle

```mermaid
sequenceDiagram
    participant OS as Android
    participant AS as Accessibility Service
    participant R as LocalRepository
    participant N as Notification delivery
    OS->>AS: Window state changed
    AS->>AS: Filter event and debounce by package
    AS->>R: Check restricted package and record open
    opt Strict mode is on
        AS->>R: Generate or select intervention text
        AS->>N: Attempt delivery
        N->>OS: Check app, channel and permission before posting
    end
```

The event is recorded before the strict-mode reminder decision. Debounce and last-posted notification fingerprints are in memory. The service cancels its background jobs when Android destroys it. The daily worker and service share the same delivery policy. The worker checks permission and channel state before optional generation and delivery checks again before posting. Audio is a separate branch that can use device text-to-speech.

## Local data

```mermaid
flowchart LR
    Room[(Room database)] --> P["user_profile · id"]
    Room --> R["restricted_apps · packageName"]
    Room --> E["event_logs · id, packageName, time, headphones"]
    Room --> D["daily_checkins · dateIso"]
    Room --> S["semantic_notes · id"]
    Room --> M["episodic_memories · id"]
    R -. related by package name .-> E
    Settings[(DataStore)] --> Mode[Strict mode and preferences]
```

The package name is an application-level association. Room does not enforce a foreign key between app selections and historical opens. Removing a selection can stop future tracking while historical events remain subject to the log retention policy.

Run `./gradlew :app:testDebugUnitTest` for the policy tests. On a device, verify a scheduled reminder and an accessibility-triggered intervention with the app enabled, with each channel muted, and with notification permission revoked on Android 13 or newer.
