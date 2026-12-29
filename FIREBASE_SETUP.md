# Activate live Firebase Firestore (Project 2)

The app already contains the complete Firestore code:

- `app/src/main/java/com/huaweihealth/app/data/CloudRepository.kt`
- `app/src/main/java/com/huaweihealth/app/ui/screens/CommunityScreen.kt`
- `HealthViewModel.refreshCommunity()`, `shareCommunityPost()` and `backupToCloud()`

Until a Firebase project is attached, the Community screen shows a clearly
labelled **local demo board** so the rest of the app remains runnable offline.

## 1. Create the Firebase project

1. Open <https://console.firebase.google.com/> and create a project (free Spark
   plan is enough for this coursework).
2. Add an **Android app** with package name:

   ```text
   com.huaweihealth.app
   ```

3. Download `google-services.json` and place it at:

   ```text
   app/google-services.json
   ```

   The build script checks for this file automatically; once it exists, the
   Google Services plugin is applied and the `FirebaseApp` is initialised.

## 2. Create Firestore

1. In Firebase Console, open **Build → Firestore Database → Create database**.
2. Choose a region near Malaysia (for example `asia-southeast2`).
3. Start in **test mode** for the classroom demo (or use the rules below).
4. The app uses these collections:

   ```text
   community_posts/{postId}
   users/{androidId}
   users/{androidId}/entries/{entryId}
   ```

## 3. Firestore security rules

For a classroom demo, paste the rules from `firestore.rules` in this project.
They allow public community reads and writes and per-device backups without
authentication. **This is not production security** — a real deployment should
enable Firebase Auth and restrict writes to the authenticated owner.

## 4. Rebuild and test

```powershell
./gradlew :app:assembleDebug
```

Then open **Today → Community & cloud**:

- the status line changes from “Local demo mode” to **“Live from Firestore”**;
- **Share to community** writes to `community_posts`;
- **Back up my check-ins to Firestore** writes the current Room entries and
  profile under `users/{androidId}`.

If you do not add `google-services.json`, Room, Retrofit and both sensors still
work; only the cloud board remains in local demo mode.
