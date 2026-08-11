#!/bin/sh
set -eu

runtime=${1:-podman}
image=${2:-enterprise-modernization-lab:test}
archive_path=$(mktemp /tmp/modernization-scan.XXXXXX)

discard_archive() {
  if command -v trash >/dev/null 2>&1; then
    trash "$archive_path"
  else
    unlink "$archive_path"
  fi
}
trap discard_archive EXIT INT TERM

"$runtime" save --format docker-archive --output "$archive_path" "$image"
trivy image \
  --input "$archive_path" \
  --exit-code 1 \
  --severity HIGH,CRITICAL \
  --ignore-unfixed
