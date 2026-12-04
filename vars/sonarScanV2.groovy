// Filename: sonarScanV2.groovy
def call(Map config = [:]){
    def name=config.name 
    def key=config.key 
    def version = config.version 
    def command = config.command 

    if(!key || !command ){
        error "Sonarqube need project key and command to work! "
    }
    script{
        def scannerHome = tool 'sonar-scanner' 
        withSonarQubeEnv(
                credentialsId: 'SONAR-TOKEN',
                installationName: 'sonar-scanner') {
                    script{
                        sh """
                        ${command}
                        """   
                            
                            }
                }
        }
}