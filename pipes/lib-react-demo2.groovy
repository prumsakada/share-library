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
    }
    

    stages {
        stage('Git Checkout') {
            steps {
                git 'https://github.com/keoKAY/reactjs-devop8-template.git'
            }
        }
        stage("Install Dependencies "){
            steps{
                sh "npm ci" // clean install  
            }
        }

    

        stage("OWSAP Dependency Check"){
            steps{
            
                script{
                    
                    dependencyScan(
                        name: "${env.JOB_NAME}", 
                        scanPath: '.', 
                        reportDir: 'dependency-check-report', 
                        scanExcludes: [
                                '**/node_modules/**',
                                '**/build/**',
                                '**/dist/**',
                                '**/.next/**',
                                '**/coverage/**',
                                '**/.git/**'
                        ]
                    )
                }
            }
        }
        stage('Sonarqube Scan V2'){
            when {
                expression { false }
            }
             environment {
                scannerHome= tool 'sonar-scanner' 
            }

            steps{
                script{
                    def key = "reactjs-project"
                    sonarScanV2(
                        key: "$key", 
                        command: "${scannerHome}/bin/sonar-scanner \
                    -Dsonar.projectKey=${key} "
                    )
                }
            } 
        }
        stage('Sonarqube Scan '){
            when { 
                expression { false }
            }
            steps{
                script{
                    sonarScan("ReactProject","react-project","1.0.0")
                }
            } 
        } 
        stage("Wait for Quality Gate"){
            when {
                expression { true  }
            }
            steps{
                script{
                    def qg = waitForQualityGate()
                    if ( qg.status != 'OK'){
                        sh """
                        echo " No need to build since you QG is failed "
                        """

                        currentBuild.result='FAILURE'
                        error("Quality Gate is Failed !! ")
                        return 
                    }else {
                        // quality gate is passed ! 
                        echo "Quality of code is okay!! "
                        currentBuild.result='SUCCESS'
                    }
                }
            }
        }
        stage('Build Image') {
                    steps {
                        script {
                            def imageName = dockerBuild(
                                imageName: "${DH_IMAGE}", 
                                dockerfile: "demo.Dockerfile", 
                                template: "react.Dockerfile"
                            )
                        }
                    }
                
                }
        stage("Push"){
            steps{
                withCredentials([usernamePassword(credentialsId: 'DH_CREDENIAL', passwordVariable: 'PASS', usernameVariable: 'NAME')]) {
                sh """
                    docker tag ${FULL_IMAGE} ${NAME}/${FULL_IMAGE}
                    docker login -u ${NAME} -p ${PASS}
                    docker push ${NAME}/${FULL_IMAGE} 
                    
                    
                """
                }
            }
        }
            }

}