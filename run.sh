#!/bin/sh
cd "$(dirname "$0")" || exit 1
javac -encoding UTF-8 -d out -sourcepath src src/overcooked/Main.java && java -cp out overcooked.Main
