# Monthly security audit

Maintainer checklist to run once a month. A finding that affects users is
handled privately as described in [`SECURITY.md`](../SECURITY.md).

## 1. Automated checks and dependencies

- [ ] CI is green on `main`, including `Tests unitaires` and the OSV dependency
      scan (`security` job — blocks on critical/high vulnerabilities).
- [ ] Review Dependabot alerts (GitHub → Security → Dependabot alerts) and open
      Dependabot pull requests; merge dependency updates once CI is green.
- [ ] Run the dependency scan locally when needed:
      ```bash
      osv-scanner scan --lockfile app/gradle.lockfile
      ```
- [ ] When a dependency changes in `app/build.gradle.kts` or
      `build.gradle.kts`, regenerate and commit the lockfile:
      ```bash
      ./gradlew :app:dependencies --write-locks
      ```
      The lockfile covers the app compile/runtime classpaths and unit-test
      classpaths. Android lint and other build-tool classpaths are excluded:
      they are not shipped in the APK and their versions are controlled by the
      Android Gradle Plugin.
- [ ] Check for newer Gradle wrapper, AGP, Kotlin, Compose BOM, AndroidX and
      coroutines versions; read release notes before updating. Keep the Gradle
      wrapper `distributionSha256Sum` pinned to the official checksum.
- [ ] Check the Android lint/build-tool classpath for advisories separately
      (not shipped, so not blocking CI):
      ```bash
      ./gradlew :app:dependencies --configuration androidLintTool
      ```
      Prefer an AGP update over forcing transitive versions.
- [ ] Confirm no new dependency or Maven repository was added without
      justification (`settings.gradle.kts` stays on `google()` and
      `mavenCentral()`).

## 2. Android manifest and permissions

- [ ] `app/src/main/AndroidManifest.xml` declares only the expected
      permissions: fine/coarse location (on-demand only), foreground service
      (`FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`), notifications,
      wake lock and vibrate. **No `INTERNET` permission.**
- [ ] Inspect the permissions of a freshly built APK to catch permissions
      merged from dependencies:
      ```bash
      ./gradlew :app:assembleDebug
      "$ANDROID_HOME/build-tools/36.0.0/aapt2" dump permissions \
        app/build/outputs/apk/debug/app-debug.apk
      ```
- [ ] Components: `MainActivity` is the only exported activity (launcher);
      app services and the widget receiver stay `exported="false"`. The only
      exported non-activity components are `EggTimerTileService`
      (`BIND_QUICK_SETTINGS_TILE`, system-only, required by Android for Quick
      Settings tiles) and the AndroidX `ProfileInstallReceiver` merged from
      dependencies (`android.permission.DUMP`, system-only). No new deep link
      or URI handling; `allowBackup="false"`, `fullBackupContent="false"`,
      `usesCleartextTraffic="false"`, release `isDebuggable = false`.

## 3. Code, data and secrets review

- [ ] App stays offline: no network API, socket, WebView, ads, analytics or
      crash reporter:
      ```bash
      git grep -nE 'INTERNET|android\.util\.Log|HttpURLConnection|WebView|Socket|URL\(' app/src/main
      ```
      (no output expected).
- [ ] Only non-sensitive local settings in private `SharedPreferences`
      (`MODE_PRIVATE`); altitude is neither stored nor logged; no personal data.
- [ ] Inputs stay bounded (altitude, egg count, adjustment factor, duration),
      foreground-service notification and wakelock are released on every path,
      `PendingIntent` flags remain explicit/immutable.
- [ ] No keystore, password, token or environment file is versioned:
      ```bash
      git ls-files | grep -E '\.(jks|keystore|p12|pem|key)$|(^|/)(\.env.*|keystore\.properties|key\.properties|local\.properties)$'
      ```
      (no output expected). GitHub secret scanning and push protection are
      enabled on the repository.

## 4. Follow-up

- [ ] If a vulnerability affects users: follow the response process in
      [`SECURITY.md`](../SECURITY.md) — private advisory, patch and PATCH
      release with `CHANGELOG.md` notes, then coordinated disclosure.
- [ ] For non-sensitive hardening items, open a GitHub issue with the finding
      and the planned fix.
