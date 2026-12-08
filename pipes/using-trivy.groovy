@Library("my-shared-lib@main") _
pipeline {
    agent any

    tools {
        nodejs 'node-v26'
    }
    environment{
        DH_IMAGE="reactjs-special"
        TAG="v1.0.${env.BUILD_NUMBER}"
        FULL_IMAGE="${DH_IMAGE}:${TAG}"

        // trivy scan configuration 
        TRIVY_IMAGE="aquasec/trivy:latest"
        TRIVY_SEVERITY="CRITICAL,HIGH"
    }

 
    stages {
        stage('Git Checkout') {
            steps {
                git 'https://github.com/prumsakada/reactjs-devop8-template.git'
            }
        }
        stage("Build Docker Image"){
            steps{
                sh """
                    docker build -t ${FULL_IMAGE} -f prod.Dockerfile . 
                """
            }
        }

        // stage('Download Trivy HTML Template') {
        //     steps {
        //         sh '''
        //             curl -sfL \
        //             https://raw.githubusercontent.com/aquasecurity/trivy/main/contrib/html.tpl \
        //             -o trivy-html.tpl
        //         '''
        //     }
        // }

        
        stage("Trivy Image Scan") {
            steps {
                sh """
                    curl -sfL \
                        https://raw.githubusercontent.com/aquasecurity/trivy/main/contrib/html.tpl \
                        -o trivy-html.tpl

                    docker run --rm \
                        -v /var/run/docker.sock:/var/run/docker.sock \
                        -v trivy-cache:/root/.cache/ \
                        -v "\$(pwd)":/workspace \
                        -w /workspace \
                        ${TRIVY_IMAGE} image \
                        --scanners vuln \
                        --severity ${TRIVY_SEVERITY} \
                        --ignore-unfixed \
                        --format template \
                        --template @trivy-html.tpl \
                        --output trivy-report.html \
                        ${FULL_IMAGE}
                """
            }
        }


        // stage("Trivy Reports"){
        //     steps{
        //         sh """
        //         docker run --rm \
        //             -v /var/run/docker.sock:/var/run/docker.sock \
        //             -v trivy-cache:/root/.cache/ \
        //             -v "\$PWD:/workspace" \
        //             -w /workspace \
        //             ${TRIVY_IMAGE} image \
        //             --scanners vuln \
        //             --severity ${TRIVY_SEVERITY} \
        //             --ignore-unfixed \
        //             --format json \
        //             --output trivy-report.json \
        //             ${FULL_IMAGE}

        //         """
        //          archiveArtifacts(
        //             artifacts: 'trivy-report.json',
        //             allowEmptyArchive: false
        //         )
        //     }
        // }


stage('Trivy Report') {
    steps {
        sh """
            docker run --rm \
            -v /var/run/docker.sock:/var/run/docker.sock \
            -v trivy-cache:/root/.cache/ \
            -v "\$PWD:/workspace" \
            -w /workspace \
            ${TRIVY_IMAGE} image \
            --scanners vuln \
            --severity ${TRIVY_SEVERITY} \
            --ignore-unfixed \
            --format json \
            --output trivy-report.json \
            ${FULL_IMAGE}

            docker run --rm \
            -v /var/run/docker.sock:/var/run/docker.sock \
            -v trivy-cache:/root/.cache/ \
            -v "\$PWD:/workspace" \
            -w /workspace \
            ${TRIVY_IMAGE} image \
            --scanners vuln \
            --severity ${TRIVY_SEVERITY} \
            --ignore-unfixed \
            --format template \
            --template '@contrib/html.tpl' \
            --output trivy-report.html \
            ${FULL_IMAGE}
        """

        archiveArtifacts(
            artifacts: 'trivy-report.*',
            allowEmptyArchive: false
        )

        publishHTML(target: [
            reportName: 'Trivy Security Report',
            reportDir: '.',
            reportFiles: 'trivy-report.html',
            reportTitles: 'Trivy Vulnerability Report',
            keepAll: true,
            alwaysLinkToLastBuild: true,
            allowMissing: false
        ])
    }
}

    }
}