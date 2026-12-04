def call(){
    sh"""
    whoami
    curl fconfig.me
    echo "Welcome to Jenkins Library"
    """
}