# ParkingUPNVJ — V2.3
Android Kotlin / XML / Room student parking prototype. Not an official campus parking service. Camera QR and manual demo input are supported; payments are simulated; no real money is transferred. Demo inventory: 16 slots per vehicle type, not verified campus capacity. Room migration 5 to 6 adds a unique index per area and slot name. Existing duplicate keys must be resolved before upgrade; older schema versions require migration or a fresh demo install after backup.

## Open locally
Android Studio: Open this folder, use JDK 17, Android SDK 34, Gradle 8.2 and AGP 8.2.0. The original archive lacks gradle-wrapper.jar. Restore the official wrapper using an installed Gradle 8.2 (`gradle wrapper --gradle-version 8.2 --distribution-type bin`) or configure Android Studio to use a local Gradle 8.2 distribution. Then sync and run. On Windows use `gradlew.bat assembleDebug` after restoring the wrapper. No build or emulator verification was possible in the editing environment.

## V1.3 baseline
Selected slot is preserved; payment and exit are atomic Room transactions; one active ticket; actual entry timestamp, elapsed duration at ticket opening, recorded demo flat fee and exit duration; active history cannot be deleted. Demo locations use A and B prefixes within each vehicle type. New tickets store the chosen zone as location. Existing demo rates retained (car Rp 5,000; motorcycle Rp 2,000). Existing original README preserved for attribution; confirm contributor permissions before publishing.

## Manual acceptance tests (pending)
1. Fresh install: dashboard shows 16 slots per type; detail shows 8 slots per tab.
2. Simulate car scan, select A-03, simulate payment; ticket and history show A-03, car, Rp 5,000.
3. Double tap payment: only one active transaction; slot unavailable.
4. Reopen ticket from dashboard; entry time remains identical, elapsed duration reflects time of opening.
5. Attempt to delete active history: rejected. Exit: exact slot freed, history completed.
6. Repeat with motorcycle: Rp 2,000 and correct type. Cancel payment and reselect slot.
7. Test existing v5 data, app restart, notification permission denied, rotation, and back navigation.

## Pending
Real camera QR, plate input/validation, per-location inventory, older schema migrations, lifecycle-aware coroutines, automated tests and UI modernization. Do not publish until build and device testing pass and team attribution is confirmed.

## V1.2 — camera and demo mode
V1.1 acceptance tests were reported passing by the user. V1.2 adds ZXing ScanContract camera capture, QR format validation, confirmation and manual plate input. Camera permission is handled by ZXing; cancellation returns to the scan screen. Demo Mode remains available without camera. QR format is a local prototype convention, not an official UPNVJ credential or authentication mechanism. Plate validation checks a simplified Indonesian plate syntax, not registration authenticity. Both modes use the same demo inventory and simulated payments; no schema changes.

Sample QR images are in `demo-qr/`. Display on another screen and scan with a physical device. Payload: `PARKINGUPNVJ|1|CAR|B 1234 UPN` or `PARKINGUPNVJ|1|MOTORCYCLE|B 5678 UPN`.

V1.2 tests: scan both samples; reject unrelated QR; cancel scanner; deny camera permission and use Demo Mode; reject empty/invalid plate; confirm normalized plate in payment/history; repeat all V1.1 tests. Pure Kotlin parser checks in `tests/VehicleQrCheck.kt` passed locally (10 checks); Android build and device tests remain pending. Restore wrapper from your working V1.1 installation if needed.

## V1.3 verification
Run testDebugUnitTest and assembleDebug with Gradle. Run python tests/migration.py from the project root for a SQLite index smoke test.
Upgrade a V1.2 installation containing completed history and an active ticket with the same signing key. Verify both survive and exit frees the correct slot. Select A-03 then switch to B and check confirmation requires another selection. Pay for B-03 and check the ticket location and dashboard totals. Repeat for both vehicle types.

## V2.0 — Android UI
Update V1.3 in place with the same application ID and signing key. Room remains at schema 6. This archive includes the project sources. Keep the working Gradle wrapper from your local project if present. For an existing V1.3 project replace app/src/main and app/build.gradle. No other changes are required to build the UI.

Manual checks after sync and build
- Open a V1.3 active ticket via Tiket saya. Check slot, zone and existing history. Exit and verify availability.
- Open each vehicle card to preview zones. Confirm selection is unavailable outside the scan flow.
- Scan the bundled demo codes, cancel camera, test invalid codes and use manual mode.
- Change zones after choosing a slot. Confirm selection clears and payment shows the newly selected slot.
- Check both simulated payment methods. Confirm one ticket and one history entry.
- Test cancel and confirm on the completed history dialog. Verify active tickets cannot be deleted.
- Check small screens, larger font sizes and disabled animations.

## V2.1 verification on device
Keep the V2.0 Gradle wrapper and signing key. Replace app/src/main and app/build.gradle. Sync, run testDebugUnitTest and assembleDebug, then upgrade in place. Schema 6 remains unchanged.
- Compare both availability bars with the free counts across both zones before and after exit.
- Check lane, occupied icons and selection state on a narrow screen.
- Test the vehicle sheet with invalid input, valid input, keyboard dismissal, both vehicle types and cancel. Recheck camera scanning with demo-qr.
- Reopen an active ticket after backgrounding. Check plate, elapsed time and cancellation of exit, then confirm exit.
- Filter history by vehicle, open details and verify amounts, duration and deletion controls. Bulk deletion is available only on the unfiltered list.

## V2.2 motion and manual checks
Keep the local V2.1 Gradle wrapper. Back up the project, replace app/src/main and app/build.gradle and sync. The Room schema, QR parser, prices and transaction repository are unchanged. Build and install with the same signing key to retain demo data.

- Check the splash logo, staggered cards and available counts against both parking zones.
- Switch zones rapidly and verify the selection clears. Occupied spaces must remain unavailable. Selection uses system haptics where supported.
- Switch payment methods and tap payment twice. Expect one ticket. The spinner may be too brief to see for fast local transactions.
- Check the success tick, ticket reveal, timer and history filter transitions, including empty results.
- Repeat with animator duration scale set to zero. Content must remain visible and interactive.

## V2.3
Dashboard rates use ParkingCore. An active session displays the zone, slot and entry time instead. Includes updated launcher artwork, shorter splash, outlined plate field, empty history illustration and shared confirmation sheets.

### Device checks
- Launch from the app drawer. Verify the new P mark and dashboard fees.
- Try an invalid plate, then a valid demo plate. Scan a demo QR and cancel, then scan again and proceed.
- Pay, return to Home and reopen the active ticket. Verify the original zone, slot and time.
- Cancel exit, then confirm. Check that the slot is available and fees return.
- Test individual and bulk deletion on demo records. Check the empty state with each filter.
