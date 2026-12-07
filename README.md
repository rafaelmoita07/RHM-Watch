# RHM WATCH FACES

Android + Wear OS companion project for 16 RHM Watch Face Format modules, targeting the Samsung Galaxy Watch 7 test device.

**Source version:** v0.6.0

## Modules

- Phone companion app (`phone`)
- Wear OS receiver (`wear`)
- 16 watch-face modules: Red Phantom, Carbon Race, Royal Gold, Marine Blue, Forest Green, Titanium Pro, Pulse Runner, Midnight Classic, Pure Time, MonoLine, Cyber Blue, Aurora, Diamond Black, Field Ops, Neon Grid and Tactical Pro.

## Build

Use Android Studio with JDK 17 and Android SDK 36. Open this folder as a Gradle project. The GitHub Actions workflow builds debug variants of the phone, Wear component and all 16 face modules.

## Important validation status

A successful debug build does not mean Watch Face Push validation has passed. Official validation and token extraction are handled by `docs/BUILD_VALIDATE_ALL_FACES.ps1` and require the private local setup described in `docs/IMPLEMENTATION_STATUS.md`.

## Updates

In v0.6.0, the phone app transfers APKs bundled in its assets to the paired watch through the Wearable Data Layer. The GitHub remote-update downloader is not implemented yet; see `updates/README.md` and `docs/GITHUB_IMPORT_AND_RELEASES.md`.

## Security

Never commit `local.properties`, signing keystores, passwords, validation tokens or private credentials.
