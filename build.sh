#!/bin/sh
# shawal APK build. Set TC to a dir holding jdk-17*, android-14 (build-tools 34), android-35, kotlinc.
set -e
TC=${TC:-/downloads/tc}
JDK=$TC/jdk-17.0.21.1+2
BT=$TC/android-14
AJ=$TC/android-35/android.jar
KC=$TC/kotlinc/bin/kotlinc
export JAVA_HOME=$JDK
export PATH=$JDK/bin:$PATH
R=$(cd "$(dirname "$0")" && pwd)
B=$R/build
rm -rf "$B"; mkdir -p "$B/gen" "$B/cls"
VER=${VER:-0.1.0}
VC=${VC:-1}

$BT/aapt2 compile --dir "$R/res" -o "$B/res.zip"
$BT/aapt2 link -o "$B/app-unsigned.apk" -I "$AJ" --manifest "$R/AndroidManifest.xml" \
  -R "$B/res.zip" --java "$B/gen" --min-sdk-version 24 --target-sdk-version 34 \
  --version-code "$VC" --version-name "$VER" --auto-add-overlay

javac -nowarn -encoding UTF-8 -source 8 -target 8 -classpath "$AJ" -d "$B/cls" $(find "$B/gen" -name '*.java') 2>/dev/null

$KC -classpath "$AJ:$B/cls" -jvm-target 1.8 -no-reflect -nowarn -d "$B/kc" $(find "$R/src" -name '*.kt')

$BT/d8 --min-api 24 --lib "$AJ" --output "$B" --classpath "$TC/kotlinc/lib/kotlin-stdlib.jar" \
  $(find "$B/cls" "$B/kc" -name '*.class') "$TC/kotlinc/lib/kotlin-stdlib.jar"

cd "$B" && zip -q -j app-unsigned.apk classes.dex
$BT/zipalign -f -p 4 "$B/app-unsigned.apk" "$B/app-aligned.apk"
echo "built $B/app-aligned.apk"
