package io.stenic.jpipe.plugin

import io.stenic.jpipe.event.Event
import io.stenic.jpipe.event.PipelineHalted

class ConventionalCommitPlugin extends Plugin {

    protected String dockerImage = 'ghcr.io/stenic/jpipe-release:1.3'
    private Boolean useSemanticRelease = false

    private String releaseBranches
    private String prereleaseBranches
    private String extraArgs
    private Boolean useLegacyStrategy
    private List extraEnv

    ConventionalCommitPlugin(Map config = [:]) {
        this.releaseBranches = config.get('releaseBranches', 'master,main')
        this.prereleaseBranches = config.get('prereleaseBranches', 'develop')
        this.useLegacyStrategy = config.get('useLegacyStrategy', false)
        this.extraArgs = config.get('extraArgs', '')
        this.extraEnv = config.get('extraEnv', [])
    }

    public Map getSubscribedEvents() {
        return [
            "${Event.PREPARE}": [
                [{ event -> this.doResolveVersion(event) }, 20],
            ],
            "${Event.PUBLISH}": [
                // Before any plugin pushes an artifact under event.version.
                [{ event -> this.doCheckBranchHead(event) }, -100],
                [{ event -> this.doPublish(event) }, 0],
            ],
        ]
    }

    // The version is resolved in Prepare, but semantic-release only tags it in
    // Publish. If the branch moved in between, semantic-release refuses to
    // release ("local branch is behind the remote one"), so the version is never
    // tagged and the build for the newer commit resolves the same version again.
    // Publishing anyway would push artifacts under a version that is never
    // released, and that the next build overwrites with different content.
    // Stop before Publish instead; the newer commit's build releases this one too.
    // SkipCommitPlugin builds that commit even when it is [skip ci], as long as
    // unreleased commits sit below it.
    //
    // Mirrors semantic-release's own check: the branch is up to date when its
    // remote head is in the local history. Our own release commit
    // (chore(release) [skip ci]) is pushed later in Publish, so it never trips this.
    public void doCheckBranchHead(Event event) {
        if (!this.useSemanticRelease) {
            return
        }

        def script = event.script
        String branch = event.env.BRANCH_NAME
        String remoteHead = ''
        this.withGitRemote(script, event.env) { remote ->
            String out = script.sh(
                script: "git ls-remote ${remote} refs/heads/${branch}",
                returnStdout: true
            ).trim()
            remoteHead = out ? out.split(/\s+/)[0] : ''
        }

        if (remoteHead == '') {
            return
        }

        Boolean inHistory = script.sh(
            script: "git merge-base --is-ancestor ${remoteHead} HEAD",
            returnStatus: true
        ) == 0
        if (!inHistory) {
            this.halt(script, "${branch} moved to ${remoteHead.substring(0, 7)}, ${event.version} is released by the newer build")
        }
    }

    public void doResolveVersion(Event event) {
        event.version = this.findVersion(event.script, event.env)
    }

    private String findVersion(script, env) {
        script.docker.image(this.dockerImage).inside {
            this.runRelease(script, "--dry-run ${this.extraArgs}")

            // Find version
            if (script.fileExists(file: './VERSION')) {
                def version = script.readFile('./VERSION').trim()
                script.sh 'rm -rf ./VERSION'

                version = "v${version}"
                if (this.tagExists(script, version)) {
                    return this.deduplicate(script, version)
                }

                this.useSemanticRelease = true

                return version
            }

            String cleanBranch = env.BRANCH_NAME.replaceAll('[^0-9a-zA-Z-]', '-').toLowerCase()
            String lastTag = this.getLastTag(script).replaceFirst(/-[0-9]+$/, '')
            if (lastTag == '' || this.useLegacyStrategy) {
                return this.deduplicate(script, cleanBranch)
            }

            if (!this.releaseBranches.split(',').contains(env.BRANCH_NAME)) {
                lastTag += "-${cleanBranch}"
            }

            return this.deduplicate(script, lastTag)
        }
    }

    private String deduplicate(script, String version) {
        def i = 1
        def validate = "${version}-${i}"

        while (this.tagExists(script, validate)) {
            i++
            validate = "${version}-${i}"
        }

        return validate
    }

    private runRelease(script, cmdArgs) {
        Boolean configCreated = false
        String configFile = 'release.config.cjs'
        if (!script.fileExists("./${configFile}")) {
            def releasercCfg = script.libraryResource "io/stenic/jpipe/release/${configFile}"
            script.writeFile file: configFile, text: releasercCfg
            configCreated = true
        }

        List env = this.extraEnv + [
            "RELEASE_BRANCHES=${this.releaseBranches}",
            "PRERELEASE_BRANCHES=${this.prereleaseBranches}",
            "GIT_URL=${script.scm.getUserRemoteConfigs()[0].getUrl()}",
        ]

        script.withEnv(env) {
            script.sshagent(credentials: [script.scm.getUserRemoteConfigs()[0].getCredentialsId()]) {
                script.sh "semantic-release ${cmdArgs}"
            }
        }

        if (configCreated) {
            script.sh "rm -rf ./${configFile}"
        }
    }

    private Boolean tagExists(script, tag) {
        return script.sh(script: "git rev-list ${tag} >/dev/null", returnStatus: true) == 0
    }

    private String getLastTag(script) {
        def lastTag = script.sh(script: 'git describe --tags --abbrev=0', returnStdout: true).trim()
        def p = ~'^(v[0-9]+.[0-9]+.[0-9]+)(-.*)?'
        def matcher = p.matcher(lastTag)

        if (matcher.matches()) {
            return matcher[0][1]
        }

        return ''
    }

    public void doPublish(Event event) {
        this.publishVersion(event.version, event.script, event.env)
    }

    Boolean publishVersion(version, script, env) {
        if (this.useSemanticRelease) {
            script.docker.image(this.dockerImage).inside {
                this.runRelease(script, '')
                if (script.fileExists(file: './VERSION')) {
                    script.sh 'rm -rf ./VERSION'
                }
            }

            // semantic-release exits 0 when it declines to release (e.g. the
            // branch moved after doCheckBranchHead). Without the tag the version
            // is not released, so do not let Deploy roll it out.
            if (!this.tagExists(script, version)) {
                this.halt(script, "semantic-release did not tag ${version}")
            }

            return true
        }

        script.sh "git tag ${version}"
        this.withGitRemote(script, env) { remote ->
            script.sh "git push ${remote} ${version}"
        }

        return true
    }

    // Runs body with credentials for the build's git remote, passing the remote
    // to use: the https URL with the credentials in it, or 'origin' over ssh.
    private void withGitRemote(script, env, Closure body) {
        def gitUrl = script.scm.getUserRemoteConfigs()[0].getUrl()
        def credentialsId = script.scm.getUserRemoteConfigs()[0].getCredentialsId()
        if (gitUrl.startsWith('https')) {
            script.withCredentials([script.usernamePassword(
                credentialsId: credentialsId,
                usernameVariable: 'GIT_USERNAME',
                passwordVariable: 'GIT_PASSWORD'
            )]) {
                body(gitUrl.replaceFirst(/https:\/\//, "https://${env.GIT_USERNAME}:${env.GIT_PASSWORD}@"))
            }
        } else {
            script.sshagent(credentials: [credentialsId]) {
                body('origin')
            }
        }
    }

    // Stops the pipeline without failing it: Build and Test passed, there is
    // just nothing to publish. Pipeline.run() skips the remaining stages.
    private void halt(script, String reason) {
        script.currentBuild.description = "Not published: ${reason}"
        throw new PipelineHalted(reason)
    }

}
