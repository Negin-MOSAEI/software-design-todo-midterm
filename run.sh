#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p out/main
find src/main/java -name '*.java' > out/main-sources.txt
javac --release 17 -encoding UTF-8 -d out/main @out/main-sources.txt
java -cp out/main todo.Main
