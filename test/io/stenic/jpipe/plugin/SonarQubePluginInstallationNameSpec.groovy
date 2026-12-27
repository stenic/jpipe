import spock.lang.Specification
import io.stenic.jpipe.event.Event
import io.stenic.jpipe.plugin.SonarQubePlugin

class SonarQubePluginInstallationNameSpec extends Specification {

    // Minimal stand-in for the pipeline script. Records the arguments of each
    // withSonarQubeEnv call and the sh commands that ran inside it.
    static class FakeScript {
        List sonarEnvs = []
        List shInSonarEnv = []
        boolean inSonarEnv = false

        def getDocker() { this }
        def image(String name) { this }
        def inside(String args, Closure c) { c() }
        def withSonarQubeEnv(Map opts, Closure c) {
            sonarEnvs << opts
            inSonarEnv = true
            try { c() } finally { inSonarEnv = false }
        }
        def sh(def arg) {
            if (inSonarEnv) {
                shInSonarEnv << arg.toString()
            }
        }
    }

    def newEvent(FakeScript script) {
        def event = new Event()
        event.script = script
        event.version = '1.2.3'
        return event
    }

    def "[SonarQubePlugin] passes installationName along with credentialsId when set"() {
        given:
            def script = new FakeScript()
            def plugin = new SonarQubePlugin([
                credentialId: 'my-token',
                projectKey: 'app',
                installationName: 'My SonarQube Server',
            ])

        when:
            plugin.doSonarScan(newEvent(script))

        then:
            assert script.sonarEnvs == [[credentialsId: 'my-token', installationName: 'My SonarQube Server']]
            assert script.shInSonarEnv.size() == 1
            assert script.shInSonarEnv[0].startsWith('sonar-scanner -Dsonar.projectKey=app ')
    }

    def "[SonarQubePlugin] omits the installationName key when not set"() {
        given:
            def script = new FakeScript()
            def plugin = new SonarQubePlugin([projectKey: 'app'])

        when:
            plugin.doSonarScan(newEvent(script))

        then:
            assert script.sonarEnvs == [[credentialsId: 'sonarqube-token']]
            assert !script.sonarEnvs[0].containsKey('installationName')
            assert script.shInSonarEnv.size() == 1
    }
}
