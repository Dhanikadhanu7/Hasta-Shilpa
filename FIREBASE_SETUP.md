# Firebase setup for Hasta-Shilpa

1. Create a project in the [Firebase Console](https://console.firebase.google.com/).
2. Add an Android app with package name `com.example.hastashilpa`.
3. Download the generated `google-services.json` and replace the placeholder file at `app/google-services.json`.
4. In Firebase Authentication, enable **Email/Password** sign-in.
5. Sync Gradle and run the app; new artisans can register from the in-app screen.

The bundled placeholder `google-services.json` allows the project to compile so teammates can open it immediately, but **authentication only works after you supply your real Firebase configuration**.

## Release APK

- Android Studio: **Build → Generate Signed Bundle / APK**, or from CLI:

```bash
./gradlew assembleRelease
```

Ensure signing configs are added for store uploads.
