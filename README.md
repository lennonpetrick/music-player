# Music Player

This README documents the engineering decisions behind the implementation, including architecture, technology choices, trade-offs, and other considerations that shaped the development.

## Tech stack

- **Language & build:** Kotlin, Coroutines & Flow, Gradle version catalog
- **UI:** Jetpack Compose, Material 3, Navigation 3, Core SplashScreen, Coil
- **Architecture:** MVVM with Unidirectional Data Flow, Hilt for dependency injection
- **Data:** Retrofit, OkHttp, kotlinx.serialization, Room, Paging 3
- **Playback:** Media3 (ExoPlayer + MediaSession)
- **Testing:** JUnit 6, MockK, Turbine, kotlinx-coroutines-test, Paging Testing, Compose UI Test

## Platform decisions

### Minimum SDK

The app targets **minSdk 26 (Android 8.0)**. It covers the vast majority of active devices while allowing the implementation to rely on API 26 features, including notification channels required for the background playback notification, without additional compatibility work on older Android versions.
