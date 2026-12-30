#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
mkdir -p build/survey build/lab
javac -proc:none -cp '.gradle/overdrive/*' -d build/survey lab/client/Survey.java
jar cf build/lab/survey.jar -C build/survey .
