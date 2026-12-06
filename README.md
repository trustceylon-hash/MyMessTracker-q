# My Mess Tracker - Android project

Meal rate: 5.80 QAR each for breakfast, lunch, and dinner.

## Build an APK using only your phone (GitHub Actions)

1. Create/sign in to a GitHub account in your phone browser.
2. Create a new repository (for example, `my-mess-tracker`).
3. Upload the contents of this ZIP into the repository. Make sure the `.github/workflows/build-apk.yml` file is included.
4. Open the repository's **Actions** tab.
5. Select **Build My Mess Tracker APK**, then tap **Run workflow**.
6. Wait for the workflow to finish successfully.
7. Open that completed run, scroll to **Artifacts**, and download **My-Mess-Tracker-APK**.
8. Extract the downloaded artifact ZIP and tap `app-debug.apk` to install it. Android may ask you to allow installs from your browser or file manager. Only enable this for the app/file you intentionally downloaded.

This workflow builds a debug APK. It is suitable for personal installation, but it is not a Play Store release. Meal entries are stored locally on the phone.
