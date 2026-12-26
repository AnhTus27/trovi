#!/usr/bin/env bash
# Dựng app Trovi, không cần Gradle: bash build.sh → out/Trovi-<bản>.apk
#
# Cần: JDK 17, Python 3, và Android SDK có "build-tools;34.0.0" với "platforms;android-34".
# Đặt ANDROID_HOME trỏ tới thư mục SDK.
#
# Khoá ký: có sẵn thì đặt KEYSTORE, KEYSTORE_PASS_FILE (tệp chứa mật khẩu) và KEY_ALIAS. Không đặt thì script tự tạo một khoá trong
# keys/. Đừng đưa thư mục đó lên git, và đừng làm mất: mất khoá thì không cài đè bản mới lên bản cũ được.
#
# CoreTest chạy song song với việc dịch; đỏ thì dừng trước khi ký, không ra apk nào.
set -euo pipefail
unset MSYS_NO_PATHCONV   # Git Bash trên Windows: để biến này thì aapt2 nhận sai đường dẫn
cd "$(dirname "$0")"

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
[ -n "$SDK" ] || { echo "Chưa đặt ANDROID_HOME (thư mục Android SDK)."; exit 1; }
BT="$SDK/build-tools/34.0.0"
JAR="$SDK/platforms/android-34/android.jar"
[ -f "$JAR" ] && [ -d "$BT" ] || { echo "SDK thiếu build-tools 34.0.0 hoặc platforms android-34: $SDK"; exit 1; }
EXE=""; [ -f "$BT/aapt2.exe" ] && EXE=".exe"
PY="$(command -v python3 || command -v python)"
"$PY" -c '' 2>/dev/null || PY=python   # Windows có sẵn một python3 giả chỉ mở Microsoft Store

KEYSTORE="${KEYSTORE:-keys/trovi.jks}"
KEYSTORE_PASS_FILE="${KEYSTORE_PASS_FILE:-keys/trovi.pass}"
KEY_ALIAS="${KEY_ALIAS:-trovi}"
if command -v cygpath >/dev/null; then KEYSTORE="$(cygpath -m "$KEYSTORE")"; KEYSTORE_PASS_FILE="$(cygpath -m "$KEYSTORE_PASS_FILE")"; fi   # Git Bash
MIN=31
TARGET=34
VERSION=$(sed -n 's/.*android:versionName="\([^"]*\)".*/\1/p' AndroidManifest.xml)
OUT="out/Trovi-$VERSION.apk"

if [ ! -f "$KEYSTORE" ]; then
  mkdir -p "$(dirname "$KEYSTORE")"
  "$PY" -c "import secrets,sys; open(sys.argv[1],'w').write(secrets.token_urlsafe(18))" "$KEYSTORE_PASS_FILE"
  keytool -genkeypair -keystore "$KEYSTORE" -storepass "$(cat "$KEYSTORE_PASS_FILE")" -keypass "$(cat "$KEYSTORE_PASS_FILE")" \
    -alias "$KEY_ALIAS" -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Trovi" >/dev/null 2>&1
  echo "Đã tạo khoá ký mới: $KEYSTORE"
fi

rm -rf out && mkdir -p out/test out/obj out/dex out/gen
{ javac -nowarn -encoding UTF-8 -d out/test $(find src -path '*/core/*' -name '*.java') test/CoreTest.java \
  && java -Dsun.stdout.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out/test CoreTest; } > out/coretest.log 2>&1 & CORE=$!

"$BT/aapt2$EXE" compile --dir res -o out/res.zip
"$BT/aapt2$EXE" link -o out/base.apk --manifest AndroidManifest.xml -I "$JAR" \
  --min-sdk-version $MIN --target-sdk-version $TARGET --java out/gen out/res.zip
{ find src -name '*.java'; find out/gen -name '*.java'; } > out/sources.txt
javac -nowarn -source 8 -target 8 -encoding UTF-8 -classpath "$JAR" -d out/obj @out/sources.txt > out/javac.log 2>&1 \
  || { cat out/javac.log; echo "DỊCH HỎNG"; exit 1; }
grep -v -E 'bootstrap classpath|^[0-9]+ warnings?|warning: \[options\]|^Note: ' out/javac.log || true
java -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 --release --min-api $MIN --lib "$JAR" --output out/dex $(find out/obj -name '*.class')
"$PY" -c "import zipfile,sys; z=zipfile.ZipFile(sys.argv[1],'a',zipfile.ZIP_DEFLATED); z.write(sys.argv[2],'classes.dex'); z.close()" out/base.apk out/dex/classes.dex
"$BT/zipalign$EXE" -f -p 4 out/base.apk out/aligned.apk
wait $CORE || { cat out/coretest.log; echo "CORETEST ĐỎ: dừng dựng"; exit 1; }
cat out/coretest.log
java -jar "$BT/lib/apksigner.jar" sign --ks "$KEYSTORE" --ks-pass "file:$KEYSTORE_PASS_FILE" --ks-key-alias "$KEY_ALIAS" --v1-signer-name TROVI \
  --out "$OUT" out/aligned.apk
java -jar "$BT/lib/apksigner.jar" verify --print-certs "$OUT" | grep 'SHA-256'
rm -f out/base.apk out/aligned.apk "$OUT.idsig"
"$BT/aapt2$EXE" dump badging "$OUT" | grep -E "^package|uses-permission|launchable|sdkVersion|targetSdk" || true
ls -l "$OUT"
