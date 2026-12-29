# Huawei Health — Project 2
### TM2213 Mobile Programming · Advanced Data, APIs & Sensor Integration

**Student:** LIUYULIN · **Matric:** A206211 · **Instructor:** NORIZAL  
**SDG:** SDG 3 — Good Health and Well-being (Malaysia)  
**App:** Huawei Health  
**Package:** `com.huaweihealth.app`

**Project 2 documents**

- [Demo Guide PDF](A206211_LIUYULIN_NORIZAL_Project2_Demo_Guide.pdf)
  · [DOCX](A206211_LIUYULIN_NORIZAL_Project2_Demo_Guide.docx)
  — 2-page quick guide for showing the app to the instructor
- [Project 2 Report PDF](A206211_LIUYULIN_NORIZAL_Project2_Report.pdf)
  · [DOCX](A206211_LIUYULIN_NORIZAL_Project2_Report.docx)
- [VSR Script PDF](A206211_LIUYULIN_NORIZAL_Project2_VSR_Script.pdf)
  · [DOCX](A206211_LIUYULIN_NORIZAL_Project2_VSR_Script.docx)
  · [Markdown](VSR_SCRIPT_Project2.md)
- [Firebase setup](FIREBASE_SETUP.md) · [Firestore rules](firestore.rules)

Huawei Health continues the Project 1 SDG 3 theme: it helps Malaysian university
students connect movement, sleep, food and weight. Project 2 upgrades the app
with **Room local persistence, Firebase Firestore cloud community/backup, a live
REST API (Open-Meteo Air Quality), and two hardware sensors (GPS and
accelerometer)**.

| Today dashboard | Environment (API + GPS) | Movement sensor |
|---|---|---|
| ![Today](screenshots/01_today_project2.png) | ![Environment](screenshots/02_environment_api.png) | ![Movement](screenshots/03_movement_sensor.png) |

| Community (Firestore) | Room persistence |
|---|---|
| ![Community](screenshots/04_community_firestore.png) | ![Persistence](screenshots/05_room_persistence.png) |

---

## 1. Minimum 7 screens — this app has 9

| # | Screen | Route | Role / Project 2 feature |
|---|--------|-------|---------------------------|
| 1 | **Today** | `home` | Dashboard + Project 2 Live Tools entry points |
| 2 | **History** | `history` | Room-backed list, filters, weekly totals |
| 3 | **New check-in** (Add) | `log?type={type}` | Form input; writes to Room |
| 4 | **Insights** | `insights` | Weekly score, chart, goals |
| 5 | **Profile** | `profile` | Name, goals, milestones, reset |
| 6 | **Check-in detail** | `detail/{entryId}` | Single record, delete |
| 7 | **Environment** | `environment` | **REST API** (Retrofit + Open-Meteo) + **GPS sensor** |
| 8 | **Movement sensor** | `movement` | **Accelerometer** live values + motion peaks |
| 9 | **Community** | `community` | **Firebase Firestore** community board + Room backup |

The bottom taskbar still has five usable functions (Today, History, Add,
Insights, Profile); the other four screens open from **Live Tools · Project 2**
on Today. This satisfies the minimum of 7 screens without crowding the bottom
bar with nine tabs.

---

## 2. Four Project 2 technical pillars

### Pillar A — Local persistence: Room

Files:

```text
data/local/HealthEntryEntity.kt      entity + Room type mappers
data/local/HealthEntryDao.kt         @Dao: insert / delete / observe Flow
data/local/UserProfileDao.kt         profile name + goals
data/local/HealthDatabase.kt         RoomDatabase singleton (huawei_health.db)
data/HealthRepository.kt             repository interface
data/RoomHealthRepository.kt         maps Room rows ↔ UI models
HuaweiHealthApplication.kt           creates the single DB + repository
```

- `HealthViewModel` observes `repository.entries` (a `Flow`) and updates
  `uiState`; writes go through the ViewModel → repository → Room.
- The database persists check-ins and profile goals across app restarts. The
  screenshot above shows the “Sensor stretch” entry (42 minutes on Today) still
  present after force-stop/relaunch.
- First launch seeds seven days of sample data once; deleting all entries does
  not bring the sample back.

### Pillar B — Cloud: Firebase Firestore

Files:

```text
data/CloudRepository.kt              FirestoreCloudRepository + CommunityPost
ui/screens/CommunityScreen.kt        public wellness board + backup button
HuaweiHealthApplication.kt           creates FirestoreCloudRepository
```

Collections:

```text
community_posts/{postId}             author, title, note, createdAt
users/{androidId}                    profile + goals
users/{androidId}/entries/{entryId}  backup of Room check-ins
```

**Activation needs your own Firebase project.** Add `app/google-services.json`
from Firebase Console, and the build script automatically applies the Google
Services plugin (see [FIREBASE_SETUP.md](FIREBASE_SETUP.md)). Firestore rules are
provided in [firestore.rules](firestore.rules).

Until the file is added, the Community screen runs a clearly labelled **local
demo board** so the app stays runnable for Room/API/sensor marking; all Firestore
code is already in place and activates automatically once configured.

### Pillar C — Web API: Retrofit + Open-Meteo Air Quality

Files:

```text
data/AirQuality.kt                   response models + @GET interface + AQI maths
data/AirQualityApiClient.kt          Retrofit singleton (base URL)
ui/screens/EnvironmentScreen.kt      live UI + GPS permission flow
viewmodel/HealthViewModel.kt         airQuality state + refreshAirQuality()
```

- Base URL: `https://air-quality-api.open-meteo.com/`
- Endpoint: `GET v1/air-quality?latitude=…&longitude=…&current=pm10,pm2_5,…`
- Free, no API key; returns live PM10, PM2.5, CO, NO₂, O₃ and SO₂.
- The app computes an approximate **US AQI** from PM2.5 and shows plain-language
  outdoor activity advice (e.g. 15.5 µg/m³ → AQI ≈ 58, Moderate).
- Network loading and errors are shown in the UI; the last successful data is
  retained when a refresh fails.

### Pillar D — Hardware sensor integration

Two sensors are integrated:

1. **GPS / fused location** — `EnvironmentScreen` requests location permission,
   reads one current location via `FusedLocationProviderClient`, then sends its
   latitude/longitude to the air-quality API. If permission is denied or no fix
   is available within 4 seconds, it falls back to Kuala Lumpur (3.1390,
   101.6869) so the API demo still works.
2. **Accelerometer** — `MovementScreen` registers a `SensorEventListener` with
   `SensorManager`, displays live X/Y/Z and total acceleration, counts motion
   peaks above 12.5 m/s², and can add a 10-minute “Sensor stretch” workout to
   Room (proving the sensor → ViewModel → Room → Today/History path).

No permission is required for the accelerometer. Location permission is requested
at runtime and can also be changed in Android Settings.

---

## 3. Architecture flow

```text
                     ┌──────────────────────────────┐
                     │        MainActivity          │
                     │  HuaweiHealthTheme { ... }   │
                     └──────────────┬───────────────┘
                                    │ viewModel(factory)
                                    ▼
  ┌───────────────┐      ┌─────────────────────────┐      ┌──────────────────┐
  │  Compose UI   │─────▶│     HealthViewModel     │─────▶│  Room repository │
  │ 9 screens +   │◀─────│ uiState, airQuality,    │◀─────│  HealthDatabase  │
  │ Navigation    │      │ communityPosts, actions  │      └──────────────────┘
  └───────────────┘      └───────┬─────────┬───────┘
                                 │         │
                    ┌────────────▼──┐  ┌───▼─────────────────┐
                    │ AirQualityApi │  │ CloudRepository     │
                    │ Retrofit      │  │ Firestore (optional)│
                    │ Open-Meteo    │  │ + local fallback    │
                    └───────────────┘  └─────────────────────┘
                                 ▲
                    GPS sensor ──┘   Accelerometer ──▶ MovementScreen
```

One `HealthViewModel` instance is created in `MainActivity` and passed to the
`NavHost`. Room is the source of truth for check-ins/profile; API and community
data are additional observable state in the same ViewModel.

---

## 4. Build and run

Environment used: Android Studio Ladybug+, JDK 17, Gradle 8.7, AGP 8.5.2,
Kotlin 1.9.24, compileSdk 34.

1. Open `A206211_LIUYULIN_NORIZAL_Project2` in Android Studio.
2. Let Gradle sync; select an Android 8.0+ emulator/device.
3. Run the `app` configuration.
4. Optional command line:

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

- Unit tests: **11 passed** in `HealthViewModelTest` (add/delete/goal/name,
  repository writes, PM2.5→AQI conversion).
- Live API can be checked from any browser:
  <https://air-quality-api.open-meteo.com/v1/air-quality?latitude=3.139&longitude=101.6869&current=pm2_5,pm10,ozone&timezone=auto>

### Firebase setup (one-time, for live cloud demo)

1. Create a Firebase project and Android app with package
   `com.huaweihealth.app`.
2. Download `google-services.json` into `app/`.
3. Create Firestore and paste `firestore.rules` (demo rules).
4. Rebuild and open **Today → Community & cloud**; status changes to
   **Live from Firestore**.

Full steps: [FIREBASE_SETUP.md](FIREBASE_SETUP.md).

---

## 5. Video Stimulated Recall script (max 3 min)

[VSR_SCRIPT_Project2.md](VSR_SCRIPT_Project2.md) and
[A206211_LIUYULIN_NORIZAL_Project2_VSR_Script.docx](A206211_LIUYULIN_NORIZAL_Project2_VSR_Script.docx)
contain the timed script and demo checklist. The required five items are covered:

- SDG problem recap
- 9-screen navigation demo
- Sensor + live API demo
- Room persistence + Firestore cloud demo
- Retrofit interface / sensor / Room / Firestore code explanation

---

## 6. Project naming & submission

- Project folder / GitHub repo / e-Portfolio title:
  **`A206211_LIUYULIN_NORIZAL_Project2`**
- Submit through UKMFolio: Lab Assignment Type **Project 2**, SDG **3**, App Name
  **Huawei Health**, and the **e-Portfolio link** in the VSR field.
- Upload the VSR to YouTube as **Unlisted** and embed it in the e-Portfolio
  together with Lab 1–5 and Project 1 videos.
- Due: **27 December 2026, 11:59 PM** (late penalty: 1 mark/day).

## 7. References & acknowledgements

- Open-Meteo Air Quality API — <https://open-meteo.com/en/docs/air-quality-api>
- Android Room Persistence Library — <https://developer.android.com/training/data-storage/room>
- Retrofit — <https://square.github.io/retrofit/>
- Firebase Firestore — <https://firebase.google.com/docs/firestore>
- Android sensors overview — <https://developer.android.com/develop/sensors-and-location/sensors/sensors_overview>
- Room implementation was continued from Lab 5 and adapted to this project.
