# nl-mgo-shared-core

Kotlin Multiplatform project that builds packages for Android, iOS and web. `FhirClient` fetches
a patient's medical complaints (FHIR `Condition` resources) from the MGO test environment at
`https://dvp-proxy.test.mgo.irealisatie.nl/fhir/Condition` and parses them into `Condition` objects.

`FhirClient` takes two values:

- `authorization`: the full `Authorization` header value, including the scheme (such as `Basic`).
- `dvaTarget`: the encrypted (JWE) `X-MGO-DVA-TARGET` header value.

`Condition` and its data types follow FHIR 3.0 (STU3) and are the same classes on every platform.

`parseZibProblem` converts a `Condition` to `ZibProblem`, the Dutch zib (HCIM)
[Problem v4.1 (2017)](https://zibs.nl/wiki/Problem-v4.1(2017EN)). The JSON is the same as that of `zibProblem` in the
[MGO web app](https://github.com/minvws/nl-mgo-app-web); the tests use the fixtures of that project.

In TypeScript, lists are Kotlin lists: call `asJsReadonlyArrayView()` to use them as an array.

HTTP requests go through Ktor, backed by each platform's native library: OkHttp (Android), URLSession (iOS) and fetch (web).

## Building the packages

Requirements: JDK 21, the Android SDK (via `ANDROID_HOME` or `sdk.dir` in `local.properties`), Node.js and, for iOS, a Mac with Xcode.

```bash
./gradlew allTests packageAll
```

| Task | Result |
|---|---|
| `packageAndroid` | `dist/android`: Maven repository containing `nl.rijksoverheid.mgo:shared-core-android` |
| `packageIos` | `dist/ios`: Swift package containing `SharedCore.xcframework` |
| `packageWeb` | `dist/web`: npm tarball of `@minvws/mgo-shared-core` |

If `xcode-select` points to the Command Line Tools, prefix the command with
`DEVELOPER_DIR=/Applications/Xcode.app/Contents/Developer`.

## Samples

The projects in `samples/` are independent of the KMP build and only use the packages in `dist/`.
Each sample starts with the categories of `getHealthCategoryGroups()`. The "Medische klachten" card downloads the
conditions with `getConditions()` and shows a card for each of them, made by `parseZibProblem` and `zibProblemCard`.
Each card opens the summary made by `zibProblemSummary`, with a link to all fields of the zib.
The other cards have no data yet. The authorization and DVA target
for the test environment are hardcoded in the samples.
Build the packages first, or extract the GitHub artifacts into `dist/android`, `dist/ios` and `dist/web`.

- **Android**: open `samples/android` in Android Studio.
  Android projects that use the package need Kotlin 2.3 or newer. AGP 9 defaults to 2.2;
  see `samples/android/build.gradle.kts` for how to override it.
- **iOS**: open `samples/ios/Sample.xcodeproj` in Xcode.
- **Web**: `cd samples/web && npm run dev`. This installs the package from `dist/web`, and installs it again and
  reloads the page whenever the package is rebuilt. To rebuild it on every change in the Kotlin code, run
  `./gradlew packageWeb --continuous` in a second terminal.

## CI

`.github/workflows/build.yml` runs on every push and keeps the packages for 30 days as artifacts named
`shared-core-<platform>-<sha>`. CI then builds each sample against the matching artifact.
