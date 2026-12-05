// Initialisation du serveur Jenkins pour le TP 32 (CI/CD microservices).
// - installe le plugin SonarQube
// - declare les outils SonarScanner et les serveurs SonarQube-Car / SonarQube-Client
// - cree le job pipeline tp32-cicd-microservices branche sur le depot GitHub
import jenkins.model.Jenkins
import hudson.plugins.sonar.SonarGlobalConfiguration
import hudson.plugins.sonar.SonarInstallation
import hudson.plugins.sonar.SonarRunnerInstallation
import org.jenkinsci.plugins.workflow.cps.CpsScmFlowDefinition
import org.jenkinsci.plugins.workflow.job.WorkflowJob
import hudson.plugins.git.BranchSpec
import hudson.plugins.git.GitSCM
import hudson.plugins.git.UserRemoteConfig

def instance = Jenkins.get()
def pluginManager = instance.pluginManager

if (pluginManager.getPlugin('sonar') == null) {
    def plugin = instance.updateCenter.getPlugin('sonar')
    plugin.deploy(true)
    def deadline = System.currentTimeMillis() + 600000L
    while (pluginManager.getPlugin('sonar') == null && System.currentTimeMillis() < deadline) {
        Thread.sleep(3000)
    }
}
println '[init-tp32] plugin sonar charge : ' + (pluginManager.getPlugin('sonar') != null)

// SonarQube est expose en reverse-proxy sous /sonar : l'URL des installations reste relative.
def sonarDescriptor = instance.getDescriptor(SonarGlobalConfiguration.class)
sonarDescriptor.installations = [new SonarRunnerInstallation('SonarScanner', null, null)].toArray(new hudson.tools.Installation[0])
sonarDescriptor.installationsAutoUpdate = false
def servers = []
['SonarQube-Car', 'SonarQube-Client'].each { name ->
    servers << new SonarInstallation(name, 'http://host.docker.internal:9999', 'sonar-token', null)
}
sonarDescriptor.sonarInstallations = servers
sonarDescriptor.save()
println '[init-tp32] serveurs SonarQube configures'

def jobName = 'tp32-cicd-microservices'
if (instance.getItem(jobName) == null) {
    def scm = new GitSCM(
        [new UserRemoteConfig('https://github.com/danimohamed/tp32-jenkins-cicd-microservices.git', null, null, null)],
        [new BranchSpec('*/main')],
        false, [], null, null, []
    )
    def definition = new CpsScmFlowDefinition(scm, 'Jenkinsfile')
    definition.lightweight = true
    def job = instance.createProject(WorkflowJob.class, jobName)
    job.definition = definition
    job.description = 'TP 32 - Pipeline CI/CD microservices : clone GitHub, build Maven, SonarQube, Docker Compose'
    job.save()
    println "[init-tp32] job ${jobName} cree"
}
instance.save()
