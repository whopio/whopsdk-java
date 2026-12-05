#!/usr/bin/env bash
# whopsdk-java's CI: .github/workflows/ci.yml runs it, publish-main.yml runs it before it stages a
# release, and whop-monorepo's SDK pipeline runs it over every build it delivers.
set -euo pipefail
cd "$(dirname "$0")/.."

# Gradle downloads the build's dependencies without a word, so the times show which build a stall is in.
echo "scripts/ci.sh: compiling at $(date -u +%T)"
./gradlew --no-daemon compileJava
echo "scripts/ci.sh: testing at $(date -u +%T)"
./gradlew --no-daemon test
echo "scripts/ci.sh: tested at $(date -u +%T)"
