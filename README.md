# Denzel Weather

A small Android weather app used as the sandbox for a LEAN automated-testing
experience report. The app fetches current conditions and a short-range
forecast from [Open-Meteo](https://open-meteo.com) (no API key required)
based on the device's GPS location.

The interesting bit is not the app — it's how the app is **tested in CI**.
The repo is deliberately small so that each testing technique can be observed
in isolation.

---

## Stack

| Layer       | Choice                                                       |
| ----------- | ------------------------------------------------------------ |
| Language    | Kotlin 2.0 (JVM target 17)                                   |
| UI          | Jetpack Compose + Material 3                                 |
| Networking  | Retrofit 2 + OkHttp + kotlinx.serialization                  |
| Location    | Google Play services FusedLocationProvider (behind an iface) |
| Concurrency | Coroutines + StateFlow                                       |
| DI          | Manual (one tiny container in `WeatherApplication`)          |
| Build       | Gradle 8.9, AGP 8.5, version catalog (`libs.versions.toml`)  |

```
app/src/main/java/com/denzelsolutions/weather
├── data        // Retrofit API, DTOs, Repository, network wiring
├── domain      // Pure Kotlin models + formatters + WMO code mapping
├── location    // LocationProvider interface + FusedLocation impl
└── ui          // ViewModel, UI state, Compose screen + theme
```

The app is structured so that **every piece of business logic lives in pure
Kotlin classes** with no Android dependencies. The Android-specific bits
(`FusedLocationProvider`, `MainActivity`) sit behind interfaces and can be
swapped out for fakes in tests.

---

## Test architecture

Three tiers, each with a different cost/feedback trade-off:

| Tier | Where                  | Runs on              | Roughly takes |
| ---- | ---------------------- | -------------------- | ------------- |
| 1    | `app/src/test`         | Every push + every PR | seconds       |
| 2    | `assembleDebug + lint` | Every push + every PR | a couple min |
| 3    | `app/src/androidTest`  | Nightly + manual     | tens of min   |

### Tier 1 — JVM unit tests

| File                          | What it covers                                                              |
| ----------------------------- | --------------------------------------------------------------------------- |
| `TemperatureFormatterTest`    | Pure formatting + a wide-range round-trip property check                    |
| `WeatherCodeTest`             | WMO-code → enum mapping, every documented bucket boundary                   |
| `CoordinatesTest`             | Range validation on the value object                                        |
| `WeatherRepositoryTest`       | DTO → domain mapping driven by a `MockWebServer` instance                   |
| `WeatherViewModelTest`        | State machine: Idle → Loading → Ready / Error (with Turbine)                |

### Tier 2 — Static + assemble

`./gradlew :app:lintDebug :app:assembleDebug` — catches build regressions and
trivial Android-resource issues without needing a device.

### Tier 3 — Compose UI instrumented tests

`WeatherScreenTest` boots a Compose host and asserts the "ready" state
renders when the ViewModel is fed a fake repository + location. Heavy because
it needs an emulator, so it does **not** run on every PR.

---

## Test process

| Who                     | When                                       | How                                                      |
| ----------------------- | ------------------------------------------ | -------------------------------------------------------- |
| Developer (local)       | Before pushing                             | `./gradlew :app:testDebugUnitTest`                       |
| Developer (local)       | When touching UI                           | `./gradlew :app:connectedDebugAndroidTest` on a device   |
| CI (GitHub Actions)     | Every push to a feature branch / PR        | Tier 1 + Tier 2 (Tier 1 is **skipped** if no `app/src` change — see §Selection) |
| CI (GitHub Actions)     | Every merge to `main`                      | Tier 1 + Tier 2                                          |
| CI (GitHub Actions)     | Nightly @ 02:00 UTC + manual trigger       | Tier 1 + Tier 2 + Tier 3                                 |

Results are stored as GitHub Actions artifacts:

- `unit-test-reports/` — HTML reports from `testDebugUnitTest`
- `instrumented-test-reports/` — HTML reports from `connectedDebugAndroidTest`
- `weather-app-debug/` — debug APK produced by `assembleDebug`

---

## Test-suite optimisation

Two cooperating techniques are wired into `.github/workflows/ci.yml`:

1. **Gradle build & configuration cache** (`org.gradle.caching=true`,
   `org.gradle.configuration-cache=true`). Re-running the same Gradle task
   without source changes is a no-op.
2. **Path-based regression test selection.** On pull requests the CI
   compares the PR head against the base, and **skips** `testDebugUnitTest`
   when no file under `app/src/main`, `app/src/test`, or the relevant build
   scripts has changed. Doc-only and CI-only PRs therefore get instant
   green feedback. The skip is visible in the workflow log so reviewers can
   audit it.

Together these address the LEAN principles of *continuous feedback*,
*keep it simple*, and *practice continuous improvement* — the pipeline
only does work that is actually warranted by the change.

## Security checks (CI)

In addition to functional/unit/UI testing, the repo includes lightweight security-focused checks:

- `codeql.yml`: static analysis for Kotlin/Java code paths (CodeQL).
- `dependency-review.yml`: blocks risky dependency changes in PRs (Dependency Review).
- `gitleaks.yml`: scans for accidentally committed secrets and uploads SARIF to GitHub.

## Reproducing the project

Local runs:

- Tier 1 (fast unit tests): `./gradlew :app:testDebugUnitTest`
- Tier 2 (static + assemble): `./gradlew :app:lintDebug :app:assembleDebug`
- Tier 3 (instrumented UI tests): `./gradlew :app:connectedDebugAndroidTest` (requires an emulator/device)

CI runs (GitHub Actions):

- Pull requests: Tier 1 + Tier 2 (Tier 1 may be skipped by path-based selection)
- Nightly/manual: Tier 1 + Tier 2 + Tier 3
- Security checks: run on PRs and scheduled runs (see workflows above)

Where to find results:

- Actions artifacts: `unit-test-reports/`, `instrumented-test-reports/`, `weather-app-debug/`
- PR annotations: unit test failures are surfaced directly in the PR checks view
- Security findings: SARIF uploads appear under the repo’s Security/Code scanning views

---

## Building & running

```bash
./gradlew :app:assembleDebug          # build the debug APK
./gradlew :app:testDebugUnitTest      # run the unit suite
./gradlew :app:connectedDebugAndroidTest   # needs a device/emulator
```

Open the project in Android Studio (Hedgehog or newer) and click run for the
normal dev loop. The app will ask for location permission on first launch.

---

## Why Open-Meteo

It's a free, keyless weather API. That means the CI workflow doesn't need to
juggle secrets just to run the unit tests, and a fresh contributor can clone
and `./gradlew test` without any setup. (The unit tests don't hit the real
service anyway — they go through `MockWebServer`.)

---

## License

Internal experiment, no license selected. Treat as proprietary unless a
LICENSE file is added.
