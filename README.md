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

## Architecture

### Packages shaped as future modules

The app is a **single Gradle module**, but its packages are organized around the modules it could be split into as it grows. Each package has a single responsibility and defined dependency boundaries, making future extraction mostly a matter of moving files.

| Package (future module) | Responsibility                                        | May depend on                                 |
|-------------------------|-------------------------------------------------------|-----------------------------------------------|
| `app`                   | Application, activity, navigation, splash, DI wiring  | everything                                    |
| `feature.library`       | Songs (search and recently played) and Album screens  | `core.domain`, `core.playback`, `core.design` |
| `feature.player`        | Player screen                                         | `core.domain`, `core.playback`, `core.design` |
| `core.domain`           | Models, repository contracts, use cases (pure Kotlin) | nothing                                       |
| `core.data`             | Repository implementations, network and database      | `core.domain`                                 |
| `core.playback`         | Playback engine and background service                | nothing                                       |
| `core.design`           | Theme and shared UI components                        | nothing                                       |

Features never depend on `core.data` or on each other; navigation between features goes through `app`.

Separate Gradle modules weren't introduced because, at this size, they would add configuration and boilerplate without meaningful benefits in build time or team ownership. The trade-off is that `internal` visibility cannot enforce package boundaries within a single module, so they're maintained by convention. DI bindings also live in app; with separate modules, each would expose its own DI component for `app` to assemble.

### Domain layer

The domain is pure Kotlin, with one exception: `androidx.paging:paging-common`. It has no Android dependencies, and exposing `PagingData` through repository contracts lets the UI use Paging's built-in loading, prefetching and load states without reimplementing pagination.

Errors are modeled as a sealed `DataError` (`Network`, `Server`, `Unknown`) that **extends `Exception`**. This allows the same type to work with both `Result.failure` and Paging's `LoadState.Error`, giving higher layers one exhaustive `when` to handle errors from either paged lists or single requests.

Most use cases currently delegate to a repository. They keep ViewModels dependent on application actions rather than repository contracts, while providing a natural place for business rules as the app grows.

### Database as the source of truth

Cached data is exposed through a `Flow` backed by Room, with a separate suspend function to trigger network refreshes. The database is the **single source of truth**: the UI observes local data, and network responses update the database.

This keeps cached content available offline and separates refresh failures from data observation. A failed refresh returns a Result, while existing data remains available. For albums, the flow emits `null` while the album isn't cached. This lets the screen tell "not cached" apart from "not read yet", so it never flashes an error before the cached album arrives.

## Data layer

### Replaceable network layer

The API is accessed only through a remote data source interface, with Retrofit confined to its implementation. The DTOs it returns are plain serializable classes, not tied to Retrofit, so switching the HTTP client (e.g. to Ktor) only means writing a new data source implementation and changing its DI binding. To support this, the repository is the one that maps DTOs to domain models: data sources don't depend on the domain, and no intermediate models are needed between layers.

### Network errors

Network failures are converted into `DataError` inside the remote data source, so repositories never deal with exceptions from a specific HTTP client.

### Emulated pagination offset

The iTunes API **ignores the `offset` parameter** and always returns results from the start. To still page through results, the remote data source requests `offset + limit` results and drops the first `offset`, so the rest of the app pages normally. The trade-offs are that each page re-downloads the previous ones, and that a search is limited to the API's maximum of **200 results**.

### Local cache

Each song is stored once and referenced by search results, albums and recently played. Songs are saved with an upsert that updates existing rows in place, so refreshing a search never removes a song from recently played or from a cached album. The cache is bounded: only the 20 most recently used searches and the 30 most recently played songs are kept, and songs no longer referenced by any of them are deleted.

DAOs are split by feature (search, album, recently played). The ones that save songs extend the song DAO to reuse its song operations, so each keeps its writes in a single transaction without the data source coordinating transactions across DAOs.

### Search pagination

Search results are paged with Paging's `RemoteMediator`: the UI pages through the cached results while the mediator loads pages from the network into the database. Every search shows its cached results immediately and refreshes them in the background, so results are available offline and still stay up to date. Queries are cached case-insensitively, since the API ignores case. The next page's offset is based on the size of the API response before non-song results are filtered out, so it stays aligned with the API's position.

### Raw artwork URL

The raw artwork URL is stored as received. When mapped to the domain, it becomes a URL template with size placeholders, so the size is only chosen where the artwork is displayed. Sizes can change without a database migration, and only the data layer knows how the API encodes sizes in its URLs.

## Playback

### Background playback

Playback runs in a `MediaSessionService`, not in a ViewModel, so it keeps playing when the app goes to the background and gets the system media notification, lock-screen and headset controls from the media session. The app talks to the service through a `MediaController`, hidden behind a `PlaybackController` interface.

Removing the app from Recents stops playback and clears the queue. Media3's default behavior is to keep playback running even after the app is dismissed, but this implementation treats dismissal as an explicit request to stop listening.

### PlaybackItem model
The `PlaybackItem` model is the mid-model used to separate feature modules from the `core.playback` module. Features map songs to playback items, so they never depend on Media3, and playback doesn't depend on the domain. To show the current song, features look it up by its ID, keeping the database as the single source of truth for song data.

### Recently played

Recent songs are recorded by an app-wide recorder that watches the current item in playback. This way a song is recorded however it became current: a tap, the notification controls, or the queue moving on by itself. It's recorded as soon as it becomes current. Recording errors are not propagated and don't stop later songs from being recorded.

### Replaceable player engine

The service doesn't build ExoPlayer itself: it asks a `PlayerFactory` for a Media3 `Player`, so ExoPlayer-specific setup (caching, audio focus, pausing when headphones are unplugged) stays in one class. Since it's a factory, each time the service is created it gets a new player, and releases it when destroyed, making service to own the player's lifecycle.

### Offline previews

Played previews are kept in a 100 MB disk cache that evicts the least recently used ones, so songs played before keep working offline. A preview that isn't cached fails while offline and is emitted as a one-off error event.

### Progress

The playback position is exposed as a separate flow from the playback state. It ticks only while playing, so screens that only need the current song aren't updated several times per second. iTunes only provides 30-second previews, so every track is 30 seconds long.

## Home

### Search state and results

The screen state holds whether search is open, whether results are displayed, and the recently played songs. Search results use a separate `PagingData` flow, allowing the UI to consume them directly through `LazyPagingItems` without copying paginated data into the screen state.

The ViewModel controls when search results replace recently played songs. When the query is empty, the flow emits an empty `PagingData`, preventing results from a previous query from briefly appearing.

### Search behavior

Searches are triggered after typing pauses for 300 ms, avoiding a request on every keystroke. Clearing the query takes effect immediately, restoring recently played songs without waiting for the debounce. The query and search visibility are stored in `SavedStateHandle`, so they survive process death.

Selecting a song starts playback and opens the Player.

### Offline and error handling

Cached results remain visible when a refresh fails. The UI shows a snackbar for refresh errors, with an offline message or a Retry action depending on the error. If no cached results are available, it shows a full-screen error with a Retry action. Errors loading the next page appear as a retry row at the end of the list.

A small mapper translates Paging load states into these UI states, keeping the logic out of composables and making it easier to unit test. Since the design doesn't include these states, they're built using the existing design tokens.

## Album

### Offline-first album

The screen displays the cached album immediately and refreshes it from the network when opened. If the refresh fails, a full-screen error is shown only when no cached album is available. Otherwise, the cached album stays visible and a snackbar explains why it couldn't be updated.

The refresh notice is stored in the screen state rather than sent as a one-off event. This handles failures that happen before the cached album is loaded. The screen clears the notice after displaying it.

The album ID is passed from the route to the ViewModel through Hilt assisted injection, rather than being stored as a string in `SavedStateHandle`.

### Playing from an album

Selecting a track queues the entire album starting from that track, so playback continues through the album. On Home, selecting a song plays only that song, since search results and recently played songs don't form a meaningful queue.

## Player

### Current song

Playback exposes only the current song ID. The screen uses it to look up the song in the database, which also provides the album for the "View album" action. The song is already cached because playback starts from search results, an album, or recently played songs.

### Progress and seeking

Playback progress is exposed separately from the screen state and collected only by the seek bar. This prevents frequent position updates from recomposing the entire screen.

While dragging, the displayed time follows the seek bar position, but playback seeks only when the user releases it. This avoids sending a seek request for every movement and prevents playback updates from pulling the handle away from the user's finger.

### Playback errors and empty state

Playback errors are sent as one-off snackbar events with a Retry action. An error could be missed if it occurs before the screen starts listening, but this is unlikely because a song that starts playing is either online or cached.

If Android restores the Player screen after process death without restoring a playback queue, the screen shows a "Nothing is playing" message instead of an empty player.

## Navigation

### Navigation ownership

Navigation uses Navigation 3. Each feature exposes its screens as entries that receive plain navigation callbacks. The `app` package owns the back stack and connects callbacks to routes, keeping features independent while allowing navigation between them. The back stack is saved across configuration changes and process death.

### Splash in two stages (gradient trade-off)

Android 12+ system splash screens only support a solid background and an icon, so they can't reproduce the design's gradient. Rather than introducing a separate splash Activity, the system splash uses the gradient's center color and the same icon size and position as the Compose splash that follows. The Compose screen then fades in the gradient, making the transition look like a single splash. No artificial delay is added, and the splash is removed from the back stack so pressing Back from Home exits the app.

## Design system

### Design tokens copied from Figma

Colors, typography and spacing are defined as design tokens in MusicPlayerTheme, following the names used in Figma. Material 3 provides the underlying components, while custom tokens and vector drawables keep their appearance aligned with the design.

The Figma design uses Articulat CF. Figtree was chosen as a free alternative with similar proportions, avoiding the need for a separate app font license.

## Accessibility

### Screen reader support

The seek bar announces the position as time, such as "0:09 of 0:30", instead of a percentage. The time labels below it are hidden from screen readers to avoid repeating the same information.

Buttons that switch between modes keep a fixed label and announce their current state separately. For example, the repeat button reads "Repeat, off". The play button follows the same approach while buffering, reading "Play, loading".

Screen titles, song titles and album titles are marked as headings, allowing screen reader users to navigate between sections. Song rows announce "double-tap to play" instead of the generic "activate", and full-screen messages are announced when they replace the content.

### Touch targets and font scaling

Buttons have a minimum 48dp touch target, even when the visible design is smaller, such as the More button in song rows. The surrounding spacing is adjusted to accommodate the larger target without changing the overall layout.

The bottom sheet grabber is the exception. Material makes it a dismiss button, so it needs a screen reader label, but its visible height stays at the design's 14dp. Compose expands the touch target of small clickable elements to 48dp, so the accessibility tests exclude only this specific result rather than changing the design.

Headers use a minimum height rather than a fixed one, allowing them to grow with larger system font sizes instead of clipping their titles.

## Testing

### Database tests

Most database behavior lives in SQL, including ordering, duplicate handling, cache limits and cleanup. These are tested with instrumented tests against a real in-memory Room database, since mocking DAOs wouldn't execute the SQL.

These tests use camelCase method names instead of the backtick names used in unit tests. They're compiled for the app's minSdk (26), and Android only supports spaces in method names from API 30.

### UI tests

UI tests render each screen with a fixed state and verify what it displays and which actions it sends, without involving its ViewModel. Since ViewModels are already covered by unit tests, UI tests focus on behavior specific to the UI, such as snackbars, bottom sheets and retrying failed Paging requests.

The trade-off is that the integration between screens, ViewModels and navigation isn't tested end to end. Doing so would require Hilt test components and fake network and playback layers.

### Accessibility checks

UI tests also run Google's Accessibility Test Framework on every interaction, catching issues such as missing labels and undersized touch targets without requiring individual assertions for each one.

## How to run

### Requirements

- Android Studio with support for Android Gradle Plugin 9.2
- JDK 17 or newer (the JDK bundled with Android Studio works)
- Android SDK platform 37
- A device or emulator running Android 8.0 (API 26) or newer

No API key is needed, since the iTunes Search API is public.

### Run the app

Open the project in Android Studio and run the `app` configuration, or install it from the command line:

```
./gradlew installDebug
```

### Run the tests

```
./gradlew testDebugUnitTest          # Unit tests
./gradlew connectedDebugAndroidTest  # Database and UI tests, on a connected device or emulator
```

When the instrumented tests finish, Gradle uninstalls the app from the device, which also clears its cached songs.
