# Recettes — Boil My Egg

Écran « Recettes » **100 % local** : fiches statiques dans
`app/src/main/java/ch/cluf/boilmyegg/core/RecipeCatalog.kt`, aucune image,
aucun réseau, aucune dépendance. Les temps sont indicatifs pour un œuf de
taille M ; les boutons « Lancer le minuteur » des recettes 1–4 utilisent le
modèle (M, ambiant, 1 œuf, altitude courante) et les ajustements locaux
éventuels ; l'œuf poché utilise un minuteur simple de 4 min.

## Fiches

1. **Œuf à la coque + mouillettes** — 3 min depuis l'eau bouillante (compter
   depuis la reprise de l'ébullition). Minuteur : À la coque / eau bouillante.
   Sécurité : œuf peu cuit.
2. **Œuf mollet** — 6 min + bain de glace. Minuteur : Mollet / eau bouillante.
   Sécurité : œuf peu cuit.
3. **Œuf dur** — 9 min + bain de glace 15 min. Minuteur : Dur / eau
   bouillante.
4. **Œuf mollet – départ eau froide (méthode maison)** — 8 min pour
   1 œuf (8 min 30 pour 2 œufs), œuf déposé avant l'allumage, plaque
   vitrocéramique à fond, petite casserole, eau juste à couvert (conditions
   de la mesure à 172 m). Minuteur : Mollet / eau froide. Sécurité : œuf
   peu cuit.
5. **Œuf poché** — eau 82–88 °C à peine frémissante, ~4 min, vinaigre
   facultatif, égoutter sur passoire fine. Minuteur simple : 4 min
   (« Œuf poché »). Sécurité : œuf peu cuit.
6. **Œufs brouillés à la française** — feu doux, 5–10 min, remuer sans arrêt,
   beurre. Pas de minuteur (cuisson à l'œil).
7. **Œufs cocotte** — four 180 °C, bain-marie, ramequins couverts, 8–12 min.
   Pas de minuteur.
8. **Œuf parfait** — 63–65 °C, 45 min à 1 h 30 ; ⚠️ thermoplongeur ou
   thermomètre obligatoire. Pas de minuteur. Sécurité : œuf peu cuit.
9. **Onsen tamago** — 65–68 °C, ~30 min (thermomètre). Pas de minuteur.
   Sécurité : œuf peu cuit.
10. **Ajitsuke tamago (ramen)** — 6–7 min en eau bouillante puis marinade
    4–12 h au réfrigérateur. Pas de minuteur. Sécurité : œuf peu cuit.

## Rappel sécurité alimentaire

Les œufs peu cuits (à la coque, mollet, pochés, œuf parfait, onsen tamago,
ajitsuke tamago) sont déconseillés aux personnes fragiles : femmes enceintes,
jeunes enfants, personnes âgées ou immunodéprimées (recommandation Santé
publique France / OFSP). Le rappel apparaît sur les fiches concernées et en
pied de liste dans l'app.

## Sources

- Les œufs / CNPO — cuisson des œufs (3 / 6 / 9 min depuis la reprise de
  l'ébullition) : <https://www.lesoeufs.fr/tout-savoir/se-faire-cuire-oeuf/>
- Serious Eats — *Perfect Soft-Boiled Eggs* :
  <https://www.seriouseats.com/perfect-soft-boiled-eggs>
- Serious Eats — *The Secrets to Peeling Hard Boiled Eggs* :
  <https://www.seriouseats.com/the-secrets-to-peeling-hard-boiled-eggs>
- Wikipédia — *Onsen tamago* :
  <https://en.wikipedia.org/wiki/Onsen_tamago>
- Just One Cookbook — *Ramen Egg (Ajitsuke Tamago)* :
  <https://www.justonecookbook.com/ramen-egg/>
- Santé publique France — *Salmonellose — la maladie* :
  <https://www.santepubliquefrance.fr/maladies-et-traumatismes/maladies-infectieuses-d-origine-alimentaire/salmonellose/la-maladie>
