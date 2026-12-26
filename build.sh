#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
lib=libs/heroes_task_lib-1.0-SNAPSHOT.jar
java_bin=java
javac_bin=javac
jar_bin=jar
if [[ -n "${JAVA_HOME:-}" ]]; then
  java_bin="$JAVA_HOME/bin/java"
  javac_bin="$JAVA_HOME/bin/javac"
  jar_bin="$JAVA_HOME/bin/jar"
fi
mkdir -p build/classes build/tests dist
"$javac_bin" --release 17 -encoding UTF-8 -cp "$lib" -d build/classes src/com/heroes_task/programs/*.java
"$jar_bin" --create --file dist/obf.jar -C build/classes .
"$javac_bin" --release 17 -encoding UTF-8 -cp "$lib:dist/obf.jar" -d build/tests tests/AlgorithmsTest.java
"$java_bin" -cp "$lib:dist/obf.jar:build/tests" AlgorithmsTest | tee build/test-results.txt
echo "JAR: dist/obf.jar"
