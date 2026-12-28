# Sécurité

## Signaler une vulnérabilité

Merci de **ne pas ouvrir d'issue publique** pour une vulnérabilité. Utilisez
les *GitHub Security Advisories* du dépôt (onglet **Security** →
**Report a vulnerability**) pour un signalement privé. Merci d'inclure une
description, les étapes de reproduction et la version concernée.

## Périmètre

- Boil My Egg est une application Android **locale et hors ligne** : aucune
  permission `INTERNET`, pas de backend, pas de compte, pas de publicité ni
  d'analytics, aucune donnée personnelle collectée ou transmise.
- La localisation est utilisée ponctuellement pour calculer l'altitude au clic
  sur « Détecter », jamais en arrière-plan ; l'altitude n'est pas stockée.
- Seuls des réglages locaux non sensibles (facteurs d'ajustement, choix de
  sonnerie) sont conservés dans les `SharedPreferences` privées de l'app ;
  la sauvegarde Android est désactivée (`allowBackup=false`).
- Aucun keystore, mot de passe ou secret ne doit être présent dans le dépôt.

## Versions prises en charge

- Série **1.0.x** (version actuelle : 1.0.0).
