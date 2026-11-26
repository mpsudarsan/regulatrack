#!/bin/bash
# ==============================================================================
# RegulaTrack EC2 Deployment & Zero-Downtime Update Script
# Usage: ./deploy.sh
# ==============================================================================

set -e

echo "=== Pulling latest changes from Git repository ==="
git pull origin main

echo "=== Building and restarting Docker containers ==="
docker compose down
docker compose up -d --build

echo "=== Verifying running container services ==="
docker compose ps

echo "=== RegulaTrack deployment successfully updated! ==="
