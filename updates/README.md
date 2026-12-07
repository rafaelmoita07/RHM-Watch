# RHM update channel — not yet active

The companion app currently bundles watch-face APKs in its assets and forwards them to the watch over the Wearable Data Layer. This directory is reserved for a future remote update manifest.

A manifest alone does not enable automatic updates. The Android companion app still needs code to fetch a signed/verified manifest, download compatible APK assets, verify checksums and version compatibility, and transfer them to the watch. That implementation is not present in v0.6.0.

Do not publish validation tokens, signing keys, passwords, or `local.properties` here.
