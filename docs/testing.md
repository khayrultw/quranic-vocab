# Testing

Run local verification from the repository root:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

Unit tests cover deterministic scheduling, goals and data transformation.
Instrumented tests cover Room persistence and Android application context
behavior. Run instrumented tests with an emulator or connected device:

```bash
./gradlew :app:connectedDebugAndroidTest
```

Before release, manually verify:

- Learning and practice in a fresh install
- Relaunch and rotation preserve progress
- Review due dates and retry behavior
- Tablet and large-font layouts
- Release APK installation and startup
- Bundled vocabulary source, rights and meaning accuracy
