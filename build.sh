#!/bin/bash
# Build woman-calendar.apk without Gradle: javac -> d8 -> aapt2 -> zipalign -> apksigner
set -euo pipefail
cd "$(dirname "$0")"

TOOLCHAIN="${TOOLCHAIN:-$HOME/workspace/android-toolchain}"
export JAVA_HOME="${JAVA_HOME:-$TOOLCHAIN/jdk-17.0.21.1+2}"
ANDROID_JAR="$TOOLCHAIN/sdk/platforms/android-34/android.jar"
BT="$TOOLCHAIN/sdk/build-tools/34.0.0"
export PATH="$JAVA_HOME/bin:$PATH"

OUT_APK="${OUT_APK:-$HOME/workspace/your_files/woman-calendar/woman-calendar.apk}"
mkdir -p build/classes build/dex "$(dirname "$OUT_APK")"

if [ ! -f res/mipmap-mdpi/ic_launcher.png ]; then
  echo "== generate launcher icons =="
  python3 tools/generate_icons.py
fi

echo "== compile resources =="
rm -rf build/compiled_res && mkdir -p build/compiled_res
"$BT/aapt2" compile --dir res -o build/compiled_res
"$BT/aapt2" link -o build/unsigned.apk -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml build/compiled_res/*.flat

echo "== compile java =="
find src -name '*.java' > build/sources.txt
javac -encoding UTF-8 -source 17 -target 17 -cp "$ANDROID_JAR" -d build/classes @build/sources.txt

echo "== dex =="
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output build/dex \
  $(find build/classes -name '*.class')

echo "== package =="
cp build/unsigned.apk build/with-dex.apk
(cd build/dex && zip -q ../with-dex.apk classes.dex)
"$BT/zipalign" -f 4 build/with-dex.apk build/aligned.apk

echo "== sign =="
if [ -f keystore.properties ] && [ -f release.keystore ]; then
  # Release signing. Keystore passwords are in keystore.properties
  # (keep both files safe and never commit them — see .gitignore).
  # shellcheck disable=SC1091
  source ./keystore.properties
  KS_FILE=release.keystore
else
  # Fresh clone without the release key: fall back to a local debug keystore
  # so the project still builds. Updates to an installed release build
  # require the original release key.
  echo "WARNING: release keystore not found, signing with a local debug key"
  KS_FILE=build/debug.keystore
  KEY_ALIAS=debug
  KEYSTORE_PASSWORD=android
  KEY_PASSWORD=android
  if [ ! -f "$KS_FILE" ]; then
    keytool -genkeypair -keystore "$KS_FILE" -alias "$KEY_ALIAS" \
      -keyalg RSA -keysize 2048 -validity 10000 \
      -storepass "$KEYSTORE_PASSWORD" -keypass "$KEY_PASSWORD" \
      -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
  fi
fi
"$BT/apksigner" sign --ks "$KS_FILE" \
  --ks-key-alias "$KEY_ALIAS" \
  --ks-pass "pass:$KEYSTORE_PASSWORD" \
  --key-pass "pass:$KEY_PASSWORD" \
  --out "$OUT_APK" build/aligned.apk

echo "== verify =="
"$BT/apksigner" verify --verbose --print-certs "$OUT_APK"
"$BT/aapt2" dump badging "$OUT_APK"
ls -lh "$OUT_APK"
echo "APK: $OUT_APK"
