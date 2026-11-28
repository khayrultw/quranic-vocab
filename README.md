# Quranic Vocab

An offline-first Android app for learning Quranic vocabulary with flashcards,
spaced review and short meaning quizzes.

## Features

- Bundled, searchable vocabulary
- Persistent learned and due-review state
- Fixed spaced-review intervals
- Daily learn and practice targets
- Phone and tablet navigation layouts
- Offline-only progress storage

## Development

Open the project in Android Studio and use JDK 17.

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleDebug
```

See `docs/testing.md` for the full verification strategy.
