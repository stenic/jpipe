# Changelog

All notable changes to this project will be documented in this file. See
[Conventional Commits](https://conventionalcommits.org) for commit guidelines.

# [3.0.0](https://github.com/stenic/jpipe/compare/v2.1.0...v3.0.0) (2026-12-27)


### Bug Fixes

* **sonarqube:** make allowFailure tolerate scan errors instead of rethrowing ([b8cef01](https://github.com/stenic/jpipe/commit/b8cef01017561ea97e5230e84457b950cc3be770))


### BREAKING CHANGES

* **sonarqube:** the effect of an explicit allowFailure on SonarQubePlugin
is reversed. allowFailure: true now tolerates scan errors and
allowFailure: false now fails the build. To keep the current behaviour,
swap the value: replace true with false (or remove the option), and
replace false with true. Pipelines that do not set it are unaffected.

# [2.1.0](https://github.com/stenic/jpipe/compare/v2.0.2...v2.1.0) (2026-12-27)


### Bug Fixes

* build a [skip ci] commit with unreleased commits below it ([6706b9e](https://github.com/stenic/jpipe/commit/6706b9e219e5d05c8f8463aad8a606cdf5d1d9aa))


### Features

* **sonarqube:** support selecting the SonarQube installation ([11f1698](https://github.com/stenic/jpipe/commit/11f169886ef9df804db3ea6b04e3437e4b33965f))

## [2.0.2](https://github.com/stenic/jpipe/compare/v2.0.1...v2.0.2) (2026-12-07)


### Bug Fixes

* do not publish a version the branch moved past ([4bdf1ca](https://github.com/stenic/jpipe/commit/4bdf1ca7db4ab6897185e3483bac892aa4c229a7))

## [2.0.1](https://github.com/stenic/jpipe/compare/v2.0.0...v2.0.1) (2026-07-08)


### Bug Fixes

* hash marker filename when it exceeds Linux's 255-byte limit ([6a0b968](https://github.com/stenic/jpipe/commit/6a0b96848fb3abe644f8d98fe34e64b8abd39c17))

# [2.0.0](https://github.com/stenic/jpipe/compare/v1.5.0...v2.0.0) (2026-07-06)


### Bug Fixes

* distinguish findings from operational scan errors and harden dedup keys ([0466833](https://github.com/stenic/jpipe/commit/04668337d8c2ce9f3327dd0242f81d3e27f541ee))
* keep [skip ci] runs green instead of aborting ([044566b](https://github.com/stenic/jpipe/commit/044566b5328ccd729a388779e27eb062df0cbcac))
* never block the build on a trivy operational error ([9b1858c](https://github.com/stenic/jpipe/commit/9b1858cf108502561822d9dfe519533efc5ee0e4))
* quote the image reference passed to docker inspect ([4ff26d4](https://github.com/stenic/jpipe/commit/4ff26d4700c2d1077e95e25ab99fa61e769d6c0b))
* scope duplicate detection to the scan config and re-signal failed gates ([6ec7d7c](https://github.com/stenic/jpipe/commit/6ec7d7c91587405cbfef8eeb803089edb5da61cf))


### Features

* cache the trivy db and skip duplicate image scans ([94c4cd9](https://github.com/stenic/jpipe/commit/94c4cd97b6247ce46cd07b168c9d6523179a3cd6))


### BREAKING CHANGES

* with allowFailure: true, a trivy operational error
(image pull failure, cache DB lock — any non-zero exit other than the
findings code) now fails the build instead of being swallowed as an
UNSTABLE stage. allowFailure only tolerates vulnerability findings; a
scan that never ran can no longer pass a gate. Pipelines that relied on
allowFailure to ride out transient scan errors will now fail loudly and
should retry instead.

# [1.5.0](https://github.com/stenic/jpipe/compare/v1.4.5...v1.5.0) (2026-06-11)


### Bug Fixes

* don't attach UserInterruption with null user id on [skip ci] abort ([3bfb1f0](https://github.com/stenic/jpipe/commit/3bfb1f03f769be6b4b62dfa587db857ef71876ea))
* repair maven test setup ([09fd98a](https://github.com/stenic/jpipe/commit/09fd98a4dbaee79badc690478a5dc7b4c148f9f9))


### Features

* emit SKIPPED event from SkipCommitPlugin ([5608e9e](https://github.com/stenic/jpipe/commit/5608e9e2327bb5dec2ee7da1954f31af405fe565))

## [1.4.5](https://github.com/stenic/jpipe/compare/v1.4.4...v1.4.5) (2026-03-23)


### Bug Fixes

* use ghcr.io/aquasecurity/trivy instead of deprecated aquasec/trivy ([a2b932d](https://github.com/stenic/jpipe/commit/a2b932d26bf487837a6640fb1b2b0aca04c7b58e))

## [1.4.4](https://github.com/stenic/jpipe/compare/v1.4.3...v1.4.4) (2026-03-10)


### Bug Fixes

* Don't make empty commits ([dfef867](https://github.com/stenic/jpipe/commit/dfef86718dfcf575cd1550eb3784c737556102b2))

## [1.4.3](https://github.com/stenic/jpipe/compare/v1.4.2...v1.4.3) (2024-03-01)


### Bug Fixes

* Final action bump ([513074a](https://github.com/stenic/jpipe/commit/513074a9e46fe1dff9521811d6b955fced05dc43))

## [1.4.2](https://github.com/stenic/jpipe/compare/v1.4.1...v1.4.2) (2024-03-01)


### Bug Fixes

* Update ci components ([250dd1d](https://github.com/stenic/jpipe/commit/250dd1da5fc4413675ba0eb8c14cadd17aa4b061))

## [1.4.1](https://github.com/stenic/jpipe/compare/v1.4.0...v1.4.1) (2024-03-01)


### Bug Fixes

* Bump ci ([0d09881](https://github.com/stenic/jpipe/commit/0d098815ba5df3346c1b6f335a4a82c9a84bf779))

# [1.4.0](https://github.com/stenic/jpipe/compare/v1.3.5...v1.4.0) (2024-02-29)


### Bug Fixes

* Allow locking ([2437233](https://github.com/stenic/jpipe/commit/24372331b00ae8d820d95596a70c626d816a8329))
* Do credential magic to support https ([ceb3656](https://github.com/stenic/jpipe/commit/ceb3656613ba94f3cb953fa464d0007a297435bb))
* Rename config to ensure type: module works ([7facb5c](https://github.com/stenic/jpipe/commit/7facb5cc1ec68a1cf00bb76ab8a6d9abb950469f))
* Syntax error ([6594f78](https://github.com/stenic/jpipe/commit/6594f789e600ef4f69ed35d687801e91cb1c3931))
* **secretScanner:** Correct name ([86e1e57](https://github.com/stenic/jpipe/commit/86e1e57e4e4643198459cac9a4f4c8fee7dd319e))
* **trivy:** Optimizations ([533e37a](https://github.com/stenic/jpipe/commit/533e37a7f872198a2cae9ccb7c48b84e5d3d6af2))
* **trivy:** Switch XML support to JSON ([64e9323](https://github.com/stenic/jpipe/commit/64e9323d33d63f8de3e3bbe10a82a3d09228be66))
* **trivy:** Use correct report location ([9dd41b2](https://github.com/stenic/jpipe/commit/9dd41b21197d23f16d1d7fc680804b1eda0ba7f7))


### Features

* Add support for extra env vars ([22c353e](https://github.com/stenic/jpipe/commit/22c353ea13f60d30766927f6f7bbbb88de10f951))
* **cd:** Add lock if available ([817e736](https://github.com/stenic/jpipe/commit/817e7360c95714510f5aab8040887fa9f219b535))
* **trivy:** Add XML format support ([0fbfb2c](https://github.com/stenic/jpipe/commit/0fbfb2cb154ade88113baf1109d906900325d263))

## [1.3.5](https://github.com/stenic/jpipe/compare/v1.3.4...v1.3.5) (2023-07-05)


### Bug Fixes

* Add version to main build ([1861abc](https://github.com/stenic/jpipe/commit/1861abc9462d17099a56e54ef91de0472c734708))

## [1.3.4](https://github.com/stenic/jpipe/compare/v1.3.3...v1.3.4) (2023-06-21)


### Bug Fixes

* Handle bitbucket key rotation ([3caa92d](https://github.com/stenic/jpipe/commit/3caa92df6822a3066f672e6e050f6eea3d748219))

## [1.3.3](https://github.com/stenic/jpipe/compare/v1.3.2...v1.3.3) (2023-03-24)


### Bug Fixes

* github host-key entry https://github.blog/2023-03-23-we-updated-our-rsa-ssh-host-key/ ([b9a435b](https://github.com/stenic/jpipe/commit/b9a435bcdb4e42fe15f6d0f025e0b9bdf014536b))

## [1.3.2](https://github.com/stenic/jpipe/compare/v1.3.1...v1.3.2) (2023-03-24)


### Bug Fixes

* Format and rebuild image ([068d8ab](https://github.com/stenic/jpipe/commit/068d8ab0b96172ad87a0c0ac781270a43ec21c03))

## [1.3.1](https://github.com/stenic/jpipe/compare/v1.3.0...v1.3.1) (2023-03-24)


### Bug Fixes

* Format and rebuild image ([0bb9752](https://github.com/stenic/jpipe/commit/0bb9752a4ef14556b3fd87526ac7ffea702739ba))

# [1.3.0](https://github.com/stenic/jpipe/compare/v1.2.2...v1.3.0) (2023-03-16)


### Features

* **conventional-commits:** Make the version more semantic ([3d024b8](https://github.com/stenic/jpipe/commit/3d024b86ce1a62d4cf338b8eb08bd825fda890dc))

## [1.2.2](https://github.com/stenic/jpipe/compare/v1.2.1...v1.2.2) (2023-03-15)


### Bug Fixes

* Upgrade to node18 ([2f27018](https://github.com/stenic/jpipe/commit/2f27018873e4ecd408a94c3126df986b850caecb))

## [1.2.1](https://github.com/stenic/jpipe/compare/v1.2.0...v1.2.1) (2023-03-15)


### Bug Fixes

* Use github registry ([6cb4b1c](https://github.com/stenic/jpipe/commit/6cb4b1c4630b205f19725c3b832e885849dd344d))

# [1.2.0](https://github.com/stenic/jpipe/compare/v1.1.3...v1.2.0) (2023-03-15)


### Bug Fixes

* **release:** Fix build ([49c4e5c](https://github.com/stenic/jpipe/commit/49c4e5cc8f5402cfea9205ae7c818bc78575794f))
* Publish jpipe release image ([d003a72](https://github.com/stenic/jpipe/commit/d003a7291540e7430a3702eec39fb724111bde80))
* **cdInfra:** Allow empty commit ([ccf8993](https://github.com/stenic/jpipe/commit/ccf89932360ddf5eb7f7844cd541e869e1e3e292))
* **conventional-commit:** Add extraArgs ([7f647ab](https://github.com/stenic/jpipe/commit/7f647ab1f64dd66c87274f93021ae4ebe7038d5c))
* **docker:** Handle push correct ([6a8b46f](https://github.com/stenic/jpipe/commit/6a8b46fbf88feb802d18137db0de611770c92dcc))
* **plugin:** Allow yq image overwrite ([403565c](https://github.com/stenic/jpipe/commit/403565ca19523f66fad895ee56322dc58bd76f7d))
* **plugin:** Optional cleanup ([c22db82](https://github.com/stenic/jpipe/commit/c22db82bb4024e1eafa48d8f850bdadbd7d84a4c))
* **skip-ci:** Allow users to re-trigger the build ([e003227](https://github.com/stenic/jpipe/commit/e00322795389bd31925eb3fddc5a74b719b5d616))
* **sonarqube:** Cleanup workdir ([a029c8b](https://github.com/stenic/jpipe/commit/a029c8b333bb2d4e11a1f962e1ed283efeebbb1f))
* Docker tags break with uppercase branches ([08dafe1](https://github.com/stenic/jpipe/commit/08dafe1b6ffe04e46c3e0d9ecd3d1778a69faf2d))
* **skip:** Abort build ([6ea9592](https://github.com/stenic/jpipe/commit/6ea9592eb6d0f9ca3c4abd4f5dbb73f54fcdd4d5))
* **trivy:** Split reporting ([27e7df5](https://github.com/stenic/jpipe/commit/27e7df50403316b9b309b673ca30ff3be2719b9d))
* Strip weird chars from version ([e41b90f](https://github.com/stenic/jpipe/commit/e41b90f13bd74a56235f4116b4934ade2fb570eb))
* **trivy:** Report in tmp dir ([362a22d](https://github.com/stenic/jpipe/commit/362a22d33e4cc4985a367d94b3fc1f8bba986d23))
* Strip weird chars from version ([2bc708d](https://github.com/stenic/jpipe/commit/2bc708d2069e3a008b6c0137d86536a441d8cce7))
* **cdInfra:** Allow empty commit ([a48d32d](https://github.com/stenic/jpipe/commit/a48d32d58aa4d41a3ee4f75f62e40ef61e61d5ef))
* **docker:** Also push targets ([c173d30](https://github.com/stenic/jpipe/commit/c173d30678dc506a73da169c67f23845d22a1a3f))
* **docker:** Handle push correct ([2e156e2](https://github.com/stenic/jpipe/commit/2e156e2a8dcbfd3a3d3bd2ff7f31c5a09995eb3b))
* **sonarqube:** Handle allowFailure correct ([91519c7](https://github.com/stenic/jpipe/commit/91519c778b904be16684e6be1ebd59e490bf5835))
* **sonarqube:** Handle allowFailure correct ([2b15e8c](https://github.com/stenic/jpipe/commit/2b15e8cd5875204aac05a0f3cf0c30238dcd74f4))


### Features

* **argocd:** Add argoCDSync plugin ([12d7507](https://github.com/stenic/jpipe/commit/12d750702674d01ab2f86783487e342b80536845))
* **argocd:** Add argoCDSync plugin ([a9fdecb](https://github.com/stenic/jpipe/commit/a9fdecbb036b67d991a4da3c1714cdbad895681a))
* **argocd-sync-plugin:** Allow app sync options ([40e6b63](https://github.com/stenic/jpipe/commit/40e6b631513418c9565119412c0e623d285f79c8))
* **docker:** Add target and extra tags ([defaa0d](https://github.com/stenic/jpipe/commit/defaa0d7412f19ed708908f8dbf986c93d14bc02))
* **docker:** Enable docker cache fetching/pushing ([db2d9c3](https://github.com/stenic/jpipe/commit/db2d9c3387fd26c0b655946c6f1b1f749a734cbc))
* **docker:** Inject build version ([03627eb](https://github.com/stenic/jpipe/commit/03627eb2f66bbf2125247ea74919be9a9d9157fc))
* **docker:** Try to cleanup images ([79fb164](https://github.com/stenic/jpipe/commit/79fb164909ffba78fcf35dca7f16c864ea484c3f))
* **dockerPlugin:** Add buildkit support ([9ef1575](https://github.com/stenic/jpipe/commit/9ef1575bbd71625f3cc9b306f442628fe136afb9))
* **pipeline:** Don't show empty stages ([afa3a7b](https://github.com/stenic/jpipe/commit/afa3a7b0318cf98df6d4fcb7cdfa3e56adb62c68))
* **sonarqube:** Enhance sonarqube options ([5cd86cd](https://github.com/stenic/jpipe/commit/5cd86cdc905124d9f514a23a9cc72392b61c881a))
* **sonarqube:** Set project version ([010bb77](https://github.com/stenic/jpipe/commit/010bb7764efca09e2b87c555c6f3765e3ccee70a))
* **sonarqube:** Set project version ([cded4b7](https://github.com/stenic/jpipe/commit/cded4b7556532df90b9e92b89fb73b39dd6ee14c))
* **trigger:** Allow disable error propagation ([01b22da](https://github.com/stenic/jpipe/commit/01b22dac27b0682f23b607bcf985f86b98608a17))
* **trivy:** Add html report ([7a9304a](https://github.com/stenic/jpipe/commit/7a9304aee6f05e1021a9fd94a30acf005d8896f8))
* **trivy:** Add html report ([a662dcc](https://github.com/stenic/jpipe/commit/a662dccae807149cb3de83834d18abafcd7f33d5))
* Add EcrPlugin to ensure repo's exist ([c7b1ab3](https://github.com/stenic/jpipe/commit/c7b1ab32de159fd1366885a2233b5174fddb7d4f))
* Add SecretFinderPlugin ([3efce71](https://github.com/stenic/jpipe/commit/3efce715ebb45acdac04a857130a9623952c654b))
* Allow always running iac ([2c77e52](https://github.com/stenic/jpipe/commit/2c77e524a75bd515df834303bd955a84a455088f))
* **trigger:** Add triggerBuildPlugin ([e846243](https://github.com/stenic/jpipe/commit/e84624398faa80582dc7309f15ef1cf8fdbbf0e4))
* **trigger:** Allow passing custom params ([9ed5db1](https://github.com/stenic/jpipe/commit/9ed5db11c4d96ebe4f13889ac81bc27407d9a97c))
* **trivy:** Add TrivyPlugin ([b83b638](https://github.com/stenic/jpipe/commit/b83b638e8730924c02ade9425607fe252fce54bd))
* Allow always running iac ([a2dc698](https://github.com/stenic/jpipe/commit/a2dc698144b7ec10a68f8bbdca38604f3d7487a2))

# Changelog

## [1.1.3](https://github.com/stenic/jpipe/compare/v1.1.2...v1.1.3) (2021-02-06)


### Bug Fixes

* **skip-commit:** Set build result before deleting ([ced2dd6](https://github.com/stenic/jpipe/commit/ced2dd62fe07e45b138b966ccc3f41e8bea17215))

## [1.1.2](https://github.com/stenic/jpipe/compare/v1.1.1...v1.1.2) (2021-02-06)


### Bug Fixes

* **skip-commit:** Set build result before deleting ([8c9af46](https://github.com/stenic/jpipe/commit/8c9af46ec5cd18c740b5352e514774d3db694853))

## [1.1.1](https://github.com/stenic/jpipe/compare/v1.1.0...v1.1.1) (2021-02-06)


### Bug Fixes

* **security:** Upgrade dependencies ([bb48243](https://github.com/stenic/jpipe/commit/bb4824317288fe19c5965fd1e69949d1f47104b9))

# [1.1.0](https://github.com/stenic/jpipe/compare/v1.0.0...v1.1.0) (2021-02-06)


### Bug Fixes

* **ci:** Cleanup jenkinsfile ([4143328](https://github.com/stenic/jpipe/commit/414332847e892558f4a729c87f6e222e897ea849))
* **conventional-commit:** Fix host key issue ([add0798](https://github.com/stenic/jpipe/commit/add0798731e7162e563e726db9a26bc6229e7552))
* **docker:** No default for testScript ([bd8c6ea](https://github.com/stenic/jpipe/commit/bd8c6ea87d088940fb4509827cca8da73086105b))
* **docker:** Only push with credentials ([43a1bf1](https://github.com/stenic/jpipe/commit/43a1bf172b08628e0b4138e0be7c0cdd6e94cd56))


### Features

* **docs:** Add a README ([307c8a0](https://github.com/stenic/jpipe/commit/307c8a06d55bef577898e75c83d36ed4ee9733ac))

# 1.0.0 (2021-02-03)


### Features

* Init ([a236b76](https://github.com/stenic/jpipe/commit/a236b765f411f411f9a9edc6bc2be65d2c09e6dd))
