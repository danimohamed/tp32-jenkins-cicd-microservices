# Jenkins preconfigure pour le TP 32 (CI/CD microservices).
# Le plugin SonarQube et la configuration des outils sont dans l'image ; les jobs
# sont recreés au demarrage par init.groovy.d/init-tp32.groovy.
FROM jenkins/jenkins:lts-jdk21

USER root

COPY plugins.txt /usr/share/jenkins/ref/plugins.txt
RUN mkdir -p /usr/share/jenkins/ref/plugins \
    && cp /usr/share/jenkins/ref/plugins.txt /tmp/plugins.txt \
    && jenkins-plugin-cli --plugins -f /tmp/plugins.txt \
    && chown -R jenkins:jenkins /usr/share/jenkins/ref \
    && chmod -R u+w,go-w /usr/share/jenkins/ref

COPY init-tp32.groovy /usr/share/jenkins/ref/init.groovy.d/init-tp32.groovy
COPY hudson.plugins.sonar.SonarGlobalConfiguration.xml /usr/share/jenkins/ref/hudson.plugins.sonar.SonarGlobalConfiguration.xml

USER jenkins
