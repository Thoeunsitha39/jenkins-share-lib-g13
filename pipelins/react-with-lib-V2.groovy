@Library('shared-lib@master') _
pipeline {
    agent any 
    tools {
        nodejs 'node-v22'
    }
    stages {
        stage('Code Checkout') {
            steps {
                // git clone url branch:master
                git 'https://github.com/keoKAY/reactjs-devop8-template'
            }
        }

        stage("Install Dependencies "){
            steps{
                sh "npm ci" // clean install  
            }
        }

        // check for vulnerabilities in the project dependencies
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

        // stage("Code Scan V2"){
        //     environment {
        //         scannerHome= tool 'sonar-scanner' 
        //     }  
        //     steps{
        //         script{
        //             def key="reactjs-devops13-template"
        //             sonarScanV2(
        //             projectKey: "${key}",
        //             command: "${scannerHome}/bin/sonar-scanner \
        //                     -Dsonar.projectKey=${key}", 
        //             version: "1.0.0"
        //             )
        //         }
        //     }
        // }
        // stage("Code Scan"){
        //     when { 
        //         expression {false }
        //     }
        //     environment {
        //         scannerHome= tool 'sonar-scanner' 
        //     }
        //     steps{
        //         script{
        //             def projectKey = 'reactjs-devops13-template' 
        //             def projectName = 'ReactjsDevOps13template'
        //             def projectVersion = '1.0.0'  
        //             sonarScan("${projectName}","${projectKey}","${projectVersion}")
        //         }      
        //     }        
        // }
                

        
        stage("Build"){
            steps{
                sh """
                docker build -t jenkins-react -f prod.Dockerfile .
                """
            }
        }
            
    }
}