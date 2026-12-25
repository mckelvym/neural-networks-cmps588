#!/usr/bin/env bash
# Compile Psearch and GNU getopt into build/.
# Run from this folder: java -cp build Driver      (GUI)
#                       java -cp build Driver -v   (command line)
set -euo pipefail
cd "$(dirname "$0")"
rm -rf build
mkdir -p build
javac -nowarn -encoding ISO-8859-1 -d build *.java gnu/getopt/*.java
cp gnu/getopt/*.properties build/gnu/getopt/
echo "Built into build/"
