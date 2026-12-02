// Jenkinsfile for Teedy CI (Chapter 7 lab)
// Student ID: 242210709111
pipeline {
    agent any

    tools {
        // Configured in Jenkins "Global Tool Configuration"
        maven 'maven-3.5.0'
        jdk 'jdk17'
    }

    options {
        // Requires timestamper plugin (installed in Jenkins)
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Maven Build') {
            steps {
                // Package the whole project; tests run in a dedicated stage
                bat 'mvn clean package -DskipTests'
            }
        }

        stage('PMD Static Analysis') {
            steps {
                // XML report for Jenkins warnings parsing + HTML report for browsing.
                // Version pinned: 3.22+ requires Maven 3.6.3+, local tool is Maven 3.5.0
                bat 'mvn -pl docs-core org.apache.maven.plugins:maven-pmd-plugin:3.14.0:pmd -Dformat=xml'
                bat 'mvn -pl docs-core org.apache.maven.plugins:maven-pmd-plugin:3.14.0:pmd -Dformat=html'
            }
        }

        stage('Run Tests') {
            steps {
                // Keep going on test failures so the report is still produced
                bat 'mvn -pl docs-core test -Dmaven.test.failure.ignore=true'
            }
        }

        stage('Generate Test Report') {
            steps {
                bat 'mvn -pl docs-core surefire-report:report'
            }
        }

        stage('Generate JavaDoc') {
            steps {
                // Produces docs-core-*-javadoc.jar (docs-core has no internal deps)
                bat 'mvn -pl docs-core javadoc:jar'
            }
        }
    }

    post {
        always {
            // Unit test results for Jenkins trend charts
            junit allowEmptyResults: true, testResults: '**/target/surefire-reports/TEST-*.xml'
            // HTML reports (Surefire + PMD)
            publishHTML(target: [
                reportName: 'Surefire Test Report',
                reportDir: 'docs-core/target/site',
                reportFiles: 'surefire-report.html',
                keepAll: true,
                alwaysLinkToLastBuild: true,
                allowMissing: true
            ])
            publishHTML(target: [
                reportName: 'PMD Static Analysis Report',
                reportDir: 'docs-core/target',
                reportFiles: 'pmd.html',
                keepAll: true,
                alwaysLinkToLastBuild: true,
                allowMissing: true
            ])
            // Build outputs: executable jar/war, test report html, javadoc jar
            archiveArtifacts artifacts: '**/target/*.jar,**/target/*.war,**/target/pmd.html,**/target/site/surefire-report.html',
                              allowEmptyArchive: true
        }
    }
}
