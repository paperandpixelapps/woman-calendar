#!/bin/bash
# Build the signed Google Play AAB (STORE variant, targetSdk 36) without Gradle:
#   build.sh (javac -> d8 -> aapt2) -> aapt2 --proto-format -> bundletool
#   build-bundle -> jarsigner with the release key.
#
# Environment:
#   TOOLCHAIN            Folder with sdk/ (platforms/android-36,
#                        build-tools/36.1.0), bundletool-all-*.jar and
#                        optionally jdk-17.0.21.1+2. Default:
#                        ~/workspace/android-toolchain.
#   BUNDLETOOL_JAR       Official bundletool jar (default: from TOOLCHAIN).
#   KEYSTORE_PROPERTIES  Release keystore.properties (passwords/alias).
#   KEYSTORE_FILE        Release keystore.
#                        Both default to ./keystore.properties and
#                        ./release.keystore in this folder (never committed).
#   OUT_AAB              Output path (default ./woman-calendar-1.6.6-play.aab).
set -euo pipefail
cd "$(dirname "$0")"

TOOLCHAIN="${TOOLCHAIN:-$HOME/workspace/android-toolchain}"
SDK="$TOOLCHAIN/sdk"
BT="$SDK/build-tools/36.1.0"
ANDROID_JAR="$SDK/platforms/android-36/android.jar"
BUNDLETOOL_JAR="${BUNDLETOOL_JAR:-$TOOLCHAIN/bundletool-all-1.18.3.jar}"
KEYSTORE_PROPERTIES="${KEYSTORE_PROPERTIES:-$PWD/keystore.properties}"
KEYSTORE_FILE="${KEYSTORE_FILE:-$PWD/release.keystore}"
OUT_AAB="${OUT_AAB:-$PWD/woman-calendar-1.6.6-play.aab}"
export TOOLCHAIN KEYSTORE_PROPERTIES KEYSTORE_FILE
if [ -z "${JAVA_HOME:-}" ] && [ -d "$TOOLCHAIN/jdk-17.0.21.1+2" ]; then
  JAVA_HOME="$TOOLCHAIN/jdk-17.0.21.1+2"
fi
if [ -n "${JAVA_HOME:-}" ]; then
  export JAVA_HOME
  export PATH="$JAVA_HOME/bin:$PATH"
fi
for p in "$ANDROID_JAR" "$BT/aapt2" "$BUNDLETOOL_JAR" "$KEYSTORE_PROPERTIES" "$KEYSTORE_FILE"; do
  if [ ! -e "$p" ]; then echo "Missing: $p" >&2; exit 1; fi
done

echo "== STORE APK (also produces dex + compiled resources) =="
STORE=1 OUT_APK="$PWD/build/woman-calendar-store.apk" ./build.sh

echo "== proto-format resources for the bundle =="
"$BT/aapt2" link --proto-format -o build/base-proto.apk -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml build/compiled_res/*.flat

echo "== stage base module =="
rm -rf build/bundle && mkdir -p build/bundle/base/manifest build/bundle/base/dex
(cd build/bundle/base && unzip -q ../../base-proto.apk)
# bundletool wants the proto manifest at manifest/AndroidManifest.xml,
# dex under dex/, resources.pb and res/ at the module root.
mv build/bundle/base/AndroidManifest.xml build/bundle/base/manifest/AndroidManifest.xml
cp build/dex/classes.dex build/bundle/base/dex/classes.dex
(cd build/bundle/base && zip -q -r ../base.zip manifest dex res resources.pb)

echo "== bundletool build-bundle =="
java -jar "$BUNDLETOOL_JAR" build-bundle \
  --modules=build/bundle/base.zip \
  --output=build/unsigned.aab --overwrite

echo "== sign AAB with the release key (in place, values never printed) =="
# shellcheck disable=SC1090
source "$KEYSTORE_PROPERTIES"
export KEYSTORE_PASSWORD KEY_PASSWORD
jarsigner -keystore "$KEYSTORE_FILE" \
  -storepass:env KEYSTORE_PASSWORD -keypass:env KEY_PASSWORD \
  -signedjar "$OUT_AAB" build/unsigned.aab "$KEY_ALIAS" >/dev/null
unset KEYSTORE_PASSWORD KEY_PASSWORD

echo "== verify =="
jarsigner -verify "$OUT_AAB" >/dev/null && echo "jarsigner: OK"
java -jar "$BUNDLETOOL_JAR" validate --bundle="$OUT_AAB" && echo "bundletool validate: OK"
ls -lh "$OUT_AAB"
sha256sum "$OUT_AAB"
echo "AAB: $OUT_AAB"
