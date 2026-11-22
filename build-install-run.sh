#!/usr/bin/env bash
#
# MoniTracker — build, install, and run on the phone.
#
# Usage:
#   ./build-install-run.sh            # debug build (fast, debuggable)
#   ./build-install-run.sh test       # debug build + unit tests
#   ./build-install-run.sh release    # R8 release, signed with the debug keystore
#
# Environment overrides:
#   JAVA_HOME     JDK 17 (defaults to /usr/lib/jvm/java-17-openjdk-amd64)
#   ANDROID_SERIAL  pick a specific device when several are connected
#   APKSIGNER     path to apksigner (release mode only)
#
set -euo pipefail

cd "$(dirname "$0")"

export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-17-openjdk-amd64}"
MODE="${1:-debug}"
PACKAGE="com.monitracker.app"
ACTIVITY="$PACKAGE/.MainActivity"

case "$MODE" in
    debug)
        echo "==> Building debug APK"
        ./gradlew :app:assembleDebug --console=plain
        APK="app/build/outputs/apk/debug/app-debug.apk"
        ;;
    test)
        echo "==> Building debug APK + running unit tests"
        ./gradlew :app:assembleDebug :app:testDebugUnitTest --console=plain
        APK="app/build/outputs/apk/debug/app-debug.apk"
        ;;
    release)
        echo "==> Building release APK (R8 + resource shrinking)"
        ./gradlew :app:assembleRelease --console=plain

        APKSIGNER="${APKSIGNER:-$HOME/Android/Sdk/build-tools/34.0.0/apksigner}"
        if [ ! -x "$APKSIGNER" ]; then
            APKSIGNER="$(command -v apksigner || true)"
        fi
        if [ -z "$APKSIGNER" ] || [ ! -x "$APKSIGNER" ]; then
            echo "ERROR: apksigner not found. Set APKSIGNER=/path/to/apksigner." >&2
            exit 1
        fi

        mkdir -p /tmp/opencode
        APK="/tmp/opencode/monitracker-release-signed.apk"
        echo "==> Signing release with the local debug keystore"
        "$APKSIGNER" sign \
            --ks "$HOME/.android/debug.keystore" \
            --ks-pass pass:android \
            --key-pass pass:android \
            --ks-key-alias androiddebugkey \
            --out "$APK" \
            app/build/outputs/apk/release/app-release-unsigned.apk
        ;;
    *)
        echo "Usage: $0 [debug|test|release]" >&2
        exit 1
        ;;
esac

# --- Pick a connected phone ------------------------------------------------

adb start-server >/dev/null 2>&1 || true
SERIAL="${ANDROID_SERIAL:-$(adb devices | awk 'NR > 1 && $2 == "device" { print $1; exit }')}"
if [ -z "$SERIAL" ]; then
    echo "ERROR: no Android device connected." >&2
    adb devices
    exit 1
fi
ADB=(adb -s "$SERIAL")

echo "==> Installing on $SERIAL"
"${ADB[@]}" install -r "$APK"

echo "==> Launching $ACTIVITY"
"${ADB[@]}" shell am force-stop "$PACKAGE" || true
"${ADB[@]}" shell am start -n "$ACTIVITY"

SIZE=$(stat -c%s "$APK" 2>/dev/null || stat -f%z "$APK")
printf '==> Done: %s (%.2f MB)\n' "$APK" "$(awk "BEGIN { print $SIZE / 1048576 }")"
