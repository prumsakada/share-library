@Library("my-shared-lib@main") _
pipeline {
    agent any
    stages {
        stage('Test Function') {
            steps {
                script{
                    helloWorld()
                }
            }
        }
    }
}