#!/usr/bin/env bash
set -euo pipefail

APP_NAME="Snacks Scheduler"
DMG_OUTPUT_DIR="build/compose/binaries/main/dmg"
REQUIRED_JAVA_VERSION=17

red()   { printf "\033[1;31m%s\033[0m\n" "$*"; }
green() { printf "\033[1;32m%s\033[0m\n" "$*"; }
bold()  { printf "\033[1m%s\033[0m\n" "$*"; }

step=0
step() { step=$((step + 1)); bold "[$step] $*"; }

cd "$(dirname "$0")"

# --- Pre-flight checks ---

step "Checking prerequisites"

if ! command -v java &>/dev/null; then
    red "Error: java is not installed or not on PATH."
    echo "Install JDK $REQUIRED_JAVA_VERSION+ (https://adoptium.net) and try again."
    exit 1
fi

java_version=$(java -version 2>&1 | head -1 | sed -E 's/.*"([0-9]+).*/\1/')
if [ "$java_version" -lt "$REQUIRED_JAVA_VERSION" ]; then
    red "Error: JDK $REQUIRED_JAVA_VERSION+ is required (found JDK $java_version)."
    exit 1
fi

green "JDK $java_version detected — OK"

# --- Clean ---

step "Cleaning previous build artifacts"
./gradlew clean --quiet

# --- Build ---

step "Compiling the application"
./gradlew jar --quiet
green "Build successful"

# --- Package DMG ---

step "Creating macOS DMG installer"
./gradlew packageDmg --quiet

dmg_file=$(find "$DMG_OUTPUT_DIR" -name "*.dmg" -type f 2>/dev/null | head -1)

if [ -z "$dmg_file" ]; then
    red "Error: DMG file was not found in $DMG_OUTPUT_DIR"
    exit 1
fi

dmg_size=$(du -h "$dmg_file" | cut -f1)

echo ""
green "=========================================="
green " Installer created successfully!"
green "=========================================="
echo ""
bold " App:      $APP_NAME"
bold " Format:   macOS DMG"
bold " Size:     $dmg_size"
bold " Location: $dmg_file"
echo ""
