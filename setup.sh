#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if [[ "${1:-}" == "--local" ]]; then
  ./mvnw clean test package
else
  command -v docker >/dev/null 2>&1 || { echo "Docker is required." >&2; exit 1; }
  docker info >/dev/null 2>&1 || { echo "Docker is installed but not running." >&2; exit 1; }
  docker build -t small-stats-api .
fi

echo "Setup complete. Run ./run.sh"
