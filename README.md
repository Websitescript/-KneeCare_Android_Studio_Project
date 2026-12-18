# KneeCare Android App

A native Android knee-rehabilitation tracker (v2.0), redesigned for Samsung One UI and realme UI.

- Dot-ring progress (one dot per exercise), tap-to-expand exercise cards
- Floating dark pill navigation: Today, Check-in, History
- Pain dot scale, swelling toggle, notes, 7-day chart, streak
- Light and dark themes follow the phone setting; edge-to-edge, gesture-nav friendly
- Auto-saves as you go; data stays on the device
- Same package id (`com.kneecare.tracker`) and same saved-data format as v1

## Build an APK with GitHub Actions

1. Create a repository and upload the contents of this ZIP to its root (include the `.github` and `keystore` folders).
2. Push to `main`. Open **Actions** > **Build KneeCare Android APK** > latest run.
3. Download the `KneeCare-debug-apk` artifact, extract it, install `app-debug.apk`.

Builds are signed with the fixed key in `keystore/debug.keystore`, so every new build installs over the previous one as an update.
(An APK built from the old v1 project used a different random key, so the first install may need the old app uninstalled.)

## Notes

Exercise targets shown in the app are general tracker prompts. Follow your physiotherapist's prescribed exercises, repetitions and progression. Stop and seek clinical advice if symptoms worsen.
