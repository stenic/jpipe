import spock.lang.Specification
import io.stenic.jpipe.event.Event
import io.stenic.jpipe.plugin.SonarQubePlugin

class SonarQubePluginAllowFailureSpec extends Specification {

    // Minimal stand-in for the pipeline script whose sonar-scanner run fails.
    static class FakeScript {
        List shCommands = []

        def getDocker() { this }
        def image(String name) { this }
        def inside(String args, Closure c) { c() }
        def withSonarQubeEnv(Map opts, Closure c) { c() }
        def sh(def arg) {
            shCommands << arg.toString()
            if (arg.toString().startsWith('sonar-scanner')) {
                throw new RuntimeException('scan failed')
            }
        }
    }

    def newEvent(FakeScript script) {
        def event = new Event()
        event.script = script
        event.version = '1.2.3'
        return event
    }

    List scannerRuns(FakeScript script) {
        return script.shCommands.findAll { it.startsWith('sonar-scanner') }
    }

    def "[SonarQubePlugin] allowFailure true tolerates a failing scan"() {
        given:
            def script = new FakeScript()
            def plugin = new SonarQubePlugin([projectKey: 'app', allowFailure: true])

        when:
            plugin.doSonarScan(newEvent(script))

        then:
            noExceptionThrown()
            assert scannerRuns(script).size() == 1
    }

    def "[SonarQubePlugin] allowFailure false propagates a failing scan"() {
        given:
            def script = new FakeScript()
            def plugin = new SonarQubePlugin([projectKey: 'app', allowFailure: false])

        when:
            plugin.doSonarScan(newEvent(script))

        then:
            def e = thrown(RuntimeException)
            assert e.message == 'scan failed'
    }

    def "[SonarQubePlugin] a failing scan propagates when allowFailure is not set"() {
        given:
            def script = new FakeScript()
            def plugin = new SonarQubePlugin([projectKey: 'app'])

        when:
            plugin.doSonarScan(newEvent(script))

        then:
            def e = thrown(RuntimeException)
            assert e.message == 'scan failed'
    }
}
