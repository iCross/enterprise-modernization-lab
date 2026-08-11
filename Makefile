SHELL := /bin/sh
IMAGE ?= enterprise-modernization-lab:test
CONTAINER_RUNTIME ?= podman
KIND_CLUSTER ?= modernization

.PHONY: test build verify container container-smoke run k8s-up k8s-down security-scan

test:
	./mvnw -B -ntp test

build:
	./mvnw -B -ntp package

verify:
	./scripts/verify.sh

container:
	$(CONTAINER_RUNTIME) build --file Containerfile --tag $(IMAGE) .

container-smoke: container
	./scripts/container-smoke.sh $(CONTAINER_RUNTIME) $(IMAGE)

run:
	$(CONTAINER_RUNTIME) run --rm --read-only --tmpfs /tmp:rw,noexec,nosuid,size=64m -p 8080:8080 $(IMAGE)

k8s-up: container
	./scripts/k8s-local.sh up $(CONTAINER_RUNTIME) $(IMAGE) $(KIND_CLUSTER)

k8s-down:
	./scripts/k8s-local.sh down $(CONTAINER_RUNTIME) $(IMAGE) $(KIND_CLUSTER)

security-scan:
	trivy filesystem --scanners vuln,misconfig,secret --exit-code 1 --severity HIGH,CRITICAL --ignore-unfixed .
	./scripts/image-scan.sh $(CONTAINER_RUNTIME) $(IMAGE)
