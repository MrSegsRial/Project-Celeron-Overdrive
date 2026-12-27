#!/bin/sh
set -eu
cp="build/classes/java/main:.gradle/overdrive/*:build/cable"
for lib in asm-debug-all log4j-api guava; do
    cp="$cp:$(find "${GRADLE_USER_HOME:-$HOME/.gradle}/caches/modules-2/files-2.1" -name "$lib-*.jar" | head -1)"
done
mkdir -p build/cable
unzip -p "$1" appeng/tile/networking/CableBusTESR.class >build/cable/input.class
javac -proc:none -cp "$cp" -d build/cable lab/adapter/CableTest.java
java -XX:TieredStopAtLevel=1 -cp "$cp" dev.mrsegsrial.overdrive.core.CableTest build/cable/input.class
