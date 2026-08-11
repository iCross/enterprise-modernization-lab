pipeline {
  agent { label 'linux && podman' }

  options {
    disableConcurrentBuilds()
    timeout(time: 45, unit: 'MINUTES')
    skipDefaultCheckout(true)
  }

  parameters {
    booleanParam(name: 'DEPLOY_DEVELOPMENT', defaultValue: false, description: 'Deploy to a disposable development kind cluster on this agent')
    booleanParam(name: 'DEPLOY_PRODUCTION_LIKE', defaultValue: false, description: 'Request a human-approved production-like deployment')
  }

  environment {
    IMAGE_REPOSITORY = 'registry.example.invalid/modernization/policy-api'
  }

  stages {
    stage('Checkout') {
      steps { checkout scm }
    }

    stage('Validate') {
      parallel {
        stage('Scripts and manifests') {
          steps {
            sh 'shellcheck scripts/*.sh'
            sh 'kubectl kustomize kubernetes/overlays/local > /tmp/policy-api-local.yaml'
            sh 'kubectl kustomize kubernetes/overlays/production-like > /tmp/policy-api-production-like.yaml'
          }
        }
        stage('Ansible') {
          steps {
            sh 'ANSIBLE_CONFIG=ansible/ansible.cfg ansible-playbook ansible/playbooks/prepare-container-host.yml --syntax-check'
            sh 'ANSIBLE_CONFIG=ansible/ansible.cfg ansible-lint ansible'
          }
        }
      }
    }

    stage('Unit Test') {
      steps { sh './mvnw -B -ntp -pl legacy/policy-service,shared/common-utils -am install' }
    }

    stage('Integration Test') {
      steps { sh 'POSTGRES_TEST_INCLUDE_DEPENDENCIES=false ./scripts/postgres-integration-test.sh podman' }
    }

    stage('Static Analysis') {
      steps {
        sh './mvnw -B -ntp -Pquality -DskipTests spotbugs:check'
        sh 'trivy filesystem --scanners vuln,misconfig,secret --exit-code 1 --severity HIGH,CRITICAL --ignore-unfixed .'
      }
    }

    stage('Package') {
      steps {
        sh './mvnw -B -ntp -DskipTests package'
        archiveArtifacts artifacts: 'services/policy-api/target/policy-api-*.jar', fingerprint: true
      }
    }

    stage('Container Build') {
      steps { sh 'podman build --file Containerfile --tag policy-api:${GIT_COMMIT} .' }
    }

    stage('Security Scan') {
      steps {
        sh './scripts/image-scan.sh podman policy-api:${GIT_COMMIT}'
      }
    }

    stage('Deployment Validation') {
      steps {
        sh 'mkdir -p target/manifests'
        sh 'kubectl kustomize kubernetes/overlays/local > target/manifests/local.yaml'
        sh 'kubectl kustomize kubernetes/overlays/production-like > target/manifests/production-like.yaml'
        archiveArtifacts artifacts: 'target/manifests/*.yaml'
      }
    }

    stage('Deploy Development') {
      when {
        allOf {
          branch 'main'
          expression { params.DEPLOY_DEVELOPMENT }
        }
      }
      steps {
        sh './scripts/k8s-local.sh up podman policy-api:${GIT_COMMIT} modernization'
      }
    }

    stage('Production-like Approval') {
      when {
        allOf {
          branch 'main'
          expression { params.DEPLOY_PRODUCTION_LIKE }
        }
      }
      steps {
        input message: 'Deploy the reviewed immutable image to production-like?', submitter: 'modernization-release-managers'
      }
    }

    stage('Deploy Production-like') {
      when {
        allOf {
          branch 'main'
          expression { params.DEPLOY_PRODUCTION_LIKE }
        }
      }
      steps {
        withCredentials([
          usernamePassword(credentialsId: 'container-registry', usernameVariable: 'REGISTRY_USER', passwordVariable: 'REGISTRY_PASSWORD'),
          file(credentialsId: 'production-like-kubeconfig', variable: 'KUBECONFIG')
        ]) {
          sh 'printf "%s" "$REGISTRY_PASSWORD" | podman login --authfile "$WORKSPACE/.registry-auth.json" --username "$REGISTRY_USER" --password-stdin registry.example.invalid'
          sh 'podman tag policy-api:${GIT_COMMIT} ${IMAGE_REPOSITORY}:${GIT_COMMIT}'
          sh 'podman push --authfile "$WORKSPACE/.registry-auth.json" ${IMAGE_REPOSITORY}:${GIT_COMMIT}'
          sh '''kubectl kustomize kubernetes/overlays/production-like |
            sed "s#registry.example.invalid/modernization/policy-api:1.0.0#${IMAGE_REPOSITORY}:${GIT_COMMIT}#" > target/manifests/production-like-release.yaml
            grep -F "image: ${IMAGE_REPOSITORY}:${GIT_COMMIT}" target/manifests/production-like-release.yaml
            kubectl apply -f target/manifests/production-like-release.yaml'''
          sh 'kubectl rollout status deployment/policy-api --timeout=300s'
        }
      }
    }
  }

  post {
    always {
      junit allowEmptyResults: true, testResults: '**/target/surefire-reports/*.xml'
      deleteDir()
    }
  }
}
