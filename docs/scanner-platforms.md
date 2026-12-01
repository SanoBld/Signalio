# Scanner platforms

Each platform implements `WifiScanner` (`shared/src/*/kotlin/app/signalio/data/scanner`). Scans never run
closer than 250 ms apart, and stop while the app is in the background when "pause in background" is on.

## Android

- Source: `WifiManager.startScan()` and `getScanResults()`, with `SCAN_RESULTS_AVAILABLE_ACTION`.
- Permissions: `ACCESS_FINE_LOCATION` (and `NEARBY_WIFI_DEVICES` on Android 13+). Android requires
  location for Wi-Fi scanning; Signalio neither stores nor sends the position.
- Throttling: Android limits apps to 4 scans per 2 minutes in the foreground unless "Wi-Fi scan throttling"
  is turned off in the developer options. Faster refresh rates then reuse the latest results.
- Connection details (link speed, IP, gateway, DNS) come from `WifiInfo` and `DhcpInfo`.

## Windows

- Source: `netsh wlan show networks mode=bssid` for nearby networks and `netsh wlan show interfaces` for
  the connection, run in parallel.
- Windows only refreshes the list every few seconds; very fast refresh rates show the same results.
- Recent Windows versions may require location to be enabled for apps to list networks.
- Gateway (latency tool): `route print -4 0.0.0.0`, lowest metric.

## Linux

- Source: `nmcli -t -f IN-USE,SSID,BSSID,FREQ,SIGNAL,SECURITY,RATE dev wifi list --rescan yes`.
- Requires NetworkManager. `nmcli` reports signal as 0-100 %, converted to an estimated dBm.
- Gateway: `ip route show default`.

## macOS

- Source: the `airport -s` tool when present; on macOS 14.4 and later, where Apple removed it,
  `system_profiler SPAirPortDataType -json`.
- `system_profiler` gives no BSSID, so a stable identifier is derived from the network name and channel.
- Without the Location permission for the app, macOS may show network names as "<redacted>".
- Gateway: `route -n get default`.

## Latency probes

`Pinger` runs the system `ping` once per probe (`-n 1 -w` on Windows, `-c 1 -W` elsewhere) and reads the
round-trip time from any localized output. When the system `ping` cannot run (some Android devices), it
times a TCP connection to ports 53, 80 or 443 instead; a refused connection still measures the latency.
