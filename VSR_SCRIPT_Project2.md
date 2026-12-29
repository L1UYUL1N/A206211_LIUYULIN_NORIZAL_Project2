# Huawei Health — Project 2 VSR Script (Maximum 3 Minutes)

**Student:** LIUYULIN · **Matric:** A206211 · **Instructor:** NORIZAL  
**SDG:** SDG 3 — Good Health and Well-being (Malaysia)  
**App:** Huawei Health  
**Target recording length:** 2:45–3:00

---

## 0:00–0:25 — SDG problem recap

> “Good morning. This is Huawei Health, my Project Two continuation of SDG 3,
> Good Health and Well-being in Malaysia. Many university students are inactive
> and sleep poorly, and health apps often track only one habit. Huawei Health
> brings movement, sleep, food and weight into one simple daily picture.”

**On screen:** Today dashboard; top wordmark **HUAWEI HEALTH** is visible.

---

## 0:25–0:50 — What changed in Project 2

> “Project Two upgrades the app with four technical pillars: Room for local
> persistence, Firebase Firestore for community data and backup, a Retrofit REST
> API for live air quality, and hardware sensors. The app now has nine screens:
> five bottom tabs, a detail screen, Environment, Movement sensor and Community.”

**On screen:** slowly point to the five bottom tabs (Today, History, Add,
Insights, Profile) and the **Live Tools · Project 2** card.

---

## 0:50–1:30 — Expanded navigation demo

> “Here is the expanded flow. Today is the dashboard, History lists every
> check-in, Add is the form, Insights shows the weekly score and Profile stores
> my goals. Opening a record shows Detail. From Today I can also open the three
> new Project Two screens.”

**Actions:**

1. **History** → tap a record → **Detail** → Back.
2. **Add** → show the four check-in types → Back.
3. **Insights** → show the weekly chart.
4. **Profile** → show name `LIUYULIN`, matric `A206211`, instructor `NORIZAL`.

---

## 1:30–2:00 — Sensor + live API demo

> “On the Environment screen, the app reads the live Open-Meteo Air Quality API
> through Retrofit and shows PM2.5, PM10, NO2, ozone and an estimated AQI. The
> location comes from the GPS sensor; if permission is denied, it falls back to
> Kuala Lumpur. On the Movement sensor screen, the accelerometer gives live X,
> Y and Z values and counts motion peaks.”

**Actions:**

1. Today → **Environment**; tap Refresh; point to PM2.5, AQI and pollutant grid.
2. Back → Today → **Movement sensor** → **Start sensor**; move the phone and
   point to changing X/Y/Z values and motion peaks.

---

## 2:00–2:30 — Persistence + cloud demo

> “A check-in is saved in Room. If I log a stretch from the sensor screen, the
> activity total changes on Today and survives an app restart. The Community
> screen sends a wellness pledge to Firebase Firestore and can back up all
> Room check-ins under the user's device.”

**Actions:**

1. On Movement sensor, tap **Log a 10-min stretch** → Back; show Today’s
   activity total and History entry.
2. Today → scroll to **Community & cloud** → show the community board.
3. If `google-services.json` is configured, share a pledge and show the status
   **“Live from Firestore”**. If not configured, explain that the screen is in
   **local demo mode** and the same code activates Firestore automatically once
   the file is added.

---

## 2:30–3:00 — Code explanation

> “In code, `AirQualityApi` is the Retrofit interface; `AirQualityApiClient`
> sets the Open-Meteo base URL. `EnvironmentScreen` calls the API and
> `HealthViewModel.refreshAirQuality` stores the result in `airQuality` state.
> `MovementScreen` registers a `SensorEventListener` with `SensorManager` for
> the accelerometer. `HealthDatabase` and `HealthEntryDao` are the Room layer,
> while `FirestoreCloudRepository` implements community posts and cloud backup.”

**Show these files briefly:**

- `data/AirQuality.kt` — `@GET("v1/air-quality")` interface.
- `data/CloudRepository.kt` — Firestore collections and backup.
- `data/local/HealthDatabase.kt` — Room database.
- `ui/screens/MovementScreen.kt` — accelerometer listener.
- `viewmodel/HealthViewModel.kt` — `uiState`, `airQuality`, `communityPosts`.

> “That is Huawei Health: nine screens, one ViewModel, Room, Retrofit, Firestore
> and two sensors, all serving SDG 3. Thank you.”

---

## Demo checklist

- [ ] App installed; Today shows **HUAWEI HEALTH**.
- [ ] Location permission granted (or explain Kuala Lumpur fallback).
- [ ] Environment refresh works with internet.
- [ ] Movement sensor started and values visible.
- [ ] Room entry persisted after force-stop/restart.
- [ ] Community screen opened; status explained.
- [ ] Android Studio open at `AirQuality.kt` and `MovementScreen.kt`.
