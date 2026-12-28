# Security

## Reporting a vulnerability

Please **do not open a public issue** for a vulnerability. Use the
repository's *GitHub Security Advisories* (**Security** tab → **Report a
vulnerability**) for a private report. Please include a description,
reproduction steps and the affected version.

## Scope

- Boil My Egg is a **local, offline** Android app: no `INTERNET` permission,
  no backend, no account, no ads and no analytics, no personal data collected
  or transmitted.
- Location is used only on demand to compute altitude when "Detect" is
  tapped, never in the background; altitude is not stored.
- Only non-sensitive local settings (adjustment factors, finish sound choice)
  are kept in the app's private `SharedPreferences`; Android backup is
  disabled (`allowBackup=false`).
- No keystore, password or secret should ever be present in the repository.

## Supported versions

- **1.0.x** series (current version: 1.0.0).
