#!/bin/sh
set -eu

./mvnw -B -ntp -Pquality verify
kubectl kustomize kubernetes/base >/dev/null
kubectl kustomize kubernetes/overlays/local >/dev/null
kubectl kustomize kubernetes/overlays/production-like >/dev/null
ANSIBLE_CONFIG=ansible/ansible.cfg ansible-playbook ansible/playbooks/prepare-container-host.yml --syntax-check
ANSIBLE_CONFIG=ansible/ansible.cfg ansible-lint ansible
shellcheck scripts/*.sh
