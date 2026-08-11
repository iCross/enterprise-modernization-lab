#!/bin/sh
set -eu

action=${1:-up}
runtime=${2:-podman}
image=${3:-enterprise-modernization-lab:test}
cluster=${4:-modernization}
cluster_image=localhost/enterprise-modernization-lab:test
cluster_context=kind-$cluster

discard_file() {
  if command -v trash >/dev/null 2>&1; then
    trash "$1"
  else
    unlink "$1"
  fi
}

if [ "$runtime" = "podman" ]; then
  export KIND_EXPERIMENTAL_PROVIDER=podman
fi

case "$action" in
  up)
    if ! kubectl --context "$cluster_context" get nodes >/dev/null 2>&1; then
      kind create cluster --name "$cluster" --wait 120s
    fi
    archive_path=$(mktemp /tmp/modernization-image.XXXXXX)
    trap 'discard_file "$archive_path"' EXIT INT TERM
    "$runtime" tag "$image" "$cluster_image"
    "$runtime" save --format oci-archive --output "$archive_path" "$cluster_image"
    kind load image-archive "$archive_path" --name "$cluster"
    discard_file "$archive_path"
    trap - EXIT INT TERM
    kubectl --context "$cluster_context" apply -k kubernetes/overlays/local
    kubectl --context "$cluster_context" rollout status deployment/policy-api --timeout=180s

    kubectl --context "$cluster_context" port-forward service/policy-api 18081:80 >/tmp/modernization-port-forward.log 2>&1 &
    forward_pid=$!
    trap 'kill "$forward_pid" >/dev/null 2>&1 || true' EXIT INT TERM
    sleep 2
    curl --fail --silent --show-error http://127.0.0.1:18081/actuator/health | grep -q '"status":"UP"'
    api_response=$(curl --include --fail --silent --show-error \
      --header 'X-Correlation-ID: kubernetes-smoke' \
      http://127.0.0.1:18081/api/v1/products)
    printf '%s' "$api_response" | grep -qi '^X-Correlation-ID: kubernetes-smoke'
    printf '%s' "$api_response" | grep -q 'TERM_LIFE'
    printf 'Kubernetes smoke test passed on kind cluster %s\n' "$cluster"
    ;;
  down)
    if kubectl config get-contexts "kind-$cluster" --no-headers >/dev/null 2>&1; then
      kind delete cluster --name "$cluster"
    fi
    ;;
  *)
    echo "Usage: $0 {up|down} [podman|docker] [image] [cluster]" >&2
    exit 2
    ;;
esac
