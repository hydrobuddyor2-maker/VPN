# ALI VPN — capability inventory and development contract
Date: 2026-12-18. Baseline: Hiddify 5.9.15 dev, hiddify-base.
Evidence: repository README.md, pubspec.yaml, lib/core/preferences/general_preferences.dart, lib/core/router/bottom_sheets/widgets/quick_settings_modal.dart; owner screenshots and reported phone tests. This is a preliminary inventory, not an exhaustive native-core audit.

## Existing capabilities
- Phone-confirmed: Psiphon connection and access to some blocked sites. Aether connected UI; WARP MASQUE and WG routes returned latency results. Actual exit country and service access per route unverified.
- README-supported protocols: VLESS, VMess, Trojan, REALITY, Shadowsocks, Hysteria2, TUIC, WireGuard, SSH, AnyTLS, VLESS encryption. Free WARP and Psiphon profiles. sing-box and Xray features.
- Upstream credits mention AmneziaWG, Mieru, XHTTP, SDNS, mKCP, Sudoku, Bond, DNSCrypt, DNSTT, VayDNS, MasterDNS, Soar, GooseRelay, TrustTunnel, Tailscale, Tor, uTLS, TLS fragmentation, WARP scanner, call tunnel, simple-obfs, WireGuard noise. Credits alone do not prove inclusion or runtime availability in this APK.
- Route management visible in screenshots: lowest and round-robin balancers, manual selection, latency tests, healthy/failed/pending counters, sleeping routes, wake/retest, top-five and region filters, sorting by name/latency/usage/upload/download. Sort options do not prove throughput measurements were completed.
- Quick settings: VPN/proxy modes, LAN sharing, extra security and proxy unblocker with WARP/Psiphon/disabled choices, configuration.
- Preferences verified in source: auto IP check default true; per-app include/exclude and regional automatic selection; dynamic notifications; active new profile; beta updates; crash reports; log ring size/level/category; WARP and Psiphon consent; reduced animations default true; sleeping routes hidden by default. Always-on preference is iOS-only per source comment; Android lockdown not verified.
- Profiles: manual, QR, file, clipboard (UI); sing-box, V2Ray links/base64, Clash/Clash Meta, subscription auto-update and remaining days/data (README).
- README: Android/TV, iOS, Windows, macOS, Linux, CLI, 30 languages, dark/light themes, ad-free. Only Android baseline tested.
- Settings screens: general, routing, DNS, inbound, TLS tricks, logs, about.
- Phone observations: initial 15 routes: 5 healthy, 5 failed, 5 pending; reported MASQUE Auto 149ms, US 154ms, GB 170ms, WG GB 177ms, WG Auto 189ms, sleeping WARP US 348ms. Later MASQUE US 123ms, Auto 130ms, GB 144ms, WG NL 160ms. Measurements vary. Labels/flags are not verified exit locations.

## Simplification contract
Preserve working native engine and existing balancers, probes, consent, profile imports and advanced settings. Do not duplicate functionality. Default to one-tap VPN after explicit Android permission and provider consent; keep LAN sharing off unless requested. Hide technical controls and sleeping routes, retain access in advanced settings. Prefer existing lowest selector where verified appropriate; do not assume latency equals actual service access. Investigate existing IP check and route health APIs before adding any new code. Existing independent route_quality.dart is not integrated; assess reuse or removal rather than creating a parallel selector. Keep only status, connection button, verified exit region (if available), and simple quality indicator on home. Avoid collecting sensitive logs or credentials. Preserve upstream license and attribution.

## Open verification
Full native protocol inventory, actual route-level exit IP and service reachability, Android VPN default and permission flow, first-run free profile provisioning, reconnect/lockdown behavior, DNS/IPv6 leaks, throughput and battery, latest simplified build and install, stable APK signing. No guarantee of service availability or country selection. Do not mark any of these complete without evidence.
