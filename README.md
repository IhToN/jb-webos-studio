# BigScreen Studio

![Build](https://github.com/IhToN/jb-webos-studio/workflows/Build/badge.svg)
[![Version](https://img.shields.io/jetbrains/plugin/v/com.atalgaba.jbwebosstudio.svg)](https://plugins.jetbrains.com/plugin/24375-webos-studio/)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/com.atalgaba.jbwebosstudio.svg)](https://plugins.jetbrains.com/plugin/24375-webos-studio/)

<!-- Plugin description -->
Build, run and manage smart TV apps from your JetBrains IDE. BigScreen Studio supports LG webOS TV, where it drives the
[@webos-tools/cli](https://www.npmjs.com/package/@webos-tools/cli) commands for you, and has first support for Samsung
Tizen TV, so you do not need a terminal.

webOS TV:

- **New Project wizard**: create a webOS app, ready to run.
- **Run configuration**: package an app, install it on a device and launch it in one step, optionally with the web inspector, or run it in the webOS TV Simulator.
- **Devices**: add, edit and remove devices, choose the default one and get the key of a TV in Developer Mode.
- **Apps on a device**: see what is installed and running, and launch, close, inspect or uninstall an app.
- **appinfo.json**: completion, documentation and validation.
- **Project view actions**: create a web app, create a package (.ipk) and install a package on a device.

Tizen TV:

- **New Project wizard**: create a TV web app from a template of the Tizen SDK.
- **Run configuration**: build, sign and install a web app and launch it on a TV, optionally with the web inspector, or run it in the TV simulator of the Tizen SDK.
- **Devices**: connect a TV with the Device Manager of the Tizen SDK and choose it in the run configuration.
- **Installed app**: open the web inspector for an app that is on a TV, or uninstall it.
- **SDK tools**: open the Device, Package, Certificate and Emulator Managers of the Tizen SDK from the Tools menu.

webOS needs Node.js and the `@webos-tools/cli` package; set both in **Settings | Tools | BigScreen Studio**. Tizen
needs a Tizen SDK with the `tz` command, installed with Samsung's Tizen Extension for Visual Studio Code or without
an IDE.
<!-- Plugin description end -->

## Requirements

- A JetBrains IDE **2023.3 or newer** with the JavaScript plugin, for example WebStorm, PhpStorm or IntelliJ IDEA Ultimate.
- [Node.js](https://nodejs.org).
- [@webos-tools/cli](https://www.npmjs.com/package/@webos-tools/cli):

  ```bash
  npm install -g @webos-tools/cli
  ```

- For Tizen TV: a Tizen SDK that has the `tz` command and a TV version. Either:
  - install Samsung's
    [Tizen Extension](https://marketplace.visualstudio.com/items?itemName=tizen.vscode-tizen-csharp) in Visual Studio
    Code, let it download the SDK and install a TV version from its Package Manager; or
  - install the SDK without an IDE, as Samsung describes in
    [Installing the Tizen SDK](https://samsungtizenos.com/docs/sdk-tools/dotnet/vscode/baseline-sdk/setup/install-sdk),
    and add the TV packages with its package manager.

  The Package, Certificate, Device and Emulator Managers in the Tools menu open the ones of the SDK in use. An SDK
  installed without an IDE has older versions of them, and only the ones you installed.

## Installation

1. Install the plugin:
   - from the IDE: <kbd>Settings</kbd> > <kbd>Plugins</kbd> > <kbd>Marketplace</kbd>, search for "BigScreen Studio" and
     press <kbd>Install</kbd>; or
   - from disk: download the [latest release](https://github.com/IhToN/jb-webos-studio/releases/latest) and use
     <kbd>Settings</kbd> > <kbd>Plugins</kbd> > <kbd>⚙️</kbd> > <kbd>Install Plugin from Disk…</kbd>.
2. Open <kbd>Settings</kbd> > <kbd>Tools</kbd> > <kbd>BigScreen Studio</kbd> and, under **webOS TV**, set:
   - the **Node interpreter**;
   - the **@webos-tools/cli folder**. For a global install it is the folder `npm root -g` prints, followed by
     `/@webos-tools/cli`.

3. For Tizen TV nothing needs to be set when the SDK is in one of the folders Samsung's tools install it to:
   `~/.tizen-extension-platform` (the extension), `~/tizen-sdk` or `~/tizen-studio`. Otherwise select the
   **Tizen SDK folder** under **Tizen TV**.

## Usage

### Create an app

- **New project**: <kbd>File</kbd> > <kbd>New Project…</kbd> > **webOS App**. Enter the app ID, title and version. The
  project gets a run configuration for the app.
- **Inside a project**: right-click a folder > <kbd>BigScreen Studio</kbd> > <kbd>Create Web App…</kbd>.

### Run an app on a device

Right-click an app folder or its `appinfo.json` and choose <kbd>Run</kbd>, or add a **webOS App** run configuration. It
packages the app, installs it on the chosen device and launches it. Leave the device empty to use the default device of
the CLI.

Tick **Open the web inspector** to debug the app: the inspector of the TV opens in your browser, and the run lasts until
you stop it. The inspector needs a Chromium-based browser.

### Run an app in the simulator

The [webOS TV Simulator](https://webostv.developer.lge.com/develop/tools/simulator-introduction) runs an app without a
TV. Download the simulator for your webOS TV version from the webOS TV developer site and unpack it.

In a **webOS App** run configuration set **Run on** to **Simulator**, choose the webOS TV version and select the folder
that contains the simulator app. Run starts the app folder in the simulator; nothing is packaged or installed.

Close the simulator before you run a different app: on macOS a simulator that is already open keeps showing the app it
was started with.

### Manage devices

<kbd>Tools</kbd> > <kbd>webOS TV</kbd> > <kbd>Devices…</kbd> lists the devices registered in the CLI. To connect to a TV:

1. Install the Developer Mode app on the TV and turn Developer Mode on.
2. Add the TV with its IP address. The defaults, port `9922` and user `prisoner`, are the ones Developer Mode uses.
3. Turn on **Key Server** in the Developer Mode app, select the device and press <kbd>Get Key from TV…</kbd>, then enter
   the passphrase the TV shows.

### Manage the apps on a device

<kbd>Tools</kbd> > <kbd>webOS TV</kbd> > <kbd>Apps on Device…</kbd> lists the installed apps of a device and whether each is running.
From there you can launch, close, inspect or uninstall an app.

### Create a Tizen TV app

<kbd>File</kbd> > <kbd>New Project</kbd> > <kbd>Tizen TV App</kbd>: enter an app name, choose the TV platform and one of
the templates of the installed SDK. The project gets a run configuration for the app.

### Connect a TV

Turn on Developer Mode on the TV with the IP address of your computer, then open <kbd>Tools</kbd> >
<kbd>Tizen TV</kbd> > <kbd>Device Manager</kbd>, Samsung's own tool, and connect the TV there with its address. A
connected TV can be chosen in the run configuration.

<kbd>Tools</kbd> > <kbd>Tizen TV</kbd> > <kbd>Devices…</kbd> is a plain list of the same connected devices, where
<kbd>+</kbd> connects a TV by its address. Use it when the SDK has no Device Manager.

### Run a Tizen TV app

Right-click the folder of a Tizen web app or its `config.xml` and choose <kbd>Run</kbd>, or add a **Tizen App** run
configuration.

- **Device** builds the app, packages and signs it, installs the package and launches the app.
  - **Device**: choose one of the connected devices, or leave it empty when only one is connected.
  - **Certificate profile**: the profile that signs the package. It is saved in the project file of the app; leave
    it empty to use what that file says, else the active profile of the SDK. Create or import profiles with the
    Certificate Manager. A real TV only accepts a Samsung certificate that includes its DUID.
  - **Open the web inspector** launches the app in debug mode.
- **Simulator** starts the app folder in the TV simulator of the SDK; nothing is packaged or installed.

The SDK writes `tizen_web_project.yaml` and a build folder into the app folder.

Samsung's TV emulator needs an Intel processor, so it does not run on a Mac with Apple silicon; use the simulator or a
TV there.

### Inspect or uninstall an installed Tizen TV app

Right-click the folder of a Tizen web app or its `config.xml` and open <kbd>BigScreen Studio</kbd>:

- <kbd>Open Web Inspector for Tizen App</kbd> launches the app that is already on the TV in debug mode and opens the
  web inspector, without building or installing it again.
- <kbd>Uninstall Tizen App from Device</kbd> removes the app from the TV.

Both use the connected device and ask which one when several are connected.

### Open the tools of the Tizen SDK

<kbd>Tools</kbd> > <kbd>Tizen TV</kbd> opens Samsung's **Device Manager**, **Package Manager**, **Certificate Manager**
and **Emulator Manager**. Use the Device Manager to connect a TV, the Package Manager to install a TV version and the
Certificate Manager to create the certificate profile that signs your packages.

The tools belong to the SDK. The ones of the extension's SDK need its background service: the plugin starts that
service when it is not running and stops it when the IDE closes, so Visual Studio Code is only needed to install the
SDK. The ones of an SDK installed without an IDE work on their own. When no SDK is found, the menu points you to the
extension.

### Package and install by hand

Right-click an app folder > <kbd>BigScreen Studio</kbd> > <kbd>Create Package (.ipk)</kbd>, then right-click the package >
<kbd>BigScreen Studio</kbd> > <kbd>Install Package on Device…</kbd>.

## Development

```bash
./gradlew check
```

runs the tests. Some of them run the real CLI and are skipped unless `WEBOS_CLI_DIR` points at an installed
`@webos-tools/cli` folder. No TV is needed: those tests start a stand-in TV.

```bash
./gradlew runIde
```

starts an IDE with the plugin.

### Releasing

The release notes are written automatically, from the titles of the pull requests merged since the latest release.
A title follows [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/), and its type decides where
the pull request appears:

| Title starts with | Section of the notes                              |
|-------------------|---------------------------------------------------|
| `feat`            | Added                                             |
| `perf`            | Changed                                           |
| `fix`             | Fixed                                             |
| `build(deps)`     | Dependencies (libraries only, not GitHub Actions) |
| anything else     | not listed                                        |

So a pull request title says what changes for users of the plugin, such as
`feat(tizen): add a devices dialog`. The commits inside a pull request are not listed.

1. Every build of `main` makes a draft release with those notes, for the version in `gradle.properties`. There is no
   draft while the notes are empty. The notes of a draft can be edited before publishing it.
2. Publishing the draft uploads the plugin to JetBrains Marketplace, with the notes as its "What's New" text, and
   opens a pull request that adds them to [CHANGELOG.md](CHANGELOG.md) and starts the next patch version.
3. Merge that pull request. For a minor or major release, set `pluginVersion` in `gradle.properties` by hand.

`.github/scripts/release-notes.sh` prints the notes of the next release.

### Code layout

Under `src/main/kotlin/com/atalgaba/jbwebosstudio`:

- `webos/` holds everything that is specific to LG webOS TV: the CLI, devices, apps, the inspector, the run
  configuration, the project wizard, the `appinfo.json` schema and the webOS settings.
- `cli/`, `notifications/`, `ui/` and `settings/` do not depend on a platform: running commands in the Run window,
  notifications, form helpers and the plugin's settings page.

- `tizen/` holds everything that is specific to Samsung Tizen TV: the SDK and its service, the `tz` and `sdb`
  commands, devices, the run configuration, the project wizard and the Tizen settings.

A new platform gets its own package next to `webos/` and adds a section to the settings page.

---
Plugin based on the [IntelliJ Platform Plugin Template][template].

[template]: https://github.com/JetBrains/intellij-platform-plugin-template
