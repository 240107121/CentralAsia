# CENTRAL ASIA

> Making travel and business in Central Asia simple

Central Asia is an Android app that connects Chinese travellers and companies with trusted local services in Central Asia. Phase 1 focuses on Almaty and Astana in Kazakhstan and offers four service lines:

| Service | What it covers |
|---|---|
| Translation | Business escort, conferences, negotiations, exhibitions, daily life and travel interpreting (Chinese / Russian / Kazakh) |
| Fleet | Airport transfers, business reception, private car, charter, city rides, intercity inquiries |
| Properties | Premium apartments, rentals, commercial property, property advice, on-site viewings |
| Local Services | Daily life advice, business trips, local business connections, travel advice |

> ⚠️ Phase 1 uses **demo data**: translators, vehicles and properties are marked "example", prices are for reference only, and no real reviews are invented.

## Team

| Member | Contribution |
|---|---|
| 240107121 | Everything: architecture, UI, navigation, networking, local storage, WorkManager background tasks |

## AI assistance

This project was built with the help of Claude Code (AI assistant).

## Main features

- **Home**: brand header, city switcher, search, entries for the four services, live weather and exchange rate, recommendations per service, popular cities, local services, customer service
- **Services**: one card per service line, each opening its own listing
- **Listing**: keyword search, city filter, type filter, sorting (the sort order is remembered)
- **Details**: large photo, service info, price, favorite button, booking / inquiry entry
- **Booking & inquiry**: service type, city, date, time, location, requirements and contact, with form validation; submitting creates a record
- **My Bookings / My Inquiries**: view, edit, cancel and delete records
- **Favorites**: save from any listing or details page, grouped by service line
- **Login**: clean white page, nickname login, accept Terms of Service and Privacy Policy
- **Background Tasks** (Profile → Background Tasks): WorkManager syncs weather and exchange rate every 6 hours (Home shows the cache when offline) and checks today's and tomorrow's bookings every day at 9:00 to send notifications; both can be started manually with "Sync now" / "Check now"
- **Central Asia at a Glance**: country info and population from the World Bank API, flags loaded with Coil

## Technologies

- Kotlin + Jetpack Compose + Material 3
- MVVM (ViewModel + StateFlow)
- Navigation Compose (4 bottom tabs + secondary screens, route arguments)
- Retrofit + Gson + OkHttp + Kotlin Coroutines (Requirement 8)
- Coil (network images)
- Room (CRUD for favorites and booking records) + DataStore (city, sort order, nickname, reminder switch, offline cache) (Requirement 9)
- WorkManager (CoroutineWorker, periodic work, network constraint, retry back-off, notifications) (Requirement 10)

## Project structure

```
app/src/main/java/com/centralasia/app/
├── CentralAsiaApp.kt          Application: creates AppContainer, configures Coil, registers background work
├── AppContainer.kt            Manual dependency injection: database, DataStore, Retrofit, repositories
├── MainActivity.kt
├── data/
│   ├── model/                 Domain models: ServiceItem, City, ServiceCategory, TravelInfo, Country…
│   ├── mock/MockData.kt       Phase 1 demo data
│   ├── local/                 Room: entities, DAOs, AppDatabase
│   ├── prefs/                 DataStore: UserPreferencesRepository, BackgroundSyncStore (background sync results)
│   ├── remote/                Retrofit interfaces, DTOs, NetworkModule
│   └── repository/            ServiceRepository, BookingRepository, TravelInfoRepository
├── work/                      WorkManager: two workers, BackgroundWorkScheduler, Notifications
└── ui/
    ├── theme/                 Design tokens: colors, typography, spacing, corner radius, image ratios
    ├── components/            Reusable components: buttons, cards, inputs, state views, logo…
    ├── navigation/Routes.kt   All routes and arguments
    ├── common/                UiState, formatters
    ├── screens/               Every screen = Screen + ViewModel
    ├── AppViewModelProvider.kt
    └── CentralAsiaRoot.kt     Bottom navigation + NavHost
```

## Requirement 8: REST API (Retrofit)

| API | Purpose | Screen |
|---|---|---|
| Open-Meteo `api.open-meteo.com/v1/forecast` | Live weather for the current city | Home, "Live Travel Info" |
| ExchangeRate-API `open.er-api.com/v6/latest/CNY` | CNY → KZT exchange rate | Home, "Live Travel Info" |
| World Bank `api.worldbank.org/v2/country/...` | Country info and population for the five Central Asian countries | Central Asia at a Glance |

Data flow:

```
Retrofit interface (data/remote/Apis.kt)
   ↓ suspend functions, run in coroutines
TravelInfoRepository        maps DTOs to domain models; two requests run in parallel with async
   ↓
HomeViewModel / CountriesViewModel
   ↓ StateFlow<UiState<T>>   Loading / Success / Error / Empty
Compose screens             collectAsStateWithLifecycle(), one UI per state; Error has a "Retry" button
```

**Demo of loading and errors**: turn on airplane mode and open "Central Asia at a Glance" to see the error state; turn it off and tap "Retry" to recover. Typing a country name that doesn't exist in the search box shows the Empty state.

## Requirement 9: Local storage (Room + DataStore)

| Storage | Content | CRUD |
|---|---|---|
| Room `favorites` table | Saved services | Create (save), Read (Favorites tab), Delete (remove) |
| Room `bookings` table | Booking / inquiry records | Create (submit form), Read (My Bookings), Update (edit, cancel), Delete |
| DataStore | Current city, sort order, nickname, reminder switch | Kept after the app is closed and reopened |

DAOs return `Flow`; ViewModels turn them into `StateFlow` with `stateIn`, so the UI refreshes automatically whenever the database changes.

## Requirement 10: WorkManager background tasks

Entry: **Profile → Background Tasks**. The screen shows the live `WorkInfo` state of each task (queued / running / completed / failed / waiting to retry) and its next run time.

| Worker | Type | Constraints & policy | What it does |
|---|---|---|---|
| `TravelInfoSyncWorker` | `PeriodicWorkRequest`, every 6 hours | Network required; exponential back-off, up to 3 retries | Downloads weather and the CNY→KZT rate for the current city and saves them in DataStore. When offline, Home shows this cache labelled "Offline cache" |
| `BookingReminderWorker` | `PeriodicWorkRequest`, daily at 9:00 | Can be switched on/off on the screen (stored in DataStore) | Queries Room for active bookings today and tomorrow and posts one notification each; tapping it opens the app |

- Both workers extend `CoroutineWorker`; `doWork()` is a `suspend` function that calls the repositories' suspend functions (Retrofit / Room / DataStore) directly — no callbacks, no manual threads
- All tasks are registered with `enqueueUniqueWork` / `enqueueUniquePeriodicWork`, so launching the app again never creates duplicates
- `BackgroundWorkScheduler` is the only class that talks to WorkManager; `BackgroundTasksViewModel` merges task states and DataStore results into one `StateFlow` with `getWorkInfosForUniqueWorkFlow` + `combine`
- On Android 13+ the app asks for the `POST_NOTIFICATIONS` permission at runtime

**Defense demo steps**

1. Profile → Background Tasks → tap "Sync now": the status goes from "Running…" to "Completed", and "Last sync" shows the time and cached data
2. Turn on airplane mode and go back to Home: the weather card shows "Offline cache" and the sync time
3. Submit a booking for tomorrow → Background Tasks → tap "Check now": a booking reminder appears in the notification shade
4. `adb shell dumpsys jobscheduler | grep centralasia` lists the periodic jobs queued in the system

## Requirement 11: Final integration

| Requirement | Where |
|---|---|
| MVVM | Every screen = Composable Screen + ViewModel (`StateFlow`); data only comes from repositories |
| Navigation | `ui/navigation/Routes.kt` + `CentralAsiaRoot.kt`: 4 bottom tabs + 9 secondary screens, route arguments |
| API | Open-Meteo, ExchangeRate-API, World Bank (Requirement 8) |
| Room | CRUD for favorites and booking / inquiry records (Requirement 9); also read by the reminder worker |
| DataStore | City, sort order, nickname, reminder switch, offline weather cache |
| Advanced feature | WorkManager (Requirement 10) |

## Screenshots

Screenshots are in `docs/screenshots/`.

| Home | Listing | Details | Booking form |
|---|---|---|---|
| ![Home](docs/screenshots/home.png) | ![Listing](docs/screenshots/listing.png) | ![Details](docs/screenshots/detail.png) | ![Booking](docs/screenshots/booking.png) |

| My Bookings | Central Asia at a Glance | Profile | Background Tasks |
|---|---|---|---|
| ![My Bookings](docs/screenshots/records.png) | ![Countries](docs/screenshots/countries.png) | ![Profile](docs/screenshots/profile.png) | ![Background Tasks](docs/screenshots/background_tasks.png) |

## Design system

- White background; brand red `#C8102E` is used only as an accent, text is black and dark grey
- Consistent spacing (4dp grid, 20dp page margin), corner radius (8 / 12 / 16dp) and image ratios (16:9, 4:3, 2:1)
- Material Outlined icons throughout; cards have a soft shadow and a thin border
- All design tokens live in `ui/theme/`, so one change applies everywhere

## Languages

The app UI is in English. `res/values-en`, `values-ru` and `values-kk` are prepared for English, Russian and Kazakh resources, and `locales_config.xml` declares them. Moving the UI text into `strings.xml` will allow switching languages later.

## Running

1. Open this folder in Android Studio (Ladybug or newer)
2. Wait for the Gradle sync to finish
3. Choose an emulator or device (Android 8.0 / API 26 or higher) and click Run

## Image credits

- Vehicle, property and service photos: Unsplash (layout demo only)
- City photos: Wikimedia Commons
- Flags: flagcdn.com
