#!/usr/bin/env bash
set -e
if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle is not installed. Open this folder in GitHub Codespaces, or install JDK 21 and Gradle 8.14.3."
  exit 1
fi
gradle build --no-daemon
