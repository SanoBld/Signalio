<p align="center"><img src="assets/logo/signalio-logo.png" width="128" alt="Signalio"></p>

# Signalio

Analyseur Wi-Fi moderne en **Kotlin / Compose Multiplatform + Material 3 Expressive** pour **Android** et **Desktop** (Windows, Linux, macOS).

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

## Licence
GPL-3.0 (voir `LICENSE` et `THIRD_PARTY_LICENSES.md` pour le détail des projets réutilisés).
