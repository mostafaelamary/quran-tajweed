#!/usr/bin/env bash
# يثبّت JDK 17 (إن لم يكن موجوداً) و Android SDK داخل الـ Codespace
# حتى يعمل ./gradlew assembleDebug مباشرة بعد إنشاء الـ Codespace.
set -euo pipefail

SDK_ROOT="${ANDROID_SDK_ROOT:-/usr/local/android-sdk}"
CMDLINE_TOOLS_VERSION="11076708"

if ! command -v java >/dev/null 2>&1; then
  echo "==> installing JDK 17"
  sudo apt-get update -qq
  sudo apt-get install -y -qq openjdk-17-jdk-headless unzip
fi

if [ -z "${JAVA_HOME:-}" ]; then
  JAVA_BIN="$(readlink -f "$(command -v java)")"
  export JAVA_HOME="$(dirname "$(dirname "$JAVA_BIN")")"
fi

if [ ! -x "$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager" ]; then
  echo "==> downloading Android command line tools"
  cd /tmp
  curl -fsSL -o cmdline-tools.zip \
    "https://dl.google.com/android/repository/commandlinetools-linux-${CMDLINE_TOOLS_VERSION}_latest.zip"
  sudo mkdir -p "$SDK_ROOT/cmdline-tools"
  sudo unzip -q cmdline-tools.zip -d "$SDK_ROOT/cmdline-tools"
  sudo mv "$SDK_ROOT/cmdline-tools/cmdline-tools" "$SDK_ROOT/cmdline-tools/latest"
fi

yes | "$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager" --licenses > /dev/null 2>&1 || true
"$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager" \
  "platform-tools" "platforms;android-35" "build-tools;35.0.0" > /dev/null

echo "sdk.dir=$SDK_ROOT" > "$(cd "$(dirname "$0")/.." && pwd)/local.properties"
echo "==> Android SDK ready at $SDK_ROOT (JAVA_HOME=$JAVA_HOME)"
