// Initialisation du serveur Jenkins pour le TP 32 (CI/CD microservices).
// Le plugin SonarQube et les serveurs SonarQube-Car / SonarQube-Client sont fournis
// par hudson.plugins.sonar.SonarGlobalConfiguration.xml (copie dans JENKINS_HOME au demarrage).
// Ce script cree le job pipeline branche sur le depot GitHub.
import jenkins.model.Jenkins
import org.jenkinsci.plugins.workflow.cps.CpsScmFlowDefinition
import org.jenkinsci.plugins.workflow.job.WorkflowJob
import hudson.plugins.git.BranchSpec
import hudson.plugins.git.GitSCM
import hudson.plugins.git.UserRemoteConfig

def instance = Jenkins.get()
def jobName = 'tp32-cicd-microservices'

if (instance.getItem(jobName) == null) {
    def scm = new GitSCM(
        [new UserRemoteConfig('https://github.com/danimohamed/tp32-jenkins-cicd-microservices.git', null, null, null)],
        [new BranchSpec('*/main')],
        false, [], null, null, []
    )
    def definition = new CpsScmFlowDefinition(scm, 'Jenkinsfile')
    definition.setLightweight(false)
    def job = instance.createProject(WorkflowJob.class, jobName)
    job.setDefinition(definition)
    job.setDescription('TP 32 - Pipeline CI/CD microservices : clone GitHub, build Maven, SonarQube, Docker Compose')
    job.save()
    println "[init-tp32] job $jobName cree"
}
instance.save()
