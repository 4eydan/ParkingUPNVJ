# ParkingUPNVJ

A Kotlin Android prototype for campus parking management, with interactive parking zones, camera-based QR scanning, simulated payments and digital parking tickets.

> Independent student project. Not an official campus service. All inventory and payment data are local demonstrations; no money is transferred.

## Interface preview

Screenshots from the V2.1 interface milestone (the current source includes V2.3 refinements).

| Dashboard | Parking zones | Active ticket |
| --- | --- | --- |
| ![Dashboard](docs/screenshots/dashboard-v2.1.webp) | ![Zones](docs/screenshots/zones-v2.1.webp) | ![Ticket](docs/screenshots/ticket-v2.1.webp) |

## Features

- Availability dashboard with two demo zones per vehicle type and 16 slots per type.
- Camera QR scanning with ZXing, plus manual demo input and plate syntax validation.
- Interactive slot selection, simulated flat-rate payments and active tickets with elapsed time.
- Local transaction history with vehicle filters, transaction details and deletion protection for active tickets.
- Room transactions for booking and releasing slots; repository and ViewModel layers, Kotlin coroutines and schema migration from version 5 to 6.
- Animated feedback and local notifications.

## Technology

Kotlin 1.9.22, XML layouts, Material Components, Room 2.6.1, ZXing Embedded 4.3.0, AndroidX Lifecycle, Gradle 8.2 / AGP 8.2.0. Minimum SDK 26; compile and target SDK 34.

## Getting started

1. Open the repository root in Android Studio. Install Android SDK 34 and select JDK 17 for Gradle.
2. The supplied archive does not include the Gradle wrapper JAR. From an installed Gradle 8.2 distribution, run `gradle wrapper --gradle-version 8.2 --distribution-type bin` in the project root. Alternatively retain the complete official wrapper from a working local copy of this project.
3. Sync Gradle and run on an emulator or Android device.
4. Choose manual demo input or scan a sample from `demo-qr/` using the camera. Select an available slot, simulate payment and exit using the active ticket screen.

## Architecture

```text
Activities / XML / adapters
        ↓
ParkingViewModel / ParkingRepository
        ↓
Room DAO / AppDatabase (SQLite)
```

## Testing

On Windows, after restoring the wrapper:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

Additional static and SQLite smoke checks are in `tests/`. Manual acceptance tests for V1.1–V2.1 were reported passing by the developer; V2.3 was demonstrated on an emulator after the launcher icon fix. This is not a production security or reliability certification.

## Limitations

No real payment gateway, campus authentication, shared backend or live campus inventory. QR payloads and plate checks are demo conventions, not verified credentials. Older database schemas may require additional migration work.

## Credits and publication

The original project documentation is retained in [docs/original-readme.md](docs/original-readme.md), including its original repository reference. Confirm all contributor credits and permission to redistribute before making this repository public. No new license is assigned by this preparation package.

See [development notes](docs/development-notes.md) for historical implementation and testing notes.
