#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build/generated build/classes
if [ ! -s build/antlr.jar ]; then
    curl -fLsS https://www.antlr.org/download/antlr-4.13.2-complete.jar \
        -o build/antlr.jar.tmp
    mv build/antlr.jar.tmp build/antlr.jar
fi
java -jar build/antlr.jar -no-listener -Xexact-output-dir -o build/generated src/Config.g4
javac --release 17 -cp build/antlr.jar -d build/classes build/generated/*.java
kotlinc src/*.kt tests/*.kt -jvm-target 17 \
    -cp "build/antlr.jar:build/classes" -include-runtime -d build/app.jar
case "${1:-}" in
    --check) entry=TestsKt ;;
    "") entry=MainKt ;;
    *) echo "Запуск: bash run.sh [--check]" >&2; exit 1 ;;
esac
java -cp "build/app.jar:build/classes:build/antlr.jar" "$entry"
