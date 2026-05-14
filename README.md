# Grama-Urja — Crowdsourced Power Monitoring

Grama-Urja (**ಗ್ರಾಮ-ಊರ್ಜಾ**) is a VTU-ready Android project that lets farmers share whether electricity is **ON** or **OFF** for a transformer zone. Updates sync through Firebase Realtime Database, notify neighbours through Firebase Cloud Messaging topics, and stay readable offline thanks to Room caches.

## Highlights

- **MVVM + Repository pattern** with Kotlin coroutines and ViewBinding.
- **Firebase Auth + Realtime Database + FCM** wiring with manual dependency injection via `GramaUrjaApplication`.
- **Room** caches the latest status plus scrollable history for intermittent connectivity.
- **Pump timer** heuristic based on crop type, acreage, and pump HP.
- **English + Kannada** UI strings (`values`, `values-kn`).
- **Bonus polish**: Material 3 day/night themes, animated dashboard bulb, analytics chart (MPAndroidChart), optional Kannada Text-To-Speech cues.

## Module map

| Layer | Responsibility |
| --- | --- |
| `ui/*` | Fragments, adapters, `MainActivity`, `ViewModel`s |
| `data/remote` | Firebase listeners & transactional writes |
| `data/local` | Room entities / DAO / `AppDatabase` |
| `data/repository` | Offline-first bridging helpers |
| `service` | `GramaUrjaMessagingService` handles downstream notifications |
| `util` | Pump calculator, connectivity probe, topic sanitisation, Kannada TTS |

## Quick start

1. Install **Android Studio Ladybug+** with SDK **34** and JDK **17**.
2. Replace `app/google-services.json` with the JSON downloaded from your Firebase console (same package `com.gramaurja.app`).
3. Import the project (`File → Open → GramaUrja`).
4. Sync Gradle, then **Run ▶** on an emulator or hardware device with Google Play services.

> The bundled `google-services.json` is only a structural placeholder so Gradle can resolve the plugin — swap it before connecting to a live Firebase project.

## Firebase checklist

Follow `docs/FIREBASE_SETUP.md` for:

- Enabling Email/Password authentication.
- Creating the Realtime Database and applying production-grade Security Rules.
- Turning on Firebase Cloud Messaging.
- Deploying the optional Cloud Function that broadcasts topic notifications whenever `/powerStatus/{zoneId}` flips.

Seed demo nodes using `docs/sample_rtdb.json` (adjust zones / zone IDs to match your village pilots).

## Gradle wrapper

If Android Studio does not auto-generate wrappers, from the repo root run:

```bash
gradle wrapper --gradle-version 8.7
```

Then builds use `./gradlew assembleDebug`.

## Offline behaviour

- Firebase keeps its own offline queue; Room mirrors the latest `/powerStatus/{zoneId}` payload and the newest `/powerHistory/{zoneId}` rows pulled while online.
- History search & filtering operate on the cached rows — use the **All cached zones** chip to audit everything stored locally.

## Admin workflow

1. Promote a trusted operator by setting `users/{uid}/admin` to `true` in the Realtime Database console.
2. They gain UI access to **Admin panel** from Profile.
3. Admin capabilities: register feeder IDs under `/zones`, delete abusive `/powerHistory/{zoneId}/{pushId}` rows, and inspect aggregate counters.

## Evaluation notes for reviewers

- Repository writes use multi-path updates so `/powerStatus` and `/powerHistory` stay consistent.
- Notifications rely on FCM **topics** (`zone_<sanitizedZoneId>`); see `TopicIds`.
- Pump irrigation math is documented directly inside `PumpCalculator` for easy tuning with agronomy guidance.

## License

Provided as-is for academic submission; tighten Firebase rules and secrets before any production deployment.
# GramaUrja
# GramaUrja
