#!/usr/bin/env bash
set -euo pipefail

if [ -f ".env" ]; then
  set -a
  # shellcheck disable=SC1091
  source .env
  set +a
fi

if [ -f "target/travel-assistant-0.0.1-SNAPSHOT.jar" ]; then
  echo "Starting Voyagix from packaged JAR..."
  exec java -jar target/travel-assistant-0.0.1-SNAPSHOT.jar
else
  echo "Starting Voyagix via Maven..."
  exec mvn spring-boot:run
fi
