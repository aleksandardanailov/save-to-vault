#!/bin/bash
set -eu
# Set TOOLS, ANDROID_JAR, ECJ and KEYSTORE to absolute paths. Supply STORE_PASS via environment.
mkdir -p out/classes
"$TOOLS/aapt2" compile --dir res -o out/res.zip
"$TOOLS/aapt2" link -I "$ANDROID_JAR" --manifest AndroidManifest.xml -o out/unsigned.apk out/res.zip
java -jar "$ECJ" -proc:none -nowarn -1.8 -encoding UTF-8 -bootclasspath "$ANDROID_JAR:$TOOLS/core-lambda-stubs.jar" -d out/classes Capture.java Note.java Catalog.java
"$TOOLS/d8" --min-api 26 --lib "$ANDROID_JAR" --output out out/classes/io/github/aleksandardanailov/savetovault/*.class
(cd out && zip -q unsigned.apk classes.dex)
"$TOOLS/zipalign" -f 4 out/unsigned.apk out/aligned.apk
"$TOOLS/apksigner" sign --ks "$KEYSTORE" --ks-pass env:STORE_PASS --out out/Save-to-Vault.apk out/aligned.apk
"$TOOLS/apksigner" verify --verbose out/Save-to-Vault.apk
