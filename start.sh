#!/bin/bash
set -e

# ── Use pre-built JAR; build only if target/ is missing ──────────────────────
if ls target/*.jar 1>/dev/null 2>&1; then
  echo "[start] JAR found in target/, skipping build."
else
  echo "[start] No JAR found in target/. Running mvn clean install..."
  mvn clean install -DskipTests
fi

export DOCKERFILE=Dockerfile.prebuilt


# ── Tear down any previous containers ────────────────────────────────────────
echo "[start] Stopping any existing containers..."
docker compose down --remove-orphans 2>/dev/null || true


# ── Build app image ───────────────────────────────────────────────────────────
echo "[start] Building app image..."
docker compose build app


# ── Start everything ──────────────────────────────────────────────────────────
echo "[start] Starting Kafka + app..."
docker compose up -d


# ── Wait for app to be ready, then stream logs ────────────────────────────────
echo "[start] Waiting for services to be ready..."
sleep 5

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "  App running at → http://localhost:8080"
echo "  Kafka         → localhost:9092"
echo "  Topic         → event-outcomes"
echo "  Press Ctrl+C to stop following logs"
echo "  To stop app:   docker compose down"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

docker compose logs -f app
