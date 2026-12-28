# Security

## Reporting a vulnerability

Please **do not open a public issue** for a vulnerability. Use the
repository's *GitHub Security Advisories* (**Security** tab → **Report a
vulnerability**, or
<https://github.com/cluf29/boil-my-egg/security/advisories/new>) for a private
report. Please include a description, reproduction steps and the affected
version (and Android version/device when relevant).

We aim to acknowledge reports within 3 working days. Please allow us a
reasonable time to fix the issue before any public disclosure; we will
coordinate disclosure with you in the private advisory.

## Response process

- **Critical or high severity** (for example a vulnerability exploitable by a
  malicious input, file or intent, or affecting user data): we target a patch
  and a new signed release within **a few days** (7 days at most), published as
  a PATCH version with a GitHub Security Advisory and user-facing release
  notes.
- **Moderate or low severity**: fixed in the next regular release.
- Once a fixed release is available, a GitHub Security Advisory is published
  and users are informed through GitHub Releases (and Obtainium).
- Dependency vulnerabilities are watched continuously: CI runs `osv-scanner`
  on the Gradle dependency lockfile (`app/gradle.lockfile`), Dependabot
  watches declared dependencies and GitHub Actions, and a monthly audit
  follows the checklist in [`docs/security-audit.md`](docs/security-audit.md).

## Supported versions

| Version | Supported |
| --- | --- |
| 1.2.x (current: 1.2.0) | Yes — security fixes |
| < 1.2 | No |

Only the latest released minor version receives security fixes. Upgrade to
the latest release (GitHub Releases or Obtainium) to stay supported.

## Scope

- Boil My Egg is a **local, offline** Android app: no `INTERNET` permission,
  no backend, no account, no ads and no analytics, no personal data collected
  or transmitted.
- Location is used only on demand to compute altitude when "Detect" is
  tapped, never in the background. The last cooking settings, including the
  altitude value, are kept locally in the app's private `SharedPreferences`.
- Only non-sensitive local settings (cooking settings and last altitude,
  adjustment factors, finish sound choice) are kept in the app's private
  `SharedPreferences`; Android backup is disabled (`allowBackup=false`).
- No keystore, password or secret should ever be present in the repository.
