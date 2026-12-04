@Library('shared-lib@master') _
import utils.ProjectTypeScanner

def projects = [
    'Project 1': [
        url: 'https://github.com/Thoeunsitha39/reactjs-devop8-template.git',
        branch: 'master',
        directory: 'react-app',
        dockerfile: 'prod.Dockerfile',
        imageName: 'lib-react-jenkin'
    ],
    'Project 2': [
        url: 'https://github.com/Thoeunsitha39/spring-sample-product-jpa.git',
        branch: 'main',
        directory: 'spring-app',
        dockerfile: 'dev.Dockerfile',
        imageName: 'lib-spring-jenkins'
    ]
]

pipeline {
    agent any

    options {
        skipDefaultCheckout()
    }

    parameters {
        choice(
            name: 'PROJECT',
            choices: ['Project 1', 'Project 2'],
            description: 'Project 1 = React, Project 2 = Spring Boot'
        )
    }

    stages {
        stage('Checkout Project') {
            steps {
                script {
                    def project = projects[params.PROJECT]

                    dir(project.directory) {
                        git branch: project.branch, url: project.url
                    }
                }
            }
        }

        stage('Scan Project') {
            steps {
                script {
                    def project = projects[params.PROJECT]

                    dir(project.directory) {
                        Map detected = new ProjectTypeScanner(this).scan()
                        echo "Detected: ${detected.type} | ${detected.runtime} | ${detected.tool}"
                    }
                }
            }
        }

        stage('Build Docker Image') {
            steps {
                script {
                    def project = projects[params.PROJECT]

                    dir(project.directory) {
                        dockerBuild(
                            imageName: project.imageName,
                            dockerfile: project.dockerfile
                        )
                    }
                }
            }
        }
    }

    post {
        always {
            script {
                catchError(
                    buildResult: 'SUCCESS',
                    catchInterruptions: false,
                    message: 'Telegram notification failed'
                ) {
                    sendTelegram(
                        "${env.JOB_NAME} #${env.BUILD_NUMBER} | " +
                        "${params.PROJECT}: ${currentBuild.currentResult}"
                    )
                }
            }
        }
    }
}