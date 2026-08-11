#!/bin/sh
set -eu

runtime=${1:-podman}
container_name="modernization-postgres-$$"
port=${POSTGRES_TEST_PORT:-}
password=$(openssl rand -hex 16)
include_dependencies=${POSTGRES_TEST_INCLUDE_DEPENDENCIES:-true}

if [ -n "$port" ]; then
  publish="127.0.0.1:${port}:5432"
else
  publish="127.0.0.1::5432"
fi

cleanup() {
  "$runtime" rm --force "$container_name" >/dev/null 2>&1 || true
}
trap cleanup EXIT INT TERM

"$runtime" run --detach \
  --name "$container_name" \
  --publish "$publish" \
  --env POSTGRES_DB=policy \
  --env POSTGRES_USER=policy \
  --env "POSTGRES_PASSWORD=$password" \
  docker.io/library/postgres:18-alpine >/dev/null

if [ -z "$port" ]; then
  binding=$("$runtime" port "$container_name" 5432/tcp | head -n 1)
  port=${binding##*:}
fi

attempt=0
until "$runtime" exec "$container_name" pg_isready -U policy -d policy >/dev/null 2>&1; do
  attempt=$((attempt + 1))
  if [ "$attempt" -ge 30 ]; then
    "$runtime" logs "$container_name"
    exit 1
  fi
  sleep 2
done

if [ "$include_dependencies" = "true" ]; then
  SPRING_PROFILES_ACTIVE=postgres \
  DB_URL="jdbc:postgresql://127.0.0.1:${port}/policy" \
  DB_USERNAME=policy \
  DB_PASSWORD="$password" \
    ./mvnw -B -ntp -pl services/policy-api -am test
else
  SPRING_PROFILES_ACTIVE=postgres \
  DB_URL="jdbc:postgresql://127.0.0.1:${port}/policy" \
  DB_USERNAME=policy \
  DB_PASSWORD="$password" \
    ./mvnw -B -ntp -pl services/policy-api test
fi

printf 'PostgreSQL integration tests passed with %s\n' "$runtime"
