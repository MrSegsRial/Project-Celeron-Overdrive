#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."
mkdir -p build/fixture build/lab
javac -proc:none -cp '.gradle/overdrive/*' -d build/fixture lab/client/ParticleFixture.java
jar cf build/lab/particles.jar -C build/fixture .
