# Changelog

All notable changes to this project will be documented in this file.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/), this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html) and to [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/).

## [Unreleased]

## v[0.3.0] (2026-12-02)

### Feature

- add a tizen tv app to the new project wizard [`9ecda38`](https://github.com/IhToN/jb-webos-studio/commit/9ecda38)
- choose the device and certificate profile of a run [`dfc1989`](https://github.com/IhToN/jb-webos-studio/commit/dfc1989)
- add a devices dialog to the tizen tv menu [`0019a52`](https://github.com/IhToN/jb-webos-studio/commit/0019a52)
- list and connect devices with sdb [`ea86f5c`](https://github.com/IhToN/jb-webos-studio/commit/ea86f5c)
- start the service of the sdk for its tools [`fb5314b`](https://github.com/IhToN/jb-webos-studio/commit/fb5314b)
- give each platform one submenu in the tools menu [`1fb9c14`](https://github.com/IhToN/jb-webos-studio/commit/1fb9c14)
- open the tools of the sdk from the tools menu [`40ea6a0`](https://github.com/IhToN/jb-webos-studio/commit/40ea6a0)
- find the graphical tools of the sdk and its service [`544de15`](https://github.com/IhToN/jb-webos-studio/commit/544de15)
- add the tizen app run configuration [`7603b63`](https://github.com/IhToN/jb-webos-studio/commit/7603b63)
- add the tz arguments that take an app to a device [`427cbbb`](https://github.com/IhToN/jb-webos-studio/commit/427cbbb)
- recognise the folder of a tizen web app [`49f0211`](https://github.com/IhToN/jb-webos-studio/commit/49f0211)
- build command lines for the tz tool of the sdk [`fe86574`](https://github.com/IhToN/jb-webos-studio/commit/fe86574)
- add the sdk folder to the settings page [`2bdad97`](https://github.com/IhToN/jb-webos-studio/commit/2bdad97)
- locate the sdk that samsung's vs code extension installs [`4e61daf`](https://github.com/IhToN/jb-webos-studio/commit/4e61daf)

### Bug Fixes

- suggest only devices that are ready for a run [`8fb19e9`](https://github.com/IhToN/jb-webos-studio/commit/8fb19e9)
- label the device field of a run as device [`ccc6671`](https://github.com/IhToN/jb-webos-studio/commit/ccc6671)
- use sentence case for the extension link [`c9e8538`](https://github.com/IhToN/jb-webos-studio/commit/c9e8538)
- call the sdk service over http 1.1 [`7c5ce00`](https://github.com/IhToN/jb-webos-studio/commit/7c5ce00)
- keep a started sdk service alive and initialise it [`28d2b35`](https://github.com/IhToN/jb-webos-studio/commit/28d2b35)
- stop using platform methods that the next ide version removes [`53702d9`](https://github.com/IhToN/jb-webos-studio/commit/53702d9)

### Continuous Integration

- shorten the pull request checks [`0d14131`](https://github.com/IhToN/jb-webos-studio/commit/0d14131)

### Documentation

- update changelog - 0.3.0 [`ea0b91d`](https://github.com/IhToN/jb-webos-studio/commit/ea0b91d)
- update changelog - 0.2.2 [`a6b19e4`](https://github.com/IhToN/jb-webos-studio/commit/a6b19e4)
- describe tizen devices, certificate profiles and the wizard [`671a97e`](https://github.com/IhToN/jb-webos-studio/commit/671a97e)
- update changelog - 0.2.2 [`2c02ebb`](https://github.com/IhToN/jb-webos-studio/commit/2c02ebb)
- update changelog - 0.2.2 [`3b3074a`](https://github.com/IhToN/jb-webos-studio/commit/3b3074a)
- say the tizen tools no longer need visual studio code [`9c8f16b`](https://github.com/IhToN/jb-webos-studio/commit/9c8f16b)
- point to the platform submenus of the tools menu [`f7ef711`](https://github.com/IhToN/jb-webos-studio/commit/f7ef711)
- describe the tizen sdk menu [`659c7d9`](https://github.com/IhToN/jb-webos-studio/commit/659c7d9)
- describe the tizen tv support [`95321dd`](https://github.com/IhToN/jb-webos-studio/commit/95321dd)
- update changelog - 0.2.2 [`1db1c3e`](https://github.com/IhToN/jb-webos-studio/commit/1db1c3e)
- update changelog - 0.2.2 [`49aaa93`](https://github.com/IhToN/jb-webos-studio/commit/49aaa93)
- describe where platform code lives [`d733d95`](https://github.com/IhToN/jb-webos-studio/commit/d733d95)
- update changelog - 0.2.1 [`0510932`](https://github.com/IhToN/jb-webos-studio/commit/0510932)
- update changelog - v0.2.1 [`e920c9b`](https://github.com/IhToN/jb-webos-studio/commit/e920c9b)

### Test

- cover the new project wizard [`0dee883`](https://github.com/IhToN/jb-webos-studio/commit/0dee883)
- cover the certificate profile of a run [`4065345`](https://github.com/IhToN/jb-webos-studio/commit/4065345)
- check the tizen devices action is registered [`38afdd2`](https://github.com/IhToN/jb-webos-studio/commit/38afdd2)
- cover the sdb device commands [`49bd0cb`](https://github.com/IhToN/jb-webos-studio/commit/49bd0cb)
- refuse upgrade requests in the stand-in sdk service [`9769572`](https://github.com/IhToN/jb-webos-studio/commit/9769572)
- cover initialising a started sdk service [`7bad3f7`](https://github.com/IhToN/jb-webos-studio/commit/7bad3f7)
- cover starting the sdk service [`34d1e8f`](https://github.com/IhToN/jb-webos-studio/commit/34d1e8f)
- check the platform submenus of the tools menu [`e6f41b4`](https://github.com/IhToN/jb-webos-studio/commit/e6f41b4)
- check the tizen sdk menu is registered [`68a498f`](https://github.com/IhToN/jb-webos-studio/commit/68a498f)
- cover the sdk tools and the service check [`3c67b01`](https://github.com/IhToN/jb-webos-studio/commit/3c67b01)
- cover the tizen app run configuration [`9355cd9`](https://github.com/IhToN/jb-webos-studio/commit/9355cd9)
- cover the tz arguments [`882b7a8`](https://github.com/IhToN/jb-webos-studio/commit/882b7a8)
- cover the tz command lines [`0fc6bf1`](https://github.com/IhToN/jb-webos-studio/commit/0fc6bf1)
- cover the sdk folder setting [`ff546b4`](https://github.com/IhToN/jb-webos-studio/commit/ff546b4)
- cover finding the sdk folder [`102e922`](https://github.com/IhToN/jb-webos-studio/commit/102e922)
- follow the renamed webOS settings [`889787d`](https://github.com/IhToN/jb-webos-studio/commit/889787d)
- follow the renamed command-line helpers [`3ecf55b`](https://github.com/IhToN/jb-webos-studio/commit/3ecf55b)
- move the webOS tests next to the code they cover [`aa0bda9`](https://github.com/IhToN/jb-webos-studio/commit/aa0bda9)

### Build

- bump the version to 0.3.0 [`a97162f`](https://github.com/IhToN/jb-webos-studio/commit/a97162f)
- bump org.jetbrains.kotlin.jvm from 2.2.21 to 2.4.21 [`666e1a9`](https://github.com/IhToN/jb-webos-studio/commit/666e1a9)
- bump org.jetbrains:annotations from 26.0.2 to 26.1.0 [`5dda22a`](https://github.com/IhToN/jb-webos-studio/commit/5dda22a)
- bump gradle-wrapper from 9.7.1 to 9.9.3 [`661becc`](https://github.com/IhToN/jb-webos-studio/commit/661becc)
- bump actions/checkout from 5 to 7 [`ab73a91`](https://github.com/IhToN/jb-webos-studio/commit/ab73a91)
- bump jtalk/url-health-check-action from 4 to 5 [`8733bef`](https://github.com/IhToN/jb-webos-studio/commit/8733bef)
- bump codecov/codecov-action from 5 to 7 [`1cbd30f`](https://github.com/IhToN/jb-webos-studio/commit/1cbd30f)
- verify the plugin against two ides unless asked for all [`b5b6d36`](https://github.com/IhToN/jb-webos-studio/commit/b5b6d36)
- bump the version to 0.2.2 [`9529500`](https://github.com/IhToN/jb-webos-studio/commit/9529500)

### Style

- make the letter of the tizen icon bolder [`6a73392`](https://github.com/IhToN/jb-webos-studio/commit/6a73392)

### Refactor

- build the run arguments with a list builder [`347f14c`](https://github.com/IhToN/jb-webos-studio/commit/347f14c)
- drop the tz commands nothing runs yet [`d0a84b8`](https://github.com/IhToN/jb-webos-studio/commit/d0a84b8)
- give the webOS settings their own section [`d20d4ea`](https://github.com/IhToN/jb-webos-studio/commit/d20d4ea)
- name the shared command-line helpers after what they do [`e29ad1f`](https://github.com/IhToN/jb-webos-studio/commit/e29ad1f)
- move the webOS code into its own package [`3ba2d3c`](https://github.com/IhToN/jb-webos-studio/commit/3ba2d3c)

### Other

- Merge pull request #117 from IhToN/build/release-0.3.0 [`24765cb`](https://github.com/IhToN/jb-webos-studio/commit/24765cb)
- Merge pull request #116 from IhToN/feat/tizen-devices [`2c64f40`](https://github.com/IhToN/jb-webos-studio/commit/2c64f40)
- Merge pull request #114 from IhToN/feat/tizen-sdk [`6cb4c6b`](https://github.com/IhToN/jb-webos-studio/commit/6cb4c6b)
- Merge pull request #113 from IhToN/dependabot/gradle/org.jetbrains.kotlin.jvm-2.4.21 [`340ccfd`](https://github.com/IhToN/jb-webos-studio/commit/340ccfd)
- Merge pull request #111 from IhToN/dependabot/gradle/org.jetbrains-annotations-26.1.0 [`2869b13`](https://github.com/IhToN/jb-webos-studio/commit/2869b13)
- Merge pull request #110 from IhToN/dependabot/gradle/gradle-wrapper-9.9.3 [`a3d2396`](https://github.com/IhToN/jb-webos-studio/commit/a3d2396)
- Merge pull request #109 from IhToN/dependabot/github_actions/actions/checkout-7 [`eb23e82`](https://github.com/IhToN/jb-webos-studio/commit/eb23e82)
- Merge pull request #108 from IhToN/dependabot/github_actions/jtalk/url-health-check-action-5 [`c0696b5`](https://github.com/IhToN/jb-webos-studio/commit/c0696b5)
- Merge pull request #107 from IhToN/dependabot/github_actions/codecov/codecov-action-7 [`9cde8ab`](https://github.com/IhToN/jb-webos-studio/commit/9cde8ab)
- Merge pull request #106 from IhToN/fix/removed-platform-api [`393bcf0`](https://github.com/IhToN/jb-webos-studio/commit/393bcf0)
- Merge pull request #105 from IhToN/ci/faster-checks [`e74ecd4`](https://github.com/IhToN/jb-webos-studio/commit/e74ecd4)
- Merge pull request #104 from IhToN/refactor/platforms [`35001d3`](https://github.com/IhToN/jb-webos-studio/commit/35001d3)
- Merge pull request #103 from IhToN/changelog-update-v0.2.1 [`818030a`](https://github.com/IhToN/jb-webos-studio/commit/818030a)

## v[0.2.1] (2026-12-01)

### Feature

- rename the plugin to BigScreen Studio [`ba79a46`](https://github.com/IhToN/jb-webos-studio/commit/ba79a46)
- show CTV in the plugin logo [`294eab0`](https://github.com/IhToN/jb-webos-studio/commit/294eab0)

### Continuous Integration

- list dependency updates in the release notes [`fab0741`](https://github.com/IhToN/jb-webos-studio/commit/fab0741)
- list only features and fixes in the release notes [`19bd6eb`](https://github.com/IhToN/jb-webos-studio/commit/19bd6eb)
- let the release workflow create its changelog branch [`55e4359`](https://github.com/IhToN/jb-webos-studio/commit/55e4359)

### Documentation

- update changelog - 0.2.1 [`ac130e3`](https://github.com/IhToN/jb-webos-studio/commit/ac130e3)
- update changelog - 0.2.1 [`119c80a`](https://github.com/IhToN/jb-webos-studio/commit/119c80a)
- use the name BigScreen Studio [`ce1bf05`](https://github.com/IhToN/jb-webos-studio/commit/ce1bf05)
- update changelog - 0.2.0 [`8fde12b`](https://github.com/IhToN/jb-webos-studio/commit/8fde12b)

### Test

- expect the plugin name BigScreen Studio [`2ad4a0e`](https://github.com/IhToN/jb-webos-studio/commit/2ad4a0e)

### Build

- bump the version to 0.2.1 [`5e4b310`](https://github.com/IhToN/jb-webos-studio/commit/5e4b310)

### Other

- Merge pull request #102 from IhToN/feat/rename-bigscreen-studio [`e96e34e`](https://github.com/IhToN/jb-webos-studio/commit/e96e34e)
- Merge pull request #101 from IhToN/ci/user-facing-release-notes [`cdafdef`](https://github.com/IhToN/jb-webos-studio/commit/cdafdef)
- Merge pull request #100 from IhToN/ci/release-changelog-pr [`51a73e4`](https://github.com/IhToN/jb-webos-studio/commit/51a73e4)

## v[0.2.0] (2026-12-01)

### Feature

- link to the simulator download from the editor [`b22fd60`](https://github.com/IhToN/jb-webos-studio/commit/b22fd60)
- run an app in the webOS TV simulator [`74a40dc`](https://github.com/IhToN/jb-webos-studio/commit/74a40dc)
- offer a webOS app in the New Project wizard [`9d104a6`](https://github.com/IhToN/jb-webos-studio/commit/9d104a6)
- inspect an app from the apps dialog [`f0faeb6`](https://github.com/IhToN/jb-webos-studio/commit/f0faeb6)
- open the web inspector after launching the app [`9391255`](https://github.com/IhToN/jb-webos-studio/commit/9391255)
- open the web inspector of an app on a device [`a1a93fa`](https://github.com/IhToN/jb-webos-studio/commit/a1a93fa)
- complete and validate appinfo.json with a schema [`a5864e3`](https://github.com/IhToN/jb-webos-studio/commit/a5864e3)
- manage the apps of a device from a dialog [`6437a8c`](https://github.com/IhToN/jb-webos-studio/commit/6437a8c)
- list, launch, close and remove the apps of a device [`3e7c7bd`](https://github.com/IhToN/jb-webos-studio/commit/3e7c7bd)
- read the installed and running apps printed by the cli [`082f9fd`](https://github.com/IhToN/jb-webos-studio/commit/082f9fd)
- manage devices from a dialog [`7d2424b`](https://github.com/IhToN/jb-webos-studio/commit/7d2424b)
- add, change, remove and set the default device [`8a610ff`](https://github.com/IhToN/jb-webos-studio/commit/8a610ff)
- run an app from its folder or appinfo.json [`45a2d8a`](https://github.com/IhToN/jb-webos-studio/commit/45a2d8a)
- add the webOS App run configuration [`23e1839`](https://github.com/IhToN/jb-webos-studio/commit/23e1839)
- read appinfo.json and locate built packages [`74a2df9`](https://github.com/IhToN/jb-webos-studio/commit/74a2df9)
- run several cli commands as one process [`7cd7039`](https://github.com/IhToN/jb-webos-studio/commit/7cd7039)

### Bug Fixes

- open appinfo.json without an internal platform call [`a68878f`](https://github.com/IhToN/jb-webos-studio/commit/a68878f)
- allow editing and running while the ide is indexing [`b8e4c69`](https://github.com/IhToN/jb-webos-studio/commit/b8e4c69)
- do not report a command the ide ended as failed [`12a43e5`](https://github.com/IhToN/jb-webos-studio/commit/12a43e5)
- say why the device list could not be loaded [`0664b05`](https://github.com/IhToN/jb-webos-studio/commit/0664b05)
- answer the passphrase prompt only when it appears [`869123c`](https://github.com/IhToN/jb-webos-studio/commit/869123c)
- show the node interpreter label without its mnemonic marker [`a59e641`](https://github.com/IhToN/jb-webos-studio/commit/a59e641)
- accept folder names with spaces and hyphens [`4dce2fc`](https://github.com/IhToN/jb-webos-studio/commit/4dce2fc)

### Documentation

- update changelog - 0.2.0 [`2020a39`](https://github.com/IhToN/jb-webos-studio/commit/2020a39)
- describe running an app in the simulator [`0bf8d5a`](https://github.com/IhToN/jb-webos-studio/commit/0bf8d5a)
- add a checklist for verifying a release on a real tv [`4a9b545`](https://github.com/IhToN/jb-webos-studio/commit/4a9b545)
- describe the current features and setup in the readme [`0aeda66`](https://github.com/IhToN/jb-webos-studio/commit/0aeda66)
- update changelog - 0.1.7 [`9396439`](https://github.com/IhToN/jb-webos-studio/commit/9396439)
- update changelog - 0.1.7 [`335dfdd`](https://github.com/IhToN/jb-webos-studio/commit/335dfdd)
- update changelog - 0.1.7 [`66a27af`](https://github.com/IhToN/jb-webos-studio/commit/66a27af)
- update changelog - 0.1.7 [`afc4363`](https://github.com/IhToN/jb-webos-studio/commit/afc4363)

### Test

- check that the new project opens appinfo.json [`b315b3d`](https://github.com/IhToN/jb-webos-studio/commit/b315b3d)
- check the configuration is available while indexing [`8714fd3`](https://github.com/IhToN/jb-webos-studio/commit/8714fd3)
- cover the simulator target [`d68c55d`](https://github.com/IhToN/jb-webos-studio/commit/d68c55d)
- create a project on a real cli [`31fffe5`](https://github.com/IhToN/jb-webos-studio/commit/31fffe5)
- cover the wizard fields and project creation [`32c6f4c`](https://github.com/IhToN/jb-webos-studio/commit/32c6f4c)
- cover when a finished console command is reported [`92b4253`](https://github.com/IhToN/jb-webos-studio/commit/92b4253)
- start an inspector session on a real cli with a stand-in tv [`2dc8a37`](https://github.com/IhToN/jb-webos-studio/commit/2dc8a37)
- cover the inspector address and the run steps [`93750d1`](https://github.com/IhToN/jb-webos-studio/commit/93750d1)
- cover schema mapping, validation and completion [`69a463c`](https://github.com/IhToN/jb-webos-studio/commit/69a463c)
- check the app operations on a real cli with a stand-in tv [`9ea79b8`](https://github.com/IhToN/jb-webos-studio/commit/9ea79b8)
- cover the app operations of a device [`bfd3bbe`](https://github.com/IhToN/jb-webos-studio/commit/bfd3bbe)
- cover the installed and running app lists [`7e6762b`](https://github.com/IhToN/jb-webos-studio/commit/7e6762b)
- check device operations and key retrieval on a real cli [`94f0445`](https://github.com/IhToN/jb-webos-studio/commit/94f0445)
- cover device settings, operations and the passphrase prompt [`5cbb2c6`](https://github.com/IhToN/jb-webos-studio/commit/5cbb2c6)
- list devices through the device manager [`ed92d16`](https://github.com/IhToN/jb-webos-studio/commit/ed92d16)
- skip node and cli dependent tests instead of failing them [`cc7ae2b`](https://github.com/IhToN/jb-webos-studio/commit/cc7ae2b)
- check the built commands against a real cli install [`efdad37`](https://github.com/IhToN/jb-webos-studio/commit/efdad37)
- run the package, install and launch chain [`bf515a7`](https://github.com/IhToN/jb-webos-studio/commit/bf515a7)
- cover settings, validation and creation from context [`ce438a7`](https://github.com/IhToN/jb-webos-studio/commit/ce438a7)
- cover appinfo.json reading and package lookup [`c899ffc`](https://github.com/IhToN/jb-webos-studio/commit/c899ffc)
- cover running cli commands in sequence [`6c54703`](https://github.com/IhToN/jb-webos-studio/commit/6c54703)
- cover folder name validation [`f3dc4bd`](https://github.com/IhToN/jb-webos-studio/commit/f3dc4bd)

### Build

- bump the version to 0.2.0 [`1363813`](https://github.com/IhToN/jb-webos-studio/commit/1363813)
- rerun the tests when the real cli folder changes [`73ee516`](https://github.com/IhToN/jb-webos-studio/commit/73ee516)
- add a task to run the plugin in a locally installed ide [`6139751`](https://github.com/IhToN/jb-webos-studio/commit/6139751)
- use multi-dollar interpolation in changelog header regex [`638ec31`](https://github.com/IhToN/jb-webos-studio/commit/638ec31)
- migrate to IntelliJ Platform Gradle Plugin 2.x [`8baa9ae`](https://github.com/IhToN/jb-webos-studio/commit/8baa9ae)
- Bump org.jetbrains:marketplace-zip-signer [`6b01746`](https://github.com/IhToN/jb-webos-studio/commit/6b01746)
- Bump actions/upload-artifact from 4 to 5 [`71f5652`](https://github.com/IhToN/jb-webos-studio/commit/71f5652)
- Bump org.jetbrains.kotlin.jvm from 2.1.10 to 2.2.21 [`3267a1a`](https://github.com/IhToN/jb-webos-studio/commit/3267a1a)
- Bump gradle/actions from 4 to 5 [`35f37b1`](https://github.com/IhToN/jb-webos-studio/commit/35f37b1)
- Bump actions/setup-java from 4 to 5 [`7f6cc01`](https://github.com/IhToN/jb-webos-studio/commit/7f6cc01)
- Bump JetBrains/qodana-action from 2024.3 to 2025.2 [`badd24c`](https://github.com/IhToN/jb-webos-studio/commit/badd24c)
- Bump org.jetbrains.qodana from 2024.3.4 to 2025.2.1 [`8567b75`](https://github.com/IhToN/jb-webos-studio/commit/8567b75)
- Bump actions/checkout from 4 to 5 [`e3d31a3`](https://github.com/IhToN/jb-webos-studio/commit/e3d31a3)
- Bump org.jetbrains.kotlinx:kotlinx-serialization-json [`25df5d9`](https://github.com/IhToN/jb-webos-studio/commit/25df5d9)
- Bump org.gradle.toolchains.foojay-resolver-convention [`c6da519`](https://github.com/IhToN/jb-webos-studio/commit/c6da519)

### Refactor

- address Qodana findings in the project generator [`977d58b`](https://github.com/IhToN/jb-webos-studio/commit/977d58b)
- share the default app properties [`d57f281`](https://github.com/IhToN/jb-webos-studio/commit/d57f281)
- use sentence capitalization for the inspector option [`3400e14`](https://github.com/IhToN/jb-webos-studio/commit/3400e14)
- describe a failed cli command in one place [`099a9d5`](https://github.com/IhToN/jb-webos-studio/commit/099a9d5)
- silence the title capitalization check for the product name [`43c45b2`](https://github.com/IhToN/jb-webos-studio/commit/43c45b2)
- name the cli command behind each device operation [`3365737`](https://github.com/IhToN/jb-webos-studio/commit/3365737)
- run a command to completion in one place [`6ea7076`](https://github.com/IhToN/jb-webos-studio/commit/6ea7076)
- extract the folder chooser field [`c0ec85f`](https://github.com/IhToN/jb-webos-studio/commit/c0ec85f)
- address Qodana capitalization and operator findings [`4189048`](https://github.com/IhToN/jb-webos-studio/commit/4189048)
- run the CLI through Node in the Run tool window [`7b89bf7`](https://github.com/IhToN/jb-webos-studio/commit/7b89bf7)

### Other

- Merge pull request #99 from IhToN/feat/simulator [`a33e8cb`](https://github.com/IhToN/jb-webos-studio/commit/a33e8cb)
- Merge remote-tracking branch 'origin/main' into feat/simulator [`9ef6da2`](https://github.com/IhToN/jb-webos-studio/commit/9ef6da2)
- Merge pull request #98 from IhToN/chore/release-0.2.0 [`b4c4aec`](https://github.com/IhToN/jb-webos-studio/commit/b4c4aec)
- Merge pull request #97 from IhToN/feat/appinfo-schema [`6bd6e5c`](https://github.com/IhToN/jb-webos-studio/commit/6bd6e5c)
- Merge pull request #92 from IhToN/feat/app-management [`73a314b`](https://github.com/IhToN/jb-webos-studio/commit/73a314b)
- Merge pull request #95 from IhToN/feat/new-project [`fd19b60`](https://github.com/IhToN/jb-webos-studio/commit/fd19b60)
- Merge pull request #94 from IhToN/feat/web-inspector [`07f9cdd`](https://github.com/IhToN/jb-webos-studio/commit/07f9cdd)
- Merge pull request #93 from IhToN/feat/appinfo-schema [`cb91ecd`](https://github.com/IhToN/jb-webos-studio/commit/cb91ecd)
- Merge pull request #91 from IhToN/feat/run-configuration [`69713e8`](https://github.com/IhToN/jb-webos-studio/commit/69713e8)
- Merge pull request #90 from IhToN/refactor/phase-1-foundations [`05b46bd`](https://github.com/IhToN/jb-webos-studio/commit/05b46bd)
- Merge pull request #89 from IhToN/build/intellij-platform-gradle-plugin-2 [`784384b`](https://github.com/IhToN/jb-webos-studio/commit/784384b)
- Merge remote-tracking branch 'origin/main' into build/intellij-platform-gradle-plugin-2 [`c7bb9dd`](https://github.com/IhToN/jb-webos-studio/commit/c7bb9dd)
- Merge pull request #84 from IhToN/dependabot/gradle/org.jetbrains-marketplace-zip-signer-0.1.43 [`78d6975`](https://github.com/IhToN/jb-webos-studio/commit/78d6975)
- Merge pull request #88 from IhToN/dependabot/github_actions/actions/upload-artifact-5 [`2358377`](https://github.com/IhToN/jb-webos-studio/commit/2358377)
- Merge pull request #87 from IhToN/dependabot/gradle/org.jetbrains.kotlin.jvm-2.2.21 [`a4b466f`](https://github.com/IhToN/jb-webos-studio/commit/a4b466f)
- Merge pull request #86 from IhToN/dependabot/github_actions/gradle/actions-5 [`c074aae`](https://github.com/IhToN/jb-webos-studio/commit/c074aae)
- Merge pull request #83 from IhToN/dependabot/github_actions/actions/setup-java-5 [`85cb974`](https://github.com/IhToN/jb-webos-studio/commit/85cb974)
- Merge pull request #81 from IhToN/dependabot/github_actions/JetBrains/qodana-action-2025.2 [`f636a93`](https://github.com/IhToN/jb-webos-studio/commit/f636a93)
- Merge pull request #80 from IhToN/dependabot/gradle/org.jetbrains.qodana-2025.2.1 [`88d932e`](https://github.com/IhToN/jb-webos-studio/commit/88d932e)
- Merge pull request #79 from IhToN/dependabot/github_actions/actions/checkout-5 [`51e1e62`](https://github.com/IhToN/jb-webos-studio/commit/51e1e62)
- Merge pull request #77 from IhToN/dependabot/gradle/org.jetbrains.kotlinx-kotlinx-serialization-json-1.9.0 [`ff928c9`](https://github.com/IhToN/jb-webos-studio/commit/ff928c9)
- Merge pull request #75 from IhToN/dependabot/gradle/org.gradle.toolchains.foojay-resolver-convention-1.0.0 [`3617153`](https://github.com/IhToN/jb-webos-studio/commit/3617153)

## v[0.1.7] (2025-03-13)

### Documentation

- update changelog - 0.1.7 [`c3357f5`](https://github.com/IhToN/jb-webos-studio/commit/c3357f5)
- update changelog - 0.1.6 [`f92a6ab`](https://github.com/IhToN/jb-webos-studio/commit/f92a6ab)

### Build

- Bump org.jetbrains:marketplace-zip-signer [`0225ffd`](https://github.com/IhToN/jb-webos-studio/commit/0225ffd)
- Bump org.jetbrains.kotlin.jvm from 2.1.0 to 2.1.10 [`aa31684`](https://github.com/IhToN/jb-webos-studio/commit/aa31684)
- Bump smichard/conventional_changelog from 2.0.6 to 2.0.10 [`fa1e182`](https://github.com/IhToN/jb-webos-studio/commit/fa1e182)
- Bump org.jetbrains:annotations from 26.0.1 to 26.0.2 [`4dd9cb5`](https://github.com/IhToN/jb-webos-studio/commit/4dd9cb5)
- Bump org.jetbrains.kotlinx:kotlinx-serialization-json [`45d3973`](https://github.com/IhToN/jb-webos-studio/commit/45d3973)

### Chore

- increase version to 0.1.7 [`7c32e53`](https://github.com/IhToN/jb-webos-studio/commit/7c32e53)

### Other

- Merge pull request #65 from IhToN/release/0.1.7 [`5cede35`](https://github.com/IhToN/jb-webos-studio/commit/5cede35)
- Merge pull request #64 from IhToN/dependabot/gradle/org.jetbrains-marketplace-zip-signer-0.1.34 [`9ecfd44`](https://github.com/IhToN/jb-webos-studio/commit/9ecfd44)
- Merge pull request #63 from IhToN/dependabot/gradle/org.jetbrains.kotlin.jvm-2.1.10 [`1f38417`](https://github.com/IhToN/jb-webos-studio/commit/1f38417)
- Merge pull request #62 from IhToN/dependabot/github_actions/smichard/conventional_changelog-2.0.10 [`fe7f4fb`](https://github.com/IhToN/jb-webos-studio/commit/fe7f4fb)
- Merge pull request #61 from IhToN/dependabot/gradle/org.jetbrains-annotations-26.0.2 [`12d6dda`](https://github.com/IhToN/jb-webos-studio/commit/12d6dda)
- Merge pull request #59 from IhToN/dependabot/gradle/org.jetbrains.kotlinx-kotlinx-serialization-json-1.8.0 [`2e119fe`](https://github.com/IhToN/jb-webos-studio/commit/2e119fe)

## v[0.1.6] (2025-01-16)

### Documentation

- update changelog - 0.1.6 [`01ec5a1`](https://github.com/IhToN/jb-webos-studio/commit/01ec5a1)
- update changelog - 0.1.5 [`80095b7`](https://github.com/IhToN/jb-webos-studio/commit/80095b7)
- update changelog - 0.1.5 [`1eeb72e`](https://github.com/IhToN/jb-webos-studio/commit/1eeb72e)
- patch changelop to version 0.1.5 [`dc7b3cf`](https://github.com/IhToN/jb-webos-studio/commit/dc7b3cf)

### Build

- Bump org.jetbrains.qodana from 2024.2.3 to 2024.3.4 [`837af6d`](https://github.com/IhToN/jb-webos-studio/commit/837af6d)
- Bump org.jetbrains.kotlinx.kover from 0.8.3 to 0.9.1 [`ff99da1`](https://github.com/IhToN/jb-webos-studio/commit/ff99da1)
- Bump JetBrains/qodana-action from 2024.2 to 2024.3 [`6c1e6ef`](https://github.com/IhToN/jb-webos-studio/commit/6c1e6ef)
- Bump org.gradle.toolchains.foojay-resolver-convention [`5457f70`](https://github.com/IhToN/jb-webos-studio/commit/5457f70)
- Bump org.jetbrains.kotlin.jvm from 2.0.21 to 2.1.0 [`9f66db5`](https://github.com/IhToN/jb-webos-studio/commit/9f66db5)
- Bump codecov/codecov-action from 4 to 5 [`5a0fc82`](https://github.com/IhToN/jb-webos-studio/commit/5a0fc82)
- Bump org.jetbrains:annotations from 26.0.0 to 26.0.1 [`7671c8e`](https://github.com/IhToN/jb-webos-studio/commit/7671c8e)
- Bump org.jetbrains.kotlin.jvm from 2.0.20 to 2.0.21 [`0b5b66b`](https://github.com/IhToN/jb-webos-studio/commit/0b5b66b)
- Bump gradle/actions from 3 to 4 [`47c9e02`](https://github.com/IhToN/jb-webos-studio/commit/47c9e02)
- Bump smichard/conventional_changelog from 2.0.0 to 2.0.6 [`912f680`](https://github.com/IhToN/jb-webos-studio/commit/912f680)

### Chore

- increase version to 0.1.6 [`7950724`](https://github.com/IhToN/jb-webos-studio/commit/7950724)
- remove pluginUntilBuild property [`16beea8`](https://github.com/IhToN/jb-webos-studio/commit/16beea8)

### Other

- Merge pull request #57 from IhToN/dependabot/gradle/org.jetbrains.qodana-2024.3.4 [`d863707`](https://github.com/IhToN/jb-webos-studio/commit/d863707)
- Merge pull request #52 from IhToN/dependabot/gradle/org.gradle.toolchains.foojay-resolver-convention-0.9.0 [`6263a24`](https://github.com/IhToN/jb-webos-studio/commit/6263a24)
- Merge pull request #51 from IhToN/dependabot/gradle/org.jetbrains.kotlin.jvm-2.1.0 [`ca0d523`](https://github.com/IhToN/jb-webos-studio/commit/ca0d523)
- Merge pull request #50 from IhToN/dependabot/github_actions/codecov/codecov-action-5 [`707789d`](https://github.com/IhToN/jb-webos-studio/commit/707789d)
- Merge pull request #54 from IhToN/dependabot/github_actions/JetBrains/qodana-action-2024.3 [`71864c9`](https://github.com/IhToN/jb-webos-studio/commit/71864c9)
- Merge pull request #58 from IhToN/dependabot/gradle/org.jetbrains.kotlinx.kover-0.9.1 [`7d0a9d9`](https://github.com/IhToN/jb-webos-studio/commit/7d0a9d9)
- Merge pull request #47 from IhToN/dependabot/gradle/org.jetbrains-annotations-26.0.1 [`8d29cc6`](https://github.com/IhToN/jb-webos-studio/commit/8d29cc6)
- Merge pull request #44 from IhToN/dependabot/github_actions/smichard/conventional_changelog-2.0.6 [`e2d0552`](https://github.com/IhToN/jb-webos-studio/commit/e2d0552)
- Merge pull request #45 from IhToN/dependabot/github_actions/gradle/actions-4 [`2fbb61b`](https://github.com/IhToN/jb-webos-studio/commit/2fbb61b)
- Merge pull request #46 from IhToN/dependabot/gradle/org.jetbrains.kotlin.jvm-2.0.21 [`a14442e`](https://github.com/IhToN/jb-webos-studio/commit/a14442e)

## v[0.1.5] (2024-10-10)

### Bug Fixes

- migrate kover tasks from 0.7 to 0.8 [`7072c8e`](https://github.com/IhToN/jb-webos-studio/commit/7072c8e)
- override getActionUpdateThread to choose BGT [`2f2ec82`](https://github.com/IhToN/jb-webos-studio/commit/2f2ec82)

### Documentation

- update changelog - 0.1.5 [`407a963`](https://github.com/IhToN/jb-webos-studio/commit/407a963)

### Build

- Bump org.jetbrains:annotations from 24.1.0 to 26.0.0 [`5afb423`](https://github.com/IhToN/jb-webos-studio/commit/5afb423)
- Bump org.jetbrains:marketplace-zip-signer [`09e04df`](https://github.com/IhToN/jb-webos-studio/commit/09e04df)
- Bump org.jetbrains.kotlinx.kover from 0.7.6 to 0.8.3 [`8d8a20d`](https://github.com/IhToN/jb-webos-studio/commit/8d8a20d)

### Chore

- regenerate changelog before releasing the draft [`005a36a`](https://github.com/IhToN/jb-webos-studio/commit/005a36a)
- set new headerParserRegex to work with conventional_changelog generator [`6cb38bc`](https://github.com/IhToN/jb-webos-studio/commit/6cb38bc)
- generate changelog before creating the draft [`dd6de03`](https://github.com/IhToN/jb-webos-studio/commit/dd6de03)
- change headerParserRegex for gradle-changelog-plugin [`e336272`](https://github.com/IhToN/jb-webos-studio/commit/e336272)
- move changelog generation from build to release action [`2043337`](https://github.com/IhToN/jb-webos-studio/commit/2043337)
- add missing env.GITHUB_TOKEN to github tasks [`e3071ec`](https://github.com/IhToN/jb-webos-studio/commit/e3071ec)
- add missing config user configuration [`07576fd`](https://github.com/IhToN/jb-webos-studio/commit/07576fd)
- add action to generate the changelog based on conventional commits [`43a39d8`](https://github.com/IhToN/jb-webos-studio/commit/43a39d8)
- update github actions [`b591e0a`](https://github.com/IhToN/jb-webos-studio/commit/b591e0a)
- increase version to 0.1.5 [`e060cbd`](https://github.com/IhToN/jb-webos-studio/commit/e060cbd)

### Other

- Merge remote-tracking branch 'refs/remotes/origin/dependabot/gradle/org.jetbrains.kotlinx.kover-0.8.3' [`ea49e50`](https://github.com/IhToN/jb-webos-studio/commit/ea49e50)
- Merge remote-tracking branch 'refs/remotes/origin/dependabot/gradle/org.jetbrains-marketplace-zip-signer-0.1.29' [`0904eb0`](https://github.com/IhToN/jb-webos-studio/commit/0904eb0)
- Merge remote-tracking branch 'refs/remotes/origin/dependabot/gradle/org.jetbrains-annotations-26.0.0' [`c21f023`](https://github.com/IhToN/jb-webos-studio/commit/c21f023)

## v[0.1.4] (2024-09-20)

### Build

- Bump org.jetbrains.kotlinx:kotlinx-serialization-json [`7b2de09`](https://github.com/IhToN/jb-webos-studio/commit/7b2de09)
- Bump org.jetbrains.qodana from 2024.1.9 to 2024.2.3 [`04185fa`](https://github.com/IhToN/jb-webos-studio/commit/04185fa)
- Bump JetBrains/qodana-action from 2024.1.9 to 2024.2.3 [`cc116c4`](https://github.com/IhToN/jb-webos-studio/commit/cc116c4)
- Bump org.jetbrains.kotlin.jvm from 2.0.10 to 2.0.20 [`af8a161`](https://github.com/IhToN/jb-webos-studio/commit/af8a161)

### Chore

- bump version to 0.1.4 [`7be6078`](https://github.com/IhToN/jb-webos-studio/commit/7be6078)
- add compatibility for 2024.3 IDE version [`3cb682d`](https://github.com/IhToN/jb-webos-studio/commit/3cb682d)

### Other

- Merge pull request #40 from IhToN/dependabot/gradle/org.jetbrains.kotlinx-kotlinx-serialization-json-1.7.3 [`a047766`](https://github.com/IhToN/jb-webos-studio/commit/a047766)
- Merge pull request #39 from IhToN/dependabot/gradle/org.jetbrains.qodana-2024.2.3 [`02f432e`](https://github.com/IhToN/jb-webos-studio/commit/02f432e)
- Merge pull request #34 from IhToN/dependabot/gradle/org.jetbrains.kotlin.jvm-2.0.20 [`c7b25f8`](https://github.com/IhToN/jb-webos-studio/commit/c7b25f8)
- Merge pull request #38 from IhToN/dependabot/github_actions/JetBrains/qodana-action-2024.2.3 [`360e862`](https://github.com/IhToN/jb-webos-studio/commit/360e862)

## v[0.1.3] (2024-08-15)

### Feature

- accept platform versions 242.* [`a0ee002`](https://github.com/IhToN/jb-webos-studio/commit/a0ee002)

### Build

- Bump org.jetbrains.changelog from 2.2.0 to 2.2.1 [`60b3d91`](https://github.com/IhToN/jb-webos-studio/commit/60b3d91)

### Other

- Merge pull request #33 from IhToN/dependabot/gradle/org.jetbrains.changelog-2.2.1 [`85d1732`](https://github.com/IhToN/jb-webos-studio/commit/85d1732)

## v[0.1.2] (2024-08-13)

### Documentation

- Set proper URL on the badges [`5ee831d`](https://github.com/IhToN/jb-webos-studio/commit/5ee831d)

### Build

- Bump org.jetbrains.qodana from 2024.1.4 to 2024.1.9 [`169f5c1`](https://github.com/IhToN/jb-webos-studio/commit/169f5c1)
- Bump JetBrains/qodana-action from 2024.1.4 to 2024.1.9 [`951774d`](https://github.com/IhToN/jb-webos-studio/commit/951774d)
- Bump org.jetbrains.kotlin.jvm from 1.9.24 to 2.0.10 [`c98d74c`](https://github.com/IhToN/jb-webos-studio/commit/c98d74c)
- Bump gradle/actions from 3 to 4 [`cf68f23`](https://github.com/IhToN/jb-webos-studio/commit/cf68f23)
- Bump org.jetbrains.intellij from 1.17.3 to 1.17.4 [`59069e3`](https://github.com/IhToN/jb-webos-studio/commit/59069e3)

### Chore

- set version to 0.1.2 [`95b49be`](https://github.com/IhToN/jb-webos-studio/commit/95b49be)

### Other

- Merge pull request #31 from IhToN/dependabot/gradle/org.jetbrains.qodana-2024.1.9 [`f4ad7f0`](https://github.com/IhToN/jb-webos-studio/commit/f4ad7f0)
- Merge pull request #32 from IhToN/dependabot/github_actions/JetBrains/qodana-action-2024.1.9 [`da522bb`](https://github.com/IhToN/jb-webos-studio/commit/da522bb)
- Merge pull request #30 from IhToN/dependabot/gradle/org.jetbrains.kotlin.jvm-2.0.10 [`61ce240`](https://github.com/IhToN/jb-webos-studio/commit/61ce240)
- Merge pull request #29 from IhToN/dependabot/github_actions/gradle/actions-4 [`0c0c36c`](https://github.com/IhToN/jb-webos-studio/commit/0c0c36c)
- Merge pull request #16 from IhToN/changelog-update-v0.1.1 [`b8aa849`](https://github.com/IhToN/jb-webos-studio/commit/b8aa849)
- Merge pull request #23 from IhToN/dependabot/gradle/org.jetbrains.intellij-1.17.4 [`a1c14f2`](https://github.com/IhToN/jb-webos-studio/commit/a1c14f2)
- Changelog update - v0.1.1 [`e0a915d`](https://github.com/IhToN/jb-webos-studio/commit/e0a915d)

## v[0.1.1] (2024-05-13)

### Bug Fixes

- Retrieve Devices from the User config, not the builtin config [`1110c54`](https://github.com/IhToN/jb-webos-studio/commit/1110c54)

### Chore

- Increase pluginVersion to 0.1.1 [`1bcbc75`](https://github.com/IhToN/jb-webos-studio/commit/1bcbc75)

### Other

- Merge pull request #15 from IhToN/changelog-update-v0.1.0 [`59285f1`](https://github.com/IhToN/jb-webos-studio/commit/59285f1)
- Changelog update - v0.1.0 [`4f72105`](https://github.com/IhToN/jb-webos-studio/commit/4f72105)

## v[0.1.0] (2024-05-10)

### Feature

- Use a Runnable Action for AresInstall and AresPackage [`773c9f8`](https://github.com/IhToN/jb-webos-studio/commit/773c9f8)
- Include a Node environment option [`20c446d`](https://github.com/IhToN/jb-webos-studio/commit/20c446d)
- Add a notification handler [`31e84dc`](https://github.com/IhToN/jb-webos-studio/commit/31e84dc)

### Documentation

- Remove non needed ToDo list [`16ceed8`](https://github.com/IhToN/jb-webos-studio/commit/16ceed8)
- Update the links of the badges [`b689fc6`](https://github.com/IhToN/jb-webos-studio/commit/b689fc6)

### Build

- Bump org.jetbrains:marketplace-zip-signer [`f529d4e`](https://github.com/IhToN/jb-webos-studio/commit/f529d4e)

### Chore

- Set PlatformType to PS and include JavaScript plugin [`a028dcf`](https://github.com/IhToN/jb-webos-studio/commit/a028dcf)

### Style

- Check and fix Code Analysis [`46f44a0`](https://github.com/IhToN/jb-webos-studio/commit/46f44a0)

### Other

- Merge pull request #14 from IhToN/dependabot/gradle/org.jetbrains-marketplace-zip-signer-0.1.24 [`1aeab35`](https://github.com/IhToN/jb-webos-studio/commit/1aeab35)
- release: Increase version to 0.1.0 [`5c9fea6`](https://github.com/IhToN/jb-webos-studio/commit/5c9fea6)

## v[0.0.1] (2024-05-09)

### Feature

- Enable marketplace-zip-signer plugin [`dbb2f83`](https://github.com/IhToN/jb-webos-studio/commit/dbb2f83)
- Add Logo and Icon [`185819a`](https://github.com/IhToN/jb-webos-studio/commit/185819a)
- Add action and group text to messages bundle [`bb29fef`](https://github.com/IhToN/jb-webos-studio/commit/bb29fef)
- Display a list of configured devices in Ares Install [`bb7ab81`](https://github.com/IhToN/jb-webos-studio/commit/bb7ab81)
- Add Settings with Persistence and store the Ares CLI Path [`c7e801b`](https://github.com/IhToN/jb-webos-studio/commit/c7e801b)
- Add ares-generate and ares-package commands [`ee9b142`](https://github.com/IhToN/jb-webos-studio/commit/ee9b142)

### Bug Fixes

- Apply Qodana suggestions [`2673a71`](https://github.com/IhToN/jb-webos-studio/commit/2673a71)

### Documentation

- Add GPLv3 LICENSE.md [`ac0a1a6`](https://github.com/IhToN/jb-webos-studio/commit/ac0a1a6)
- Include plugin description and installation instructions [`4c2ef0b`](https://github.com/IhToN/jb-webos-studio/commit/4c2ef0b)

### Build

- Bump org.jetbrains.qodana from 2023.3.1 to 2024.1.4 [`e22c0f1`](https://github.com/IhToN/jb-webos-studio/commit/e22c0f1)
- Bump JetBrains/qodana-action from 2023.3.1 to 2024.1.4 [`2b11d1c`](https://github.com/IhToN/jb-webos-studio/commit/2b11d1c)
- Bump org.jetbrains.kotlin.jvm from 1.9.23 to 1.9.24 [`1165252`](https://github.com/IhToN/jb-webos-studio/commit/1165252)
- Bump org.jetbrains.kotlinx:kotlinx-serialization-json [`df08aa7`](https://github.com/IhToN/jb-webos-studio/commit/df08aa7)

### Chore

- Update plugin name and description [`ef5eb24`](https://github.com/IhToN/jb-webos-studio/commit/ef5eb24)

### Other

- Merge remote-tracking branch 'origin/main' [`449b4e9`](https://github.com/IhToN/jb-webos-studio/commit/449b4e9)
- Merge pull request #11 from IhToN/dependabot/github_actions/JetBrains/qodana-action-2024.1.4 [`baf294b`](https://github.com/IhToN/jb-webos-studio/commit/baf294b)
- Merge pull request #10 from IhToN/dependabot/gradle/org.jetbrains.qodana-2024.1.4 [`523f7b4`](https://github.com/IhToN/jb-webos-studio/commit/523f7b4)
- Merge pull request #9 from IhToN/dependabot/gradle/org.jetbrains.kotlin.jvm-1.9.24 [`0fb46fe`](https://github.com/IhToN/jb-webos-studio/commit/0fb46fe)
- Merge pull request #8 from IhToN/dependabot/gradle/org.jetbrains.kotlinx-kotlinx-serialization-json-1.6.3 [`629b1da`](https://github.com/IhToN/jb-webos-studio/commit/629b1da)
- Merge pull request #4 from IhToN/dependabot/github_actions/gradle/wrapper-validation-action-3 [`d38bbd3`](https://github.com/IhToN/jb-webos-studio/commit/d38bbd3)
- Merge pull request #3 from IhToN/dependabot/github_actions/jtalk/url-health-check-action-4 [`7f0f597`](https://github.com/IhToN/jb-webos-studio/commit/7f0f597)
- Merge pull request #1 from IhToN/dependabot/gradle/org.jetbrains.intellij-1.17.3 [`210a9c2`](https://github.com/IhToN/jb-webos-studio/commit/210a9c2)
- Bump gradle/wrapper-validation-action from 2 to 3 [`f9852e9`](https://github.com/IhToN/jb-webos-studio/commit/f9852e9)
- Bump jtalk/url-health-check-action from 3 to 4 [`90f2045`](https://github.com/IhToN/jb-webos-studio/commit/90f2045)
- Bump org.jetbrains.intellij from 1.17.2 to 1.17.3 [`459b7d6`](https://github.com/IhToN/jb-webos-studio/commit/459b7d6)
- Template cleanup [`600489f`](https://github.com/IhToN/jb-webos-studio/commit/600489f)
- Initial commit [`ed31d08`](https://github.com/IhToN/jb-webos-studio/commit/ed31d08)

[Unreleased]: https://github.com/IhToN/jb-webos-studio/compare/v0.3.0...HEAD
[0.3.0]: https://github.com/IhToN/jb-webos-studio/compare/v0.2.1...v0.3.0
[0.2.1]: https://github.com/IhToN/jb-webos-studio/compare/v0.2.0...v0.2.1
[0.2.0]: https://github.com/IhToN/jb-webos-studio/compare/v0.1.7...v0.2.0
[0.1.7]: https://github.com/IhToN/jb-webos-studio/compare/v0.1.6...v0.1.7
[0.1.6]: https://github.com/IhToN/jb-webos-studio/compare/v0.1.5...v0.1.6
[0.1.5]: https://github.com/IhToN/jb-webos-studio/compare/v0.1.4...v0.1.5
[0.1.4]: https://github.com/IhToN/jb-webos-studio/compare/v0.1.3...v0.1.4
[0.1.3]: https://github.com/IhToN/jb-webos-studio/compare/v0.1.2...v0.1.3
[0.1.2]: https://github.com/IhToN/jb-webos-studio/compare/v0.1.1...v0.1.2
[0.1.1]: https://github.com/IhToN/jb-webos-studio/compare/v0.1.0...v0.1.1
[0.1.0]: https://github.com/IhToN/jb-webos-studio/compare/v0.0.1...v0.1.0
[0.0.1]: https://github.com/IhToN/jb-webos-studio/commits/v0.0.1
