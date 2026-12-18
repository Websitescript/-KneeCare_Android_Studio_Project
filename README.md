# KneeCare Android App

A simple native Android knee-rehabilitation tracker.

## Build an APK with GitHub Actions

1. Create a new repository on GitHub.
2. Upload the contents of this project ZIP to the repository root (the `.github` folder must also be uploaded).
3. Commit and push to the `main` or `master` branch.
4. Open the repository's **Actions** tab.
5. Select **Build KneeCare Android APK** and open the latest successful run.
6. Under **Artifacts**, download `KneeCare-debug-apk`.
7. Extract the downloaded artifact ZIP. It contains `app-debug.apk`.
8. Transfer the APK to your Android phone and install it. You may need to allow installation from that file manager/browser.

You can also run the workflow manually using **Actions → Build KneeCare Android APK → Run workflow**.

## Build configuration

- Android Gradle Plugin: 8.7.3
- Gradle: 8.9 (installed by the workflow)
- Java: 17
- Minimum Android version: Android 6.0 (API 23)
- Output: `app/build/outputs/apk/debug/app-debug.apk`

This workflow creates a **debug APK** for personal testing, not a signed release for Google Play. For Play Store distribution, configure a release signing key using GitHub Secrets and add a release build/signing workflow.

## Notes

Exercise targets shown in the app are general tracker prompts. Follow your physiotherapist's prescribed exercises, repetitions and progression. Stop and seek clinical advice if symptoms worsen.
