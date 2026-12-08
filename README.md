# Alarm Hostage – Native Android App

**Tagline:** Snooze, and your pre-approved selfie is ready for the group chat.

A Kotlin + Jetpack Compose Android prototype. Users create an alarm, choose a photo they have explicitly approved for sharing, and receive a high-priority alarm notification with Snooze and Share Selfie actions.

## Important consent and platform limitation
The app does NOT silently publish photos or send messages to a group. Android and messaging platforms require the user to choose a destination and confirm sharing. The Share Selfie action opens Android's Sharesheet; the user chooses a supported app/group and taps Send. This avoids accidental or unauthorised disclosure. Only choose a photo you are comfortable sharing, and use the app with friends who have agreed to the joke.

## Features in this prototype
- Create alarms with a time and label.
- Select a pre-approved selfie from device storage.
- Persist alarms locally with Room.
- Schedule alarm notifications using Android AlarmManager.
- Snooze for five minutes.
- Open Android Sharesheet with the selected image and a caption.
- Restore alarms after device reboot (where Android permits).
- Blue-and-white Jetpack Compose interface.

## Requirements
- Android Studio, JDK 17, Android SDK 35.
- Android 8.0 (API 26) or later.
- On Android 13+, allow notification permission.
- On Android 12+, allow exact alarms in system settings if you need more precise alarm timing. If exact-alarm access is not granted, the app uses a less precise fallback.

## Run
1. Extract the ZIP.
2. Open the `AlarmHostage` folder in Android Studio.
3. Wait for Gradle sync.
4. Run on a physical Android phone or emulator.
5. Tap `+`, choose alarm time, label and selfie, then save.
6. Wait for the alarm or set it a few minutes ahead.
7. Tap Snooze 5 min to reschedule, or Share selfie to open Android Sharesheet.

## Project structure
```text
AlarmHostage/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/example/alarmhostage/
│           ├── MainActivity.kt
│           ├── AlarmScheduling.kt
│           ├── AlarmReceiver.kt
│           ├── SnoozeReceiver.kt
│           ├── ShareSelfieActivity.kt
│           ├── BootReceiver.kt
│           └── data/
│               ├── Alarm.kt
│               ├── AlarmDao.kt
│               └── AlarmDatabase.kt
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## Current prototype limitations / next work
- Alarm list currently supports creation and display. Add cancellation in `AlarmViewModel.remove` before production use.
- Daily repeat controls, days-of-week selection, editing, alarm sound/vibration, full-screen ringing UI and persistent delivery status are recommended improvements.
- Android battery optimisation and OEM background restrictions may delay alarms. Test on target phones.
- The app uses the Storage Access Framework document picker and requests persistable read access to the selected image. Test URI access on target Android versions.
- No automatic WhatsApp/Instagram/group posting API is implemented. Sharing is always user-confirmed.

## Team contribution idea
1. Compose UI, alarm creation and design.
2. Room entities, DAO and persistence.
3. AlarmManager, receiver and snooze behaviour.
4. Photo picker, Sharesheet, QA, GitHub and presentation.

## GitHub commands
```bash
git init
git add .
git commit -m "Initial Alarm Hostage Android app"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
git push -u origin main
```
Replace the remote URL with your repository's real URL.
