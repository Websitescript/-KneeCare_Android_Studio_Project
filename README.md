# KneeCare (new app)

A knee-rehabilitation tracker, built from scratch (package `com.kneecare.rehab`).

- Home: progress ring, pain, swelling, Morning/Evening session, 30-day chart
- Exercises: 15 exercises with illustrations, instructions, targets and tips
- Daily Tracker: date picker, checklist, pain (0-10), swelling, notes, Save Session
- Progress: 7 days / 30 days / all time, streaks, completion and pain trends
- More: history, reminders (morning/evening), theme, export, privacy
- Light, dark or system theme. Data stays on the phone.

## Build with GitHub Actions
1. Upload the contents of this ZIP to the root of a GitHub repository (keep `.github` and `keystore`).
2. Push to `main`, open Actions > Build KneeCare APK, download the `KneeCare-apk` artifact.
3. Install `app-debug.apk`. Later builds install over it as updates.

It uses a new package id, so it installs alongside the earlier KneeCare builds. Uninstall the old ones if you don't need them.
