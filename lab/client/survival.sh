#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
mkdir -p build/client-observer build/lab
gson=$(find "${GRADLE_USER_HOME:-$HOME/.gradle}/caches/modules-2/files-2.1" -name gson-2.8.0.jar | head -1)
javac -proc:none -cp ".gradle/overdrive/*:$gson" -d build/client-observer lab/client/SurvivalClient.java
jar cf build/lab/client-observer.jar -C build/client-observer .
