@Library('shared-lib@master') _
pipeline {
    agent any 
    stages {
        stage('Code Checkout') {
            steps {
                // git clone url branch:master
                git 'https://github.com/Thoeunsitha39/reactjs-devop8-template'
            }
        }

stage("Code Scan"){
    environment {
        scannerHome= tool 'sonar-scanner' 
    }
    steps{
        script{
            def projectKey = 'reactjs-devops13-template' 
            def projectName = 'ReactjsDevOps13template'
            def projectVersion = '1.0.0'  
            sonarScan("${projectName}","${projectKey}","${projectVersion}")
        }      
       }        
       }
        

 
        stage("Build"){
            steps{
                sh """
                    docker build -t jenkins-react -f prod.Dockerfile .
                """
            }
        }
    
    }
}
