# Security Policy

## Supported versions

Only the latest release receives fixes. The app tells you when a new version is out
(Settings › Updates).

## Reporting a vulnerability

Please do not open a public issue. Report it privately through
[GitHub Security Advisories](https://github.com/SanoBld/Signalio/security/advisories/new), with the
affected version, the platform and the steps to reproduce.

You will get an answer as soon as possible; a fix is released before the details are made public.

## What Signalio sends over the network

Signalio has no account and no usage statistics. It only connects for:
- the speed test (the server you choose);
- latency probes (your router and `1.1.1.1`), while the Latency tool runs;
- map tiles (OpenStreetMap or Esri), when a map background is enabled;
- an approximate location from the IP address (`ipwho.is`) on desktop, while the heatmap is open;
- the update check (GitHub API), which can be turned off in Settings › Updates.
