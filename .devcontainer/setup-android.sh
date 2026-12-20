#!/usr/bin/env bash
# يثبّت أدوات Android SDK داخل الـ Codespace حتى يعمل ./gradlew assembleDebug مباشرة.
set -euo pipefail

SDK_ROOT="${ANDROID_SDK_ROOT:-/usr/local/android-sdk}"
CMDLINE_TOOLS_VERSION="11076708"

if [ ! -x "$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager" ]; then
  echo "==> تنزيل Android command line tools"
  sudo mkdir -p "$SDK_ROOT/cmdline-tools"
  cd /tmp
  curl -sSL -o cmdline-tools.zip \
    "https://dl.google.com/android/repository/commandlinetools-linux-${CMDLINE_TOOLS_VERSION}_latest.zip"
  sudo unzip -q cmdline-tools.zip -d "$SDK_ROOT/cmdline-tools"
  sudo mv "$SDK_ROOT/cmdline-tools/cmdline-tools" "$SDK_ROOT/cmdline-tools/latest"
fi

export JAVA_HOME="${JAVA_HOME:-/usr/local/sdkman/candidates/java/current}"
yes | "$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager" --licenses > /dev/null 2>&1 || true
"$SDK_ROOT/cmdline-tools/latest/bin/sdkmanager" \
  "platform-tools" "platforms;android-35" "build-tools;35.0.0" > /dev/null

echo "sdk.dir=$SDK_ROOT" > "$(dirname "$0")/../local.properties"
echo "==> Android SDK جاهز في $SDK_ROOT"
