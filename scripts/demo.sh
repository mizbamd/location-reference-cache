#!/usr/bin/env bash
set -euo pipefail
BASE="${BASE_URL:-http://localhost:8087}"

echo "== location number 1234 (hot key) =="
curl -s -H "X-Client-Id: demo" "$BASE/api/locations/1234" | head -c 500
echo
echo "== simulate remodel on 4821 (RabbitMQ invalidation) =="
curl -s -X POST "$BASE/api/admin/locations/4821/simulate-change?status=REMODEL" | head -c 300
echo
