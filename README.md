# BigScreen Studio

![Build](https://github.com/IhToN/jb-webos-studio/workflows/Build/badge.svg)
[![Version](https://img.shields.io/jetbrains/plugin/v/com.atalgaba.jbwebosstudio.svg)](https://plugins.jetbrains.com/plugin/24375-webos-studio/)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/com.atalgaba.jbwebosstudio.svg)](https://plugins.jetbrains.com/plugin/24375-webos-studio/)

<!-- Plugin description -->
Build, run and manage smart TV apps from your JetBrains IDE. BigScreen Studio currently supports LG webOS TV: it drives the
[@webos-tools/cli](https://www.npmjs.com/package/@webos-tools/cli) commands for you, so you do not need a terminal.

- **New Project wizard**: create a webOS app, ready to run.
- **Run configuration**: package an app, install it on a device and launch it in one step, optionally with the web inspector, or run it in the webOS TV Simulator.
- **Devices**: add, edit and remove devices, choose the default one and get the key of a TV in Developer Mode.
- **Apps on a device**: see what is installed and running, and launch, close, inspect or uninstall an app.
- **appinfo.json**: completion, documentation and validation.
- **Project view actions**: create a web app, create a package (.ipk) and install a package on a device.

Requires Node.js and the `@webos-tools/cli` package. Set both in **Settings | Tools | BigScreen Studio**.
<!-- Plugin description end -->

## Requirements

- A JetBrains IDE **2023.3 or newer** with the JavaScript plugin, for example WebStorm, PhpStorm or IntelliJ IDEA Ultimate.
- [Node.js](https://nodejs.org).
- [@webos-tools/cli](https://www.npmjs.com/package/@webos-tools/cli):

  ```bash
  npm install -g @webos-tools/cli
  ```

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

<kbd>Tools</kbd> > <kbd>webOS Devices…</kbd> lists the devices registered in the CLI. To connect to a TV:

1. Install the Developer Mode app on the TV and turn Developer Mode on.
2. Add the TV with its IP address. The defaults, port `9922` and user `prisoner`, are the ones Developer Mode uses.
3. Turn on **Key Server** in the Developer Mode app, select the device and press <kbd>Get Key from TV…</kbd>, then enter
   the passphrase the TV shows.

### Manage the apps on a device

<kbd>Tools</kbd> > <kbd>webOS Apps on Device…</kbd> lists the installed apps of a device and whether each is running.
From there you can launch, close, inspect or uninstall an app.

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

### Code layout

Under `src/main/kotlin/com/atalgaba/jbwebosstudio`:

- `webos/` holds everything that is specific to LG webOS TV: the CLI, devices, apps, the inspector, the run
  configuration, the project wizard, the `appinfo.json` schema and the webOS settings.
- `cli/`, `notifications/`, `ui/` and `settings/` do not depend on a platform: running commands in the Run window,
  notifications, form helpers and the plugin's settings page.

A new platform gets its own package next to `webos/` and adds a section to the settings page.

---
Plugin based on the [IntelliJ Platform Plugin Template][template].

[template]: https://github.com/JetBrains/intellij-platform-plugin-template
