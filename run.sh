#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

case "${1:-}" in
  --local)
    exec ./mvnw spring-boot:run
    ;;
  --test)
    exec ./mvnw test
    ;;
  "")
    echo "Swagger: http://localhost:8585/swagger-ui.html"
    exec docker compose up --build
    ;;
  *)
    echo "Usage: ./run.sh [--local|--test]"
    exit 1
    ;;
esac
