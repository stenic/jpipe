import spock.lang.Specification
import io.stenic.jpipe.event.Event
import io.stenic.jpipe.event.PipelineHalted
import io.stenic.jpipe.plugin.ConventionalCommitPlugin

class ConventionalCommitPluginSpec extends Specification {

    static final String LOCAL = '1111111aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa'
    static final String MOVED = '2222222bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb'

    // Minimal stand-in for the pipeline script. Records sh commands and answers
    // the git commands the plugin runs from configurable state.
    static class FakeScript {
        List shCommands = []
        List sshCredentials = []
        // Output of `git ls-remote` ('' = branch not on the remote).
        String lsRemote = "${LOCAL}\trefs/heads/main"
        // Commits in the local history, for `git merge-base --is-ancestor`.
        List history = [LOCAL]
        // Tags `git rev-list <tag>` finds.
        List tags = []
        // Tags the real semantic-release run creates.
        List releaseTags = []
        String gitUrl = 'git@github.com:org/repo.git'
        Map currentBuild = [:]
        Map scm

        FakeScript() {
            def self = this
            this.scm = [getUserRemoteConfigs: { ->
                [[getUrl: { -> self.gitUrl }, getCredentialsId: { -> 'git-creds' }]]
            }]
        }

        def sh(def arg) {
            String cmd = arg instanceof Map ? arg.script.toString() : arg.toString()
            shCommands << cmd
            if (cmd.startsWith('git ls-remote')) {
                return lsRemote
            }
            if (cmd.startsWith('git merge-base --is-ancestor')) {
                return history.contains(cmd.tokenize()[3]) ? 0 : 1
            }
            if (cmd.startsWith('git rev-list')) {
                return tags.contains(cmd.tokenize()[2]) ? 0 : 128
            }
            if (cmd.startsWith('semantic-release')) {
                tags.addAll(releaseTags)
            }
            return arg instanceof Map && arg.returnStatus ? 0 : ''
        }
        def sshagent(Map opts, Closure c) { sshCredentials << opts.credentials; c() }
        def usernamePassword(Map opts) { opts }
        def withCredentials(List creds, Closure c) { c() }
        def withEnv(List env, Closure c) { c() }
        def fileExists(def f) { true }
        def libraryResource(String path) { '' }
        def writeFile(Map opts) { }
        def getDocker() {
            [image: { String name -> [inside: { Closure c -> c() }] }]
        }
    }

    def newEvent(FakeScript script) {
        def event = new Event()
        event.script = script
        event.env = [BRANCH_NAME: 'main', GIT_USERNAME: 'user', GIT_PASSWORD: 'pass']
        event.version = 'v1.2.0'
        return event
    }

    def releasingPlugin() {
        def plugin = new ConventionalCommitPlugin()
        plugin.@useSemanticRelease = true
        return plugin
    }

    def "[ConventionalCommitPlugin] checks the branch before any publish listener"() {
        when:
            // Keys are GStrings, so look them up by their string value.
            def publish = new ConventionalCommitPlugin().getSubscribedEvents()
                .find { name, listeners -> name.toString() == Event.PUBLISH }.value

        then:
            assert publish.collect { it[1] }.min() == -100
    }

    def "[ConventionalCommitPlugin] publishes when the branch has not moved"() {
        given:
            def script = new FakeScript()

        when:
            releasingPlugin().doCheckBranchHead(newEvent(script))

        then:
            notThrown(PipelineHalted)
            assert script.shCommands.contains('git ls-remote origin refs/heads/main')
            assert script.sshCredentials == [['git-creds']]
    }

    def "[ConventionalCommitPlugin] halts before publishing when the branch moved"() {
        given:
            def script = new FakeScript(lsRemote: "${MOVED}\trefs/heads/main")

        when:
            releasingPlugin().doCheckBranchHead(newEvent(script))

        then:
            def halted = thrown(PipelineHalted)
            assert halted.message == 'main moved to 2222222, v1.2.0 is released by the newer build'
            assert script.currentBuild.description == "Not published: ${halted.message}"
            assert script.currentBuild.result == null
    }

    def "[ConventionalCommitPlugin] publishes when the remote head is already in the local history"() {
        given:
            def script = new FakeScript(lsRemote: "${MOVED}\trefs/heads/main", history: [LOCAL, MOVED])

        when:
            releasingPlugin().doCheckBranchHead(newEvent(script))

        then:
            notThrown(PipelineHalted)
    }

    def "[ConventionalCommitPlugin] publishes when the branch is not on the remote"() {
        given:
            def script = new FakeScript(lsRemote: '')

        when:
            releasingPlugin().doCheckBranchHead(newEvent(script))

        then:
            notThrown(PipelineHalted)
            assert !script.shCommands.any { it.startsWith('git merge-base') }
    }

    def "[ConventionalCommitPlugin] does not check the branch when semantic-release does not release"() {
        given:
            def script = new FakeScript(lsRemote: "${MOVED}\trefs/heads/main")

        when:
            new ConventionalCommitPlugin().doCheckBranchHead(newEvent(script))

        then:
            notThrown(PipelineHalted)
            assert script.shCommands == []
    }

    def "[ConventionalCommitPlugin] uses the https remote with credentials"() {
        given:
            def script = new FakeScript(gitUrl: 'https://github.com/org/repo.git')

        when:
            releasingPlugin().doCheckBranchHead(newEvent(script))

        then:
            assert script.shCommands.contains('git ls-remote https://user:pass@github.com/org/repo.git refs/heads/main')
            assert script.sshCredentials == []
    }

    def "[ConventionalCommitPlugin] proceeds to deploy once semantic-release tagged the version"() {
        given:
            def script = new FakeScript(releaseTags: ['v1.2.0'])
            def event = newEvent(script)

        when:
            def published = releasingPlugin().publishVersion(event.version, script, event.env)

        then:
            notThrown(PipelineHalted)
            assert published == true
            assert script.shCommands.contains('semantic-release ')
    }

    def "[ConventionalCommitPlugin] halts before deploy when semantic-release did not tag the version"() {
        given:
            def script = new FakeScript(releaseTags: [])
            def event = newEvent(script)

        when:
            releasingPlugin().publishVersion(event.version, script, event.env)

        then:
            def halted = thrown(PipelineHalted)
            assert halted.message == 'semantic-release did not tag v1.2.0'
    }

    def "[ConventionalCommitPlugin] pushes a plain tag when not using semantic-release"() {
        given:
            def script = new FakeScript()
            def event = newEvent(script)

        when:
            new ConventionalCommitPlugin().publishVersion('main-1', script, event.env)

        then:
            assert script.shCommands == ['git tag main-1', 'git push origin main-1']
    }
}
