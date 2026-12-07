# GitHub import and release workflow

## Current v0.6.0 contents

This source tree contains the phone companion, Wear OS receiver, 16 Watch Face Format modules, the validation script, and Gradle wrapper.

## CI

`.github/workflows/android-ci.yml` builds debug variants of the phone app, Wear component, and all 16 face modules. It uploads the resulting debug APKs as a GitHub Actions artifact. This is a compilation check, not official Watch Face Push validation.

## Release validation

The existing PowerShell script `docs/BUILD_VALIDATE_ALL_FACES.ps1` requires the user's local `local.properties`, Android SDK/Gradle environment, and Google validator JAR. It compiles the 16 Release face packages, validates them, extracts the individual validation tokens, then updates local properties and copies APKs into phone assets only after all validations pass.

The local properties file and signing keystore must remain private and must never be committed.

## Current update architecture

The current v0.6.0 phone app reads each face APK from bundled assets and sends it to the paired watch using the Wearable Data Layer. The Wear app receives the package and calls the Watch Face Push API. A GitHub-hosted remote update client/manifest downloader is not yet implemented; `updates/README.md` documents this explicitly.

## First-time installation

Install the companion phone APK on Android and the Wear component APK on the watch for initial setup. After pairing, the phone app acts as the transfer bridge. No PC connection is needed for routine face transfers once the apps are installed.
