# ALI VPN — Phone network diagnostic baseline
Date: 2026-12-18. Device: Samsung Galaxy S24 Ultra SM-S928B, Android 17, Termux aarch64, mobile 4G. Historical observations, not guarantees for other networks or dates. Preserve this baseline; do not repeat tests without a specific regression or changed network. Raw logs not fully available; this is a reconstruction from conversation records.

## Direct connection, VPN off
Cloudflare trace: colo=SOF, http=http/2, loc=IR, tls=TLSv1.3, warp=off, gateway=off. Ping 1.1.1.1 average 52.704 ms, zero loss. IPv6 failed.
Initial HTTPS: GitHub HTTP200 but transfer timed out after 147456 bytes at 10s; Google HTTP301 1.794857s; Cloudflare HTTP301 2.048904s; YouTube and Telegram TCP failed.
System DNS returned 10.10.34.36 for YouTube, Telegram, Instagram and WhatsApp. Direct IP Google DoH https://8.8.8.8/resolve worked; named dns.google and Cloudflare DoH experienced TLS resets. Real IP tests: YouTube 142.251.150.4 TLS reset; Telegram 149.154.167.99 TCP timeout; Instagram 57.144.222.34 TLS reset; WhatsApp 57.144.223.32 TLS reset/timeout. DNS correction alone insufficient.
Python MemoryBIO TCP write chunk tests 0/16/32/64/128/256 bytes, 10ms gaps: all 30 failed. This is not proof against genuine TLS record fragmentation or specialized anti-DPI; kernel may coalesce writes.

## Additional direct HTTPS probes
Host | HTTP | TCP seconds | TLS seconds | observation
---|---|---|---|---
1.1.1.1 | none | .078763 | 0 | timeout 4s
8.8.8.8 | 302 | .133 | .351 | success
protonvpn.com | none | failed | — | failed ~81ms
api.protonvpn.ch | none | 1.287 | 0 | timeout
cloudflare.com | 301 | .229 | .577 | success
github.com | 200 | .242 | 1.934 | transfer timeout 8s after 16384 bytes
www.oracle.com | 403 | .491 | 1.700 | HTTP response, not service access

## HTTP/2 versus QUIC
curl 8.23.0, OpenSSL 3.6.5, nghttp2 1.71, ngtcp2 1.26, nghttp3 1.19; HTTP2/3 supported.
Cloudflare HTTP2 301 TCP1.356602 TLS2.600655 total3.037862; HTTP3 timeout5.006s.
Google HTTP2 200 TCP.265882 TLS.518271 total2.526731; HTTP3 timeout5.006s.
YouTube, Instagram, web.whatsapp.com, telegram.org both modes curl7 immediate failure 30–59ms with system DNS.
Repeat QUIC using direct-IP DoH and curl --http3-only --resolve host:443:ip: Google 142.251.155.119; Cloudflare 104.16.132.229; YouTube 142.251.152.4; Instagram 57.144.222.34; WhatsApp 57.144.223.32. All five timed out ~5.005s. Evidence of impaired QUIC UDP443 on sampled network, not proof all UDP ports or WireGuard fail.

## Existing third-party VPN on
Cloudflare trace colo=SJC loc=US, AS14061 DigitalOcean. Synthetic IP 198.18.0.116 and ~1ms ping; not real server latency. YouTube HTTP301, Telegram HTTP200. IPv6 failed. Exit IP is not ingress or authorized endpoint; protocol unknown. Do not reuse third-party infrastructure without authorization.

## ALI VPN development and installation
0.1 debug APK installed successfully; diagnostic UI showed four sites unavailable, duplicated failed host labels; user reported button/screen navigation issue. No actual tunnel in 0.1.
0.2 WireGuard backend and config import/connect/disconnect implemented; build initially failed checkDebugAarMetadata because AndroidX disabled. Fix commit 7083a833c2774d6e76c687ea3689c9a169933852 enables android.useAndroidX=true. Actual tunnel and subsequent build not verified in this baseline. RouteEvaluator is not yet connected to real transport.
Official Hiddify 5.9.15 ARM64 APK failed installation; previous conversation reported corrupted lib/arm64-v8a/libhiddify-core.so, not independently reverified here. Source ZIP reported intact. Termux git initially failed missing libcrypto.so.4; package upgrade/reinstall fixed git 2.56.1. openssl CLI absent separately; not needed for Git transfer. Hiddify import intended for hiddify-base, main preserved; upload not yet confirmed.

## Engineering decisions and next steps
Prioritize authorized TCP-based VLESS/REALITY candidates; keep UDP transports as fallback, not permanently disabled. Evaluate Hiddify/sing-box/Xray and local ByeDPI (no IP anonymity), Psiphon and WARP where authorized. These are candidates, not confirmed working routes. No server credentials or provisioned endpoints yet. Use secure DNS, real end-to-end connectivity checks, state machine, reconnect, kill switch, protected config storage, and avoid duplicate engines. Verify Android service lifecycle, permissions, signing, ABI and license compliance. Never label tunnel UP as verified internet access. Keep historical tests separate from new regression evidence; only retest when needed to validate a new transport, network change, or fix. No changes to AGRINEST repository Ali.
