@Library('shared-lib@master') _
pipeline {
    agent any

    stages {
        stage('Test') {
            steps {
                script{
                    helloWorld()
                }
            }
        }
    }
}
