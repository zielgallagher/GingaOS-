#!/usr/bin/env bash
set -euo pipefail
# Requires JDK 17, Android SDK, and Gradle 8.9 on PATH.
gradle assembleDebug
printf '\nAPK: app/build/outputs/apk/debug/app-debug.apk\n'
