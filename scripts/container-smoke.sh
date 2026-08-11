#!/bin/sh
set -eu

runtime=${1:-podman}
image=${2:-enterprise-modernization-lab:test}
port=${SMOKE_PORT:-}
container_name="modernization-smoke-$$"

if [ -n "$port" ]; then
  publish="127.0.0.1:${port}:8080"
else
  publish="127.0.0.1::8080"
fi

cleanup() {
  "$runtime" stop --time 2 "$container_name" >/dev/null 2>&1 || true
  "$runtime" rm --force "$container_name" >/dev/null 2>&1 || true
}
trap cleanup EXIT INT TERM

"$runtime" run --detach \
  --name "$container_name" \
  --read-only \
  --tmpfs /tmp:rw,noexec,nosuid,size=64m \
  --publish "$publish" \
  "$image" >/dev/null

if [ -z "$port" ]; then
  binding=$("$runtime" port "$container_name" 8080/tcp | head -n 1)
  port=${binding##*:}
fi

attempt=0
until response=$(curl --fail --silent --show-error "http://127.0.0.1:${port}/actuator/health" 2>/dev/null); do
  attempt=$((attempt + 1))
  if [ "$attempt" -ge 30 ]; then
    "$runtime" logs "$container_name"
    exit 1
  fi
  sleep 2
done

echo "$response" | grep -q '"status":"UP"'
api_response=$(curl --include --fail --silent --show-error \
  --header 'X-Correlation-ID: container-smoke' \
  "http://127.0.0.1:${port}/api/v1/products")
printf '%s' "$api_response" | grep -qi '^X-Correlation-ID: container-smoke'
printf '%s' "$api_response" | grep -q 'TERM_LIFE'
test "$("$runtime" inspect --format '{{.Config.User}}' "$image")" = "10001:10001"
printf 'Container smoke test passed with %s\n' "$runtime"
