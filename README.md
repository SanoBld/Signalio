<p align="center"><img src="assets/logo/signalio-logo.png" width="128" alt="Signalio"></p>

# Signalio

Analyseur Wi-Fi moderne en **Kotlin / Compose Multiplatform + Material 3 Expressive** pour **Android** et **Desktop** (Windows, Linux, macOS).

**Site et téléchargements : https://sanobld.github.io/Signalio/**

## Fonctions prévues
- Liste des points d'accès, force du signal, bande, largeur de canal, sécurité, fabricant (OUI)
- Graphiques de canaux 2,4 / 5 / 6 GHz, graphique temporel, évaluation des canaux
- Heatmap de couverture, test de débit, export CSV/JSON/PNG
- Thème dynamique (Material You), mise en page adaptative (téléphone, tablette, desktop)

## Compilation
```bash
./gradlew :androidApp:assembleDebug          # APK
./gradlew :desktopApp:run                    # lancer sur PC
./gradlew :desktopApp:packageDistributionForCurrentOS
```
JDK 25 requis.

## Site
Le site (dossier `site/`, HTML/CSS/JS sans dépendance) est publié sur GitHub Pages par `.github/workflows/pages.yml` à chaque push sur `main`.
Prévisualisation locale : `python -m http.server -d site`.

## Publier une version
1. Mettre `appVersion` à jour dans `gradle.properties` (facultatif : la CI prend la version du tag).
2. `git tag v0.2.0 && git push --tags` : le workflow Release construit les installateurs et les publie.
3. Le site et l'app (Réglages › Mises à jour) proposent alors automatiquement la nouvelle version.

## Licence
GPL-3.0 (voir `LICENSE` et `THIRD_PARTY_LICENSES.md` pour le détail des projets réutilisés).
