
// Function used for checking the project dependencies 

def call(Map config = [:]){
    def projectName = config.name 
    script{
            sh """
            mkdir -p dependency-check-report
            """
            dependencyCheck(
                    nvdCredentialsId: "nvd-api-key",
                    additionalArguments: """
                        --project "${projectName}"
                        --scan .
                        --out dependency-check-report
                        --format XML
                        --format HTML
                        --prettyPrint
                    """,
                    odcInstallation: 'OWASP-Dependency-Check'
                )
             dependencyCheckPublisher(
                    pattern: 'dependency-check-report/dependency-check-report.xml',
                    failedTotalCritical: 1,
                    failedTotalHigh: 1
                )
    }
}