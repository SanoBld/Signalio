# Projets réutilisés

| Projet | Licence | Usage |
|---|---|---|
| [WiFiAnalyzer](https://github.com/VREMSoftwareDevelopment/WiFiAnalyzer) © 2015-2026 VREM Software Development | GPL-3.0-or-later | Logique d'analyse Wi-Fi (modèles, canaux, calcul de signal), icônes, base OUI |
| [Metrolist](https://github.com/MetrolistGroup/Metrolist) | GPL-3.0 | Structure KMP, workflows CI, packaging desktop, forme segmentée des listes, police Flex |
| [WaveScope](https://github.com/yurividal/WaveScope) © 2026 WaveScope Contributors | MIT | Idées d'analyse (le texte MIT doit être conservé avec le code copié) |
| [wifi-heatmapper](https://github.com/hnykda/wifi-heatmapper) © 2024 Daniel Hnyk | MIT | Concept/algorithme de heatmap (texte MIT à conserver) |
| Material Symbols / Material Design Icons © Google | Apache-2.0 | Icônes vectorielles (`licenses/Apache-2.0.txt`) |

## Licence de Signalio

Les fichiers écrits pour Signalio portent l'en-tête GPL-3.0-or-later. Certains fichiers
sont dérivés de Metrolist, publié sous **GPL-3.0** : pour ces fichiers, la version « ou ultérieure »
ne peut pas être accordée. L'application complète est donc distribuée sous **GPL-3.0**
(GPL version 3), compatible avec les sources GPL-3.0-or-later (WiFiAnalyzer) et MIT ci-dessus.
Chaque fichier dérivé conserve son en-tête de copyright d'origine.

## Textes MIT
Voir `licenses/WaveScope-MIT.txt` et `licenses/wifi-heatmapper-MIT.txt`.

## Polices
| Ressource | Licence |
|---|---|
| Inter (The Inter Project Authors) | SIL OFL 1.1 (`licenses/Inter-OFL.txt`) |
| Maple Mono (subframe7536) | SIL OFL 1.1 (`licenses/MapleMono-OFL.txt`) |
| Google Sans Flex (fichier `wrapped_flex.ttf` de Metrolist, copié sous `flex_regular.ttf`) | SIL OFL 1.1 (`licenses/GoogleSansFlex-OFL.txt`) |

## Bibliothèques
| Bibliothèque | Licence |
|---|---|
| Kotlin, kotlinx (coroutines, serialization, datetime) | Apache-2.0 |
| Compose Multiplatform, Material 3, AndroidX (core, activity, WorkManager) | Apache-2.0 |
| Koin, Coil, Compose Shimmer, Multiplatform Settings, Timber | Apache-2.0 |
| MaterialKolor, FileKit | MIT |

## Données et fonds de carte
| Ressource | Licence / conditions |
|---|---|
| Base des fabricants OUI (WiFiAnalyzer `data.txt`) | GPL-3.0+ |
| Fond « Plan » : tuiles OpenStreetMap © contributeurs OpenStreetMap | ODbL 1.0, attribution affichée sur la carte, [politique d'usage des tuiles](https://operations.osmfoundation.org/policies/tiles/) respectée (User-Agent identifié, cache) |
| Fond « Satellite » : Esri World Imagery (Esri, Maxar, Earthstar Geographics) | Conditions d'utilisation Esri, attribution affichée sur la carte. À vérifier avant toute distribution large (voir CHANGELOG). |

## Notes sur les ajouts
Les nouvelles icônes vectorielles, le partage/export, le tri/recherche et l'historique détaillé sont du code
original de Signalio (GPL-3.0). Aucun code des projets MIT/GPL supplémentaires (wifi-analyzer-pro,
WiFi-Analyzer .NET) n'a été copié : ils n'ont servi que d'inspiration d'interface.
