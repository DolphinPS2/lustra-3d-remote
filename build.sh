#!/usr/bin/env bash
set -e
cd "/run/media/dolphin/SeaGate/lustra-rc"
SDK="/opt/android-sdk"
BT=$(ls -d "$SDK"/build-tools/* 2>/dev/null | sort -V | tail -n 1)
PLATFORM=$(ls "$SDK"/platforms/*/android.jar 2>/dev/null | sort -V | tail -n 1)
if [ -z "$BT" ] || [ -z "$PLATFORM" ]; then
    echo "Ошибка: не найдены build-tools или android.jar в $SDK"
    exit 1
fi
rm -rf build && mkdir -p build/gen build/obj build/res build/apk releases
"$BT/aapt2" compile --dir res -o build/res/res.zip
"$BT/aapt2" link -I "$PLATFORM" --manifest AndroidManifest.xml -o build/unaligned.apk build/res/res.zip --java build/gen
javac --release 8 -cp "$PLATFORM" -d build/obj src/ru/diy/lustra/*.java build/gen/ru/diy/lustra/R.java
"$BT/d8" --lib "$PLATFORM" --output build/apk $(find build/obj -name "*.class")
cp build/unaligned.apk build/unsigned.apk
zip -j build/unsigned.apk build/apk/classes.dex > /dev/null
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
"$BT/apksigner" sign --ks release_keystore/release.jks --ks-key-alias lustra_release --ks-pass "pass:Lustra3D2026!" --key-pass "pass:Lustra3D2026!" --out lustra-rc.apk build/aligned.apk
cp -f lustra-rc.apk releases/lustra-3d-v1.2-release.apk
DEVICE=$(adb devices | awk 'NR>1 && $2=="device" {print $1; exit}')
if [ -n "$DEVICE" ]; then
    adb -s "$DEVICE" uninstall ru.diy.lustra 2>/dev/null || true
    adb -s "$DEVICE" install lustra-rc.apk
    adb -s "$DEVICE" shell am start -n ru.diy.lustra/.MainActivity
    echo "==> Релизный APK установлен и запущен на $DEVICE"
else
    echo "==> Релизный APK собран: releases/lustra-3d-v1.2-release.apk"
fi
