#!/usr/bin/env bash
# 构建 Cam4K Hook APK
# 用法: ANDROID_JAR=/path/android.jar BUILD_TOOLS=/path/build-tools bash build.sh
set -e
ANDROID_JAR=${ANDROID_JAR:?set ANDROID_JAR to android.jar}
BUILD_TOOLS=${BUILD_TOOLS:?set BUILD_TOOLS to build-tools dir}
ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"

rm -rf build
mkdir -p build/classes build/dex

javac --release 8 -d build/classes $(find src -name '*.java')
"$BUILD_TOOLS/d8" --min-api 21 --output build/dex build/classes/com/dsh/cam4k/*.class

aapt package -f -M AndroidManifest.xml -A assets -I "$ANDROID_JAR" -F build/unsigned.apk
(cd build/dex && zip -q ../unsigned.apk classes.dex)

if [ ! -f build/debug.keystore ]; then
  keytool -genkeypair -keystore build/debug.keystore -alias cam4k \
    -storepass android -keypass android -keyalg RSA -keysize 2048 -validity 1000 \
    -dname "CN=Cam4K" >/dev/null 2>&1
fi

"$BUILD_TOOLS/apksigner" sign --ks build/debug.keystore \
  --ks-pass pass:android --key-pass pass:android \
  --out build/cam4k.apk build/unsigned.apk
"$BUILD_TOOLS/apksigner" verify build/cam4k.apk
echo "built: $ROOT/build/cam4k.apk"
