import spock.lang.Specification
import io.stenic.jpipe.event.Event
import io.stenic.jpipe.plugin.CDInfraAsCodePlugin

class CDInfraAsCodePluginSpec extends Specification {

    // Minimal stand-in for the pipeline script. Records the lock and sh steps
    // in order, so the tests can tell which commands ran while holding the lock.
    static class FakeScript {
        List steps = []
        List locks = []
        List printed = []
        boolean hasChanges = true
        def docker = new FakeDocker()

        def lock(def name, Closure c) {
            locks << name.toString()
            steps << 'lock'
            def result = c()
            steps << 'unlock'
            return result
        }
        def sh(def arg) {
            if (arg instanceof Map) {
                steps << arg.script.toString()
                // git diff --cached --quiet: 1 = staged changes, 0 = none.
                return hasChanges ? 1 : 0
            }
            steps << arg.toString()
            return null
        }
        def dir(String d, Closure c) { c() }
        def git(Map opts) { steps << 'checkout' }
        def sshagent(Map opts, Closure c) { c() }
        def println(def s) { printed << s.toString() }
    }

    static class FakeDocker {
        def image(String name) { return this }
        def inside(String args, Closure c) { c() }
    }

    def newEvent(FakeScript script, String branch = 'main') {
        def event = new Event()
        event.script = script
        event.env = [BRANCH_NAME: branch]
        event.version = '1.2.3'
        return event
    }

    def newPlugin(boolean lockAvailable) {
        def plugin = new CDInfraAsCodePlugin([repository: 'git@host:infra.git', credentialId: 'cred'])
        // hasPlugin() asks the running Jenkins, which does not exist here.
        plugin.metaClass.hasPlugin = { String name -> lockAvailable && name == 'lockable-resources' }
        return plugin
    }

    List matching(FakeScript script, String prefix) {
        return script.steps.findAll { it.startsWith(prefix) }
    }

    def "[CDInfraAsCodePlugin] commits once, inside the lock, when lockable-resources is available"() {
        given:
            def script = new FakeScript()

        when:
            def result = newPlugin(true).doYamlUpdate(newEvent(script))

        then:
            assert script.locks == ['infrarepo-git@host:infra.git']
            assert matching(script, 'checkout').size() == 1
            assert matching(script, 'git commit').size() == 1
            assert matching(script, 'git push') == ['git push origin master']
            // Everything, from checkout to push, happens while holding the lock.
            assert script.steps.first() == 'lock'
            assert script.steps.last() == 'unlock'
            assert result == true
    }

    def "[CDInfraAsCodePlugin] commits once, without a lock, when lockable-resources is not available"() {
        given:
            def script = new FakeScript()

        when:
            def result = newPlugin(false).doYamlUpdate(newEvent(script))

        then:
            assert script.locks == []
            assert matching(script, 'checkout').size() == 1
            assert matching(script, 'git commit').size() == 1
            assert matching(script, 'git push') == ['git push origin master']
            assert result == true
    }

    def "[CDInfraAsCodePlugin] does not commit or push when the file is unchanged"() {
        given:
            def script = new FakeScript(hasChanges: false)

        when:
            def result = newPlugin(lockAvailable).doYamlUpdate(newEvent(script))

        then:
            assert matching(script, 'checkout').size() == 1
            assert matching(script, 'git commit') == []
            assert matching(script, 'git push') == []
            assert script.printed.any { it.contains('skipping commit') }
            assert result == true

        where:
            lockAvailable << [true, false]
    }

    def "[CDInfraAsCodePlugin] skips branches other than cdBranch"() {
        given:
            def script = new FakeScript()

        when:
            def result = newPlugin(true).doYamlUpdate(newEvent(script, 'feature'))

        then:
            assert script.steps == []
            assert script.printed == ['Skipping CDInfraAsCodePlugin']
            assert result == true
    }
}
