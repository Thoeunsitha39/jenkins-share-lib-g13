// Function used for checking the project dependencies 
def call(Map config = [:]){
    def projectName = config.name ?: 'Application'
    def scanPath = config.scanPath ?: '.' // current directory 
    def reportDir= config.reportDir ?: 'dependency-check-report'
    
    // failOnCritical 
    // failOnHigh 
 
    // Exclude vs Include 
    // Exclude : files or directory that will be skipped when scan
    def scanExcludes = config.scanExcludes ?: []
    def excludeArguments = scanExcludes.collect {
        "--exclude '${it}'"
    }.join('\n')

    script{
            def xmlReport = "${reportDir}/dependency-check-report.xml"
            withEnv(["REPORT_DIR=${reportDir}", "XML_REPORT=${xmlReport}"]) {
                sh '''
                    mkdir -p -- "$REPORT_DIR"
                    rm -f -- "$XML_REPORT"
                '''
            }
            dependencyCheck(
                    stopBuild: true,
                    nvdCredentialsId: "NVD-API-KEY",
                    additionalArguments: """
                        --project "${projectName}"
                        --scan "${scanPath}"
                        --out "${reportDir}"
                        --format XML
                        --format HTML
                        --prettyPrint
                        --disableYarnAudit
                        ${excludeArguments}
                    """,
                    odcInstallation: 'OWASP-Dependency-Check'
                )

            if (!fileExists(xmlReport)) {
                sh 'find . -type f -name "dependency-check*.xml" -print'
                error("Missing ${xmlReport}. Check the Dependency-Check scan output above.")
            }

            dependencyCheckPublisher(
                    pattern: xmlReport,
                    //failedTotalCritical: 5,
                    // failedTotalHigh: 5 , 
                    stopBuild: false  
                )
        echo 'Dependency-Check completed!'
    }
}