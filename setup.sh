#!/bin/bash
set -e

echo "Setting up Small Stats API..."

# Copy .env.example to .env if it doesn't exist yet
if [ ! -f .env ]; then
  cp .env.example .env
  echo ".env created from .env.example"
else
  echo ".env already exists, skipping copy"
fi

# Build the Docker image
docker-compose build

echo "Setup complete. Run './setup.sh --start' or 'docker-compose up' to start the server."

# Optional: start immediately if --start flag passed
if [ "$1" == "--start" ]; then
  docker-compose up
fi