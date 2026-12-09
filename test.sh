#!/usr/bin/env bash
set -e
mkdir -p out out-test
javac -encoding UTF-8 -d out $(find src/com -name "*.java")
javac -encoding UTF-8 -cp "out:lib/junit-platform-console-standalone-1.11.4.jar" -d out-test $(find src/test -name "*.java")
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute --class-path "out:out-test" --scan-class-path
