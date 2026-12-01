# Third-party projects and licences

| Project | Licence | Used for |
|---|---|---|
| [WiFiAnalyzer](https://github.com/VREMSoftwareDevelopment/WiFiAnalyzer) © 2015-2026 VREM Software Development | GPL-3.0-or-later | Wi-Fi analysis logic (models, channels, signal computation), icons, OUI database, channels per country |
| [Metrolist](https://github.com/MetrolistGroup/Metrolist) | GPL-3.0 | KMP structure, CI workflows, desktop packaging, segmented list shape, Flex font |
| [WaveScope](https://github.com/yurividal/WaveScope) © 2026 WaveScope Contributors | MIT | Analysis ideas (the MIT text must stay with any copied code) |
| [wifi-heatmapper](https://github.com/hnykda/wifi-heatmapper) © 2024 Daniel Hnyk | MIT | Heatmap concept and algorithm (MIT text to keep) |
| Material Symbols / Material Design Icons © Google | Apache-2.0 | Vector icons (`licenses/Apache-2.0.txt`) |

## Signalio's licence

Files written for Signalio carry the GPL-3.0-or-later header. Some files are derived from Metrolist,
published under the **GPL-3.0**: for those files the "or later" option cannot be granted. The complete
application is therefore distributed under the **GPL-3.0** (GPL version 3), which is compatible with the
GPL-3.0-or-later (WiFiAnalyzer) and MIT sources above. Every derived file keeps its original copyright
header.

## MIT texts
See `licenses/WaveScope-MIT.txt` and `licenses/wifi-heatmapper-MIT.txt`.

## Fonts
| Resource | Licence |
|---|---|
| Inter (The Inter Project Authors) | SIL OFL 1.1 (`licenses/Inter-OFL.txt`) |
| Maple Mono (subframe7536), also used by the website | SIL OFL 1.1 (`licenses/MapleMono-OFL.txt`) |
| Google Sans Flex (Metrolist's `wrapped_flex.ttf`, copied as `flex_regular.ttf`) | SIL OFL 1.1 (`licenses/GoogleSansFlex-OFL.txt`) |

## Libraries
| Library | Licence |
|---|---|
| Kotlin, kotlinx (coroutines, serialization, datetime) | Apache-2.0 |
| Compose Multiplatform, Material 3, AndroidX (core, activity, WorkManager) | Apache-2.0 |
| Koin, Coil, Compose Shimmer, Multiplatform Settings, Timber | Apache-2.0 |
| MaterialKolor, FileKit | MIT |

## Data and map backgrounds
| Resource | Licence / terms |
|---|---|
| Vendor (OUI) database (WiFiAnalyzer `data.txt`) | GPL-3.0+ |
| "Map" background: OpenStreetMap tiles © OpenStreetMap contributors | ODbL 1.0, attribution shown on the map, [tile usage policy](https://operations.osmfoundation.org/policies/tiles/) followed (identified User-Agent, cache) |
| "Satellite" background: Esri World Imagery (Esri, Maxar, Earthstar Geographics) | Esri terms of use, attribution shown on the map. To check before any wide distribution (see CHANGELOG). |

## Notes on additions
The new vector icons, sharing / export, sorting / search, detailed history, latency, comparison and
connection log are original Signalio code (GPL-3.0). No code from other MIT / GPL projects
(wifi-analyzer-pro, WiFi-Analyzer .NET) was copied: they only inspired parts of the interface.
