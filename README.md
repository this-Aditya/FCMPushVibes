# PushNReceiver

A minimal README for the PushNReceiver Android project.

## Overview
PushNReceiver is an Android application/module that demonstrates receiving push messages (notifications) and handling them within the app. This README provides quick setup and build instructions.

## Prerequisites
- Java JDK 11+ (or the version required by the project)
- Android SDK (command-line tools)
- Gradle (wrapper included in the project)
- adb (for installing/running on devices)

## Setup
1. Clone the repository:
   - git clone <repository-url>
2. Open the project in Android Studio or use the command line.

## Build
From the project root (where `gradlew` is located):

- Linux / macOS:
  ./gradlew assembleDebug
- Windows:
  gradlew.bat assembleDebug

Replace `assembleDebug` with `assembleRelease` if you want a release build and have signing configs set.

## Install & Run
- Install debug APK to a connected device:
  adb install -r app/build/outputs/apk/debug/app-debug.apk

- Launch the app (replace with your app's package):
  adb shell am start -n com.example.pushnreceiver/.MainActivity

## Testing Push Messages
- If using Firebase Cloud Messaging (FCM) or other push service, ensure server keys and configuration are set.
- Use Firebase console or server API to send test messages to a device token.
- Monitor logcat for receiver messages:
  adb logcat | grep -i push

## Configuration Notes
- Update package name and signing configs in `app/build.gradle` and `AndroidManifest.xml` as needed.
- Add any required permissions (INTERNET, RECEIVE_BOOT_COMPLETED, etc.) in the manifest.
- If integrating FCM, ensure `google-services.json` is placed under `app/`.

## Pushing changes
Add and push your local changes to the remote branch (example uses 'master'):

## Contributing
- Open issues or PRs describing changes.
- Keep changes small and focused; include relevant tests where applicable.

## License
Specify the project's license here (e.g., MIT, Apache-2.0) and add a LICENSE file to the repo.

