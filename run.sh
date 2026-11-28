#!/bin/sh
# Compiles the project into "out" and starts it. Usage: ./run.sh [visualize|benchmark-quick|benchmark-full|test|chart]
cd "$(dirname "$0")" || exit 1
rm -rf out
javac -d out $(find src test -name "*.java") || { echo "Compilation failed."; exit 1; }
java -cp out Main "$@"
