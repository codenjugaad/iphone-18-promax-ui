#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "$0")" && pwd)"
SDK="${ANDROID_HOME:-/opt/android-sdk}"
BUILD_TOOLS="$SDK/build-tools/35.0.0"
PLATFORM="$SDK/platforms/android-35/android.jar"

BUILD_DIR="$PROJECT_DIR/build"
GEN_DIR="$BUILD_DIR/gen"
OBJ_DIR="$BUILD_DIR/obj"
DEX_DIR="$BUILD_DIR/dex"
KEYSTORE="$PROJECT_DIR/iphone18-ui.jks"
OUT_APK="$PROJECT_DIR/iPhone18ProMaxUI.apk"

echo "[1/7] Cleaning build directory..."
rm -rf "$BUILD_DIR"
mkdir -p "$GEN_DIR" "$OBJ_DIR" "$DEX_DIR"

echo "[2/7] Compiling Android resources with aapt2..."
"$BUILD_TOOLS/aapt2" compile --dir "$PROJECT_DIR/res" -o "$BUILD_DIR/res.zip"

echo "[3/7] Linking resources & generating R.java..."
"$BUILD_TOOLS/aapt2" link \
  -o "$BUILD_DIR/unsigned.apk" \
  -I "$PLATFORM" \
  --manifest "$PROJECT_DIR/AndroidManifest.xml" \
  --java "$GEN_DIR" \
  --auto-add-overlay \
  "$BUILD_DIR/res.zip"

echo "[4/7] Compiling Java sources..."
mapfile -t JAVA_FILES < <(find "$PROJECT_DIR/src" "$GEN_DIR" -name "*.java")
javac --release 8 -Xlint:-options \
  -classpath "$PLATFORM" \
  -d "$OBJ_DIR" \
  "${JAVA_FILES[@]}"

echo "[5/7] Building classes.dex with d8..."
mapfile -t CLASS_FILES < <(find "$OBJ_DIR" -name "*.class")
"$BUILD_TOOLS/d8" \
  --min-api 24 \
  --lib "$PLATFORM" \
  --output "$DEX_DIR" \
  "${CLASS_FILES[@]}"

echo "[6/7] Packaging & zipaligning APK..."
cp "$BUILD_DIR/unsigned.apk" "$BUILD_DIR/with_dex.apk"
(cd "$DEX_DIR" && zip -q "$BUILD_DIR/with_dex.apk" classes.dex)
"$BUILD_TOOLS/zipalign" -f -p 4 "$BUILD_DIR/with_dex.apk" "$BUILD_DIR/aligned.apk"

echo "[7/7] Signing & verifying APK..."
if [[ ! -f "$KEYSTORE" ]]; then
  keytool -genkeypair -v \
    -keystore "$KEYSTORE" \
    -storepass iphone18ui \
    -keypass iphone18ui \
    -alias iphone18ui \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=iPhone18ProMaxUI, OU=UI, O=App, L=Local, ST=NA, C=US" >/dev/null 2>&1
fi

"$BUILD_TOOLS/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-pass pass:iphone18ui \
  --key-pass pass:iphone18ui \
  --ks-key-alias iphone18ui \
  --min-sdk-version 21 \
  --v1-signing-enabled true \
  --v2-signing-enabled true \
  --v3-signing-enabled true \
  --out "$OUT_APK" \
  "$BUILD_DIR/aligned.apk"

"$BUILD_TOOLS/apksigner" verify --verbose --print-certs "$OUT_APK"
echo ""
echo "APK built successfully: $OUT_APK"
ls -lh "$OUT_APK"
