## Unreleased

- Settings: backup / restore (JSON), clear speed history.
- Heatmap: floor plan import with real-scale calibration, zoom/pan, per-AP view from one survey, coverage view with threshold, stats, SVG / CSV (all APs) / project export.
- Exports: UTC + epoch timestamps, UTF-8 BOM for CSV, speed history JSON, PDF no longer truncates lines and has page numbers.
- Device page: adapter rows no longer squeezed by the info button.
- macOS 14.4+: Wi-Fi scan fallback via `system_profiler` (the `airport` tool was removed by Apple).

# Changelog

## [Unreleased]
- Nouveaux outils : Latence (ping continu vers la box et vers Internet, gigue, pertes, note), Comparer (référence avant / après, écart de chaque réseau, export CSV), Journal de connexion (changements de borne, coupures, changements de canal, signal faible, export CSV).
- Bureau : barre de titre refaite (logo, réseau connecté en direct, boutons natifs, pastilles sur macOS, barre atténuée quand la fenêtre n'a pas le focus), plein écran F11 / Échap avec barre qui réapparaît en haut, bords de redimensionnement seulement quand la fenêtre est flottante, agrandissement par le système pris en compte.
- Site : pages Versions et Pushs, compteurs (favoris, dernière version, téléchargements), 7 langues dont l'arabe, dessins ASCII en lettres et chiffres.
- Code : commentaires restants traduits en anglais.
- Mises à jour : nouvelle page Réglages › Mises à jour (version installée, dernière version, notes, téléchargement du bon fichier pour Android, Windows, macOS, Linux deb/rpm), bandeau dans l'app, pastille sur l'onglet Réglages et notification système (Android, Windows/macOS/Linux) une fois par version. Recherche automatique au démarrage puis toutes les 12 h, option bêta, « ignorer cette version ».
- Version unique : `appVersion` dans `gradle.properties` (ou le tag `v*` en CI) alimente l'app Android, le desktop et le vérificateur de mises à jour.
- Mémoire : cache de tuiles de carte en LRU limité à 64 tuiles (~16 Mo au lieu de ~75 Mo) et vidé en arrière-plan / sur `onTrimMemory` ; base OUI en tableaux triés (~320 Ko au lieu de ~3,5 Mo) ; plan d'étage affiché plafonné à 4096 px ; desktop : réglages JVM pour petite empreinte (SerialGC, en-têtes compacts, restitution du tas) et libération à la réduction de la fenêtre. Mesuré : ~395 → ~296 Mo de mémoire privée au repos sur Windows.
- Site web (GitHub Pages) dans `site/`.
- Bureau : barre de titre intégrée au thème de l'app (suit couleur d'accent et mode clair/sombre), couleurs du système (Windows, macOS, GNOME, KDE) lues au démarrage et au retour de focus, onglets de la rail latérale centrés verticalement.
- Réglages › Analyse : fréquence d'actualisation de « Instantané » à 5 min (puces + curseur), pause automatique quand l'app est réduite ou en arrière-plan.
- Petits « i » avec le détail technique (signal, canal, largeur, sécurité, fréquence d'actualisation…) pour garder les écrans lisibles.
- Économie de batterie : vagues des barres de signal statiques (plus de redessin à chaque image), commandes système lancées hors du thread appelant, plancher de 250 ms entre deux analyses.
- Canaux autorisés par pays (porté de WiFiAnalyzer) : nouvelle vue « Pays » dans Canaux (2,4 / 5 / 6 GHz par largeur de canal) et réglage du pays dans Analyse.
- Nouveau logo dans le style Google Workspace (trois bandes bleu / vert / jaune en aplats dégradés, sans ombre) ; icônes Android, desktop (PNG, ICO, ICNS) et fastlane régénérées par `scripts/generate-icons.py`.
- Réglages › Mon appareil : fabricant, modèle, système, processeur, carte graphique, RAM, stockage, écran, batterie, capacités Wi-Fi (Android), et toutes les cartes réseau (Ethernet, Wi-Fi…) avec état, débit de liaison, MAC, adresses IP et pilote. Boutons Actualiser et Copier/Partager.
- Bureau : modules `java.management` et `jdk.management` ajoutés au runtime empaqueté pour la lecture de la mémoire.
- Design Material 3 Expressive : boutons et cartes qui se déforment à l'appui, sélecteurs en groupes de boutons connectés (Canaux, fond de carte, unités), chips en boutons à bascule, formes « cookie » sur les icônes.
- Nouvelles icônes d'onglets : carte (Carte thermique) et compteur de vitesse (Débit).
- Réglages refondus : accueil par catégories, page Apparence dédiée, pages Unités, Analyse, Débit, Données, À propos, page des licences open source.
- Nouvelles options : réduire les animations, cartes réseau compactes, afficher le fabricant, historique des tests, fond de carte par défaut (mémorisé).
- Écran Débit : jauge avec graduations et tête lumineuse, halo cookie animé, cartes Download/Upload en direct, note de qualité.
- Licences : textes Apache-2.0 et Google Sans Flex (OFL) ajoutés, lien WaveScope corrigé, mention GPL-3.0 pour le travail dérivé de Metrolist.
- À vérifier : les conditions d'Esri pour l'imagerie satellite avant une large distribution.
- Scanners Android/Windows/Linux/macOS, écran Réseaux, analyse de canaux.
- Squelette initial du projet.
