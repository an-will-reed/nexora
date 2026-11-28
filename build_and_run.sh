#!/bin/sh
# Requires JDK 17+ and lib/mysql-connector-j-*.jar
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java') || exit 1
java -cp "out:lib/*" smartappliance.Main
