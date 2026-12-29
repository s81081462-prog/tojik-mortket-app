# Tojik morket — Keeper Android App

Offline-first Android application for **Tojik morket** shop/warehouse keepers, built with Kotlin, Jetpack Compose, **Material 3 Expressive**, Hilt, Room, Proto DataStore (Tink-encrypted JWT tokens), Retrofit/OkHttp, Coil 3, and Google's **Now in Android (NiA)** modular architecture.

## Module Architecture

```text
build-logic/convention   # Reusable Gradle convention plugins (tojik.*)
app/                     # MainActivity, SplashScreen gate, NavHost, Hilt setup
core/
  model/                 # Pure Kotlin domain models & typed AppError/AppResult
  common/                # Dispatchers, TajikistanPhoneValidator, formatters, IdempotencyKey
  datastore-proto/       # Protobuf schema (user_session.proto)
  datastore/             # Proto DataStore + Tink AES-256-GCM token encryption
  network/               # Retrofit API, AuthInterceptor, thread-safe TokenAuthenticator, demo/prod sources
  database/              # Room DB, ParcelEntity, ParcelDao
  data/                  # SSOT repositories & ConnectivityManagerNetworkMonitor
  media/                 # EXIF-aware JPEG compressor (< 5 MB, max 1080px width)
  designsystem/          # MaterialExpressiveTheme (dynamic/default M3 colors) & primitives
  ui/                    # ExpandableParcelCard, StorageCostBadge, DeliverConfirmationDialog, FullscreenPhotoDialog
  testing/               # Deterministic Fakes & TestFixtures
feature/
  auth/                  # Login screen (Phone + Password only; no public registration)
  home/                  # Active / Handed Over tabs, expandable cards, handover dialog, profile sheet, theme toggle
  additem/               # Camera / Gallery photo picker, Tajikistan phone validation, idempotent submit
```

## Localization

The app defaults to **Tajik (`Тоҷикӣ`, `tg`)** regardless of device locale, with **English (`en`)** also available. Switch languages anytime using the globe icon on the **Splash Screen** or the language chips inside the **Keeper Profile** bottom sheet; the choice is persisted in Proto DataStore across restarts and logouts.

## Build Flavors

### 1. Standalone `demoDebug` (No Backend Required)
Uses `DemoNetworkDataSource` with realistic Tajikistan fixtures (1-day, 3-day, 5-day active parcels and 2 handed-over parcels at `10 TJS/day`).

- **Login:** Any valid Tajikistan phone number (e.g., `900000001` or `+992900000001`) and any non-empty password (`wrong` simulates `401 INVALID_CREDENTIALS`).
- **Pickup code:** `1234` (5 wrong attempts trigger `429 PICKUP_LOCKED`; resend OTP enforces a 120s cooldown).

```bash
./gradlew :app:assembleDemoDebug
```

### 2. Local Backend `prodDebug` (Ktor + Docker Compose)
Reads `TOJIK_DEBUG_API_BASE_URL` from `gradle.properties` (defaults to `http://10.0.2.2:8080/` for Android Emulator; set to your machine's LAN IP such as `http://192.168.1.3:8080/` for a physical device on the same Wi-Fi, or override via `-PTOJIK_DEBUG_API_BASE_URL=...`). Cleartext traffic is permitted **only** in debug builds via `app/src/debug/res/xml/network_security_config.xml`. Debug builds dynamically rewrite `localhost`, `127.0.0.1`, and `0.0.0.0` image URLs returned by the backend to the configured `API_BASE_URL` host so Coil loads `/uploads/*` images seamlessly on both emulators and physical phones.

```bash
./gradlew :app:assembleProdDebug
```

### 3. Production Release `prodRelease`
Override the HTTPS base URL in `gradle.properties` or via `-P`:

```bash
./gradlew :app:assembleProdRelease -PTOJIK_PROD_API_BASE_URL=https://api.your-domain.tj/
```

R8 minification, resource shrinking, and `android.util.Log.{v,d,i}` stripping are enabled for release builds.

## Quality & Verification Commands

```bash
./gradlew spotlessCheck detekt
./gradlew testDemoDebugUnitTest
./gradlew :app:assembleDemoDebug :app:assembleDemoDebugAndroidTest :app:assembleProdRelease
```
