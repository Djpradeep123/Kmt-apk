# KMT WORKSPACE

Android Managed Work Profile helper for Android 8.0+.

## Build APK
This repository builds a debug APK automatically with GitHub Actions whenever code is pushed to `main`.

1. Open the **Actions** tab.
2. Open **Build KMT Workspace APK**.
3. Wait for the workflow to finish successfully.
4. Open the run and download the `KMT-WORKSPACE-debug-apk` artifact ZIP.
5. Extract it and install `app-debug.apk` on your Android phone.

## Features
- Guided launch into Android's official Work Profile provisioning screen.
- Detects whether KMT WORKSPACE is the Work Profile owner.
- Lists apps visible inside the managed profile.
- Pause/resume apps using Android DevicePolicyManager.
- Opens Android Work Profile settings.

## Important Android limitations
Android controls Work Profile provisioning and always requires its official system confirmation/setup screens. KMT cannot skip these security steps or create a second managed profile where Android/ColorOS does not allow one. Apps must be installed separately in the Work tab; KMT does not copy private app data or silently install APKs. Pause/resume controls work only after KMT has been provisioned as the profile owner and may be restricted by device policy.
