# Releases

Boil My Egg follows [Semantic Versioning](https://semver.org/)
(`MAJOR.MINOR.PATCH`) and publishes signed APKs through GitHub Releases.

## Versioning

- **`versionName`** in `app/build.gradle.kts` is the release version and
  **must equal the Git tag** without its leading `v` (tag `v1.0.0` ↔
  `versionName = "1.0.0"`).
- **`versionCode`** is a strictly increasing positive integer. Increment it on
  every release, even for a patch: Android and Obtainium refuse to install an
  update with a lower or equal `versionCode`.
- Version bump rules:
  - **MAJOR**: incompatible changes or a major milestone.
  - **MINOR**: new features, backwards compatible.
  - **PATCH**: bug fixes, small improvements, compatible security fixes.
- Bump `versionName` and `versionCode` in the same pull request that prepares
  the release and merge it through the normal PR flow before tagging.
- **Every version bump PR includes the matching `CHANGELOG.md` section**
  (`## [X.Y.Z] - YYYY-MM-DD`), written for end users: what changed for them,
  with no internal/CI jargon. That section is the GitHub release body. The
  release job fails if the section is missing, so a tag cannot publish
  without user-facing notes.

## Pre-release candidate and internal smoke test

Before tagging a release, maintainers validate the exact signed APK that
would be published:

1. Trigger the CI workflow manually on `main` (`workflow_dispatch` — Actions
   → CI → Run workflow, or via the API). The `candidate` job runs on the
   self-hosted runner and:
   - builds `:app:assembleRelease` with the release keystore;
   - uploads the signed APK as artifact `boil-my-egg-candidate` (retention
     14 days, file `boil-my-egg-candidate.apk`);
   - writes `versionName` and the APK SHA-256 to the run summary.
   It creates no tag and no GitHub release; the `build` and `release` jobs do
   not run on `workflow_dispatch`.
2. Download the artifact and run the internal emulator smoke test on it:
   fresh boot, install, launch, check main-screen texts, start a timer,
   verify the countdown and foreground notification, check logcat for
   `FATAL EXCEPTION`, capture screenshots.
3. Go/no-go: if the smoke test is green, tag the release commit (`vX.Y.Z`)
   and push the tag. If it fails, fix in a pull request and restart from
   step 1.

## Release checklist

1. The release commit is on `main` (merged via pull request,
   `Tests unitaires` green) and includes the user-facing `CHANGELOG.md`
   section for the new version.
2. Update `fastlane/metadata/android/<locale>/changelogs/<versionCode>.txt`
   for all five locales (`en-US`, `fr`, `de`, `it`, `es`, at most 500
   characters each). F-Droid uses these notes for the new version; pushing
   the release tag is enough for F-Droid to detect it
   (`UpdateCheckMode: Tags`, see [`docs/fdroid.md`](fdroid.md)).
3. `versionName` matches the intended tag; `versionCode` is strictly greater
   than the previous release.
4. The signed release candidate passed the internal emulator smoke test
   (see above).
5. For a published release, the build is also **tested on a real device** —
   ideally for a while, with real cooks; do not release every commit.
6. Create and push an annotated tag on the release commit:
   ```bash
   git tag -a v1.2.3 -m "Boil My Egg 1.2.3"
   git push origin v1.2.3
   ```
7. The tag triggers the `release` workflow on the self-hosted runner: it
   extracts the matching `CHANGELOG.md` section as the release notes (failing
   if the section is missing), builds `:app:assembleRelease` signed with the
   release keystore, renames the APK to `boil-my-egg-vX.Y.Z.apk`, and creates
   the GitHub release with those notes.
8. Publish the release to Zapstore: from a directory holding `zapstore.yaml`
   (the `public` branch), run `zsp publish`
   ([zsp](https://github.com/zapstore/zsp)) with the project signing identity,
   then confirm with `zsp check` that the published `versionCode` is the new
   one. Zapstore's public indexer also follows this repository, but on its own
   undocumented schedule, so do not wait for it. Release notes are read from
   `CHANGELOG.md` (`release_notes` in `zapstore.yaml`): `zsp` only recognises
   Keep a Changelog headings with brackets (`## [X.Y.Z] - YYYY-MM-DD`), and a
   heading without brackets makes it use the whole file as the notes.

## When to release

- **Batch tested changes**: release a version when a coherent set of changes
  has been tested on a device, not on every commit or every merge.
- **Security hotfix**: release immediately as a PATCH version when a security
  issue affects users.
- Documentation-only or CI-only changes do not require a release.
- Small, frequent, tested releases are preferred over large releases.

## Signing policy

- Release APKs are signed with the project's release keystore. The keystore
  lives outside the repository and its secrets are never committed.
- **The same keystore must be used for the entire lifetime of the app.**
  Android only accepts updates signed with the same certificate; changing the
  keystore would prevent Obtainium and existing installs from updating (users
  would have to uninstall and reinstall, losing local settings).
- If the release signing properties are absent on the build machine,
  `assembleRelease` produces an unsigned APK and the release step must not be
  used. The release runner (`boilmyegg-vth`) has the keystore configured out of
  band.
- Certificate SHA-256 fingerprint (for verification):
  `BF:48:14:8F:ED:A3:85:44:55:14:7B:21:0E:46:96:CF:3E:12:E3:81:6C:6D:E5:B2:13:EA:E8:53:1F:94:14:81`.

## Never re-tag a published release

Once a release and its tag are published, **never move, delete or re-push the
tag**. Obtainium and users rely on immutable releases; moving a tag creates
confusion, breaks checks and may trigger duplicate releases. If a published
release is wrong, publish a new PATCH version instead.

## Obtainium

- Obtainium tracks the GitHub repository
  `https://github.com/cluf29/boil-my-egg` (deep link
  `obtainium://add/https://github.com/cluf29/boil-my-egg`) and installs each
  new signed GitHub release.
- Because `versionCode` increases on every release and the signature never
  changes, updates install seamlessly over the previous version.
- Release asset name: `boil-my-egg-vX.Y.Z.apk` (one APK per release).
