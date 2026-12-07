#!/bin/bash
# Compile and run FitPlan (Mac/Linux)
cd "$(dirname "$0")/backend"
mkdir -p out
javac -d out $(find src -name "*.java") && java -cp out com.fitplan.Main
