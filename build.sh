#!/usr/bin/env bash
# Rakit APK Qwacky untuk Android secara manual, tanpa Gradle dan tanpa pustaka luar.
# Build the Qwacky for Android APK manually, without Gradle and without external libraries.
#
# Syarat / Requirements:
#   - JDK 17 (javac, keytool) — atur lewat JAVA_HOME bila tidak ada di PATH
#   - Android SDK: platform android-34 + build-tools — atur lewat
#     ANDROID_SDK_ROOT (atau ANDROID_HOME)
set -e
cd "$(dirname "$0")"

gagal() { echo "GALAT: $1" >&2; exit 1; }

# --- Java ---
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
  export PATH="$JAVA_HOME/bin:$PATH"
fi
command -v javac >/dev/null 2>&1 || gagal "javac tidak ditemukan. Pasang JDK 17 lalu atur JAVA_HOME ke folder JDK itu."
command -v keytool >/dev/null 2>&1 || gagal "keytool tidak ditemukan. Pastikan JDK 17 terpasang dengan benar."

# --- Android SDK ---
SDK="${ANDROID_SDK_ROOT:-$ANDROID_HOME}"
[ -n "$SDK" ] || gagal "ANDROID_SDK_ROOT belum diatur. Atur ke folder Android SDK (berisi platforms/ dan build-tools/)."
[ -d "$SDK/platforms/android-34" ] || gagal "Platform android-34 tidak ditemukan di $SDK/platforms. Pasang lewat sdkmanager: \"platforms;android-34\"."
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
BT="$(ls -d "$SDK"/build-tools/*/ 2>/dev/null | sort -V | tail -n 1)"
[ -n "$BT" ] || gagal "build-tools tidak ditemukan di $SDK/build-tools. Pasang lewat sdkmanager: \"build-tools;34.0.0\"."
BT="${BT%/}"
for alat in aapt2 d8 zipalign apksigner; do
  [ -x "$BT/$alat" ] || gagal "Alat $alat tidak ditemukan di $BT."
done
command -v zip >/dev/null 2>&1 || gagal "Perintah 'zip' tidak ditemukan. Pasang paket zip terlebih dahulu."

VERSI_KODE=18
VERSI_NAMA="1.1"
APK_KELUARAN="qwacky.apk"

rm -rf build gen classes dex
mkdir -p build gen classes dex

echo "== 1. aapt2 compile + link =="
"$BT/aapt2" compile --dir res -o build/compiled.zip
"$BT/aapt2" link -o build/app-unsigned.apk \
  -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  --java gen \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code "$VERSI_KODE" --version-name "$VERSI_NAMA" \
  build/compiled.zip

echo "== 2. javac: kode sumber + R.java -> .class =="
find src gen -name '*.java' > build/sources.txt
javac -encoding UTF-8 -source 8 -target 8 -classpath "$ANDROID_JAR" -d classes @build/sources.txt

echo "== 3. d8: .class -> classes.dex, masukkan ke APK =="
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output dex $(find classes -name '*.class')
cp build/app-unsigned.apk build/app-with-dex.apk
(cd dex && zip -q ../build/app-with-dex.apk classes.dex)

echo "== 4a. zipalign =="
"$BT/zipalign" -f -p 4 build/app-with-dex.apk build/app-aligned.apk

echo "== 4b. keystore debug (dibuat sekali bila belum ada) + apksigner =="
if [ ! -f debug.keystore ]; then
  keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US"
fi
"$BT/apksigner" sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
  --out "$APK_KELUARAN" build/app-aligned.apk

echo "== 5. verifikasi =="
"$BT/apksigner" verify --verbose "$APK_KELUARAN"
"$BT/aapt2" dump badging "$APK_KELUARAN"
ls -lh "$APK_KELUARAN"
echo "SELESAI — APK tersimpan sebagai $APK_KELUARAN"
