# Checklist: verify a release on a real TV

The automated tests run the real `@webos-tools/cli` against a stand-in TV, so they cannot show how a real device
answers. Go through this list on a TV in Developer Mode before publishing a release. It takes about 15 minutes.

## Before you start

- [ ] The TV and the computer are on the same network.
- [ ] The Developer Mode app is installed on the TV, Developer Mode is on, and its session has not expired.
- [ ] The plugin under test is installed: build it with `./gradlew buildPlugin` and install
      `build/distributions/BigScreen Studio-<version>.zip` from disk, or start a test IDE with `./gradlew runIde`.
- [ ] **Settings | Tools | BigScreen Studio** has, under **webOS TV**, the Node interpreter and the `@webos-tools/cli` folder.

## Devices (Tools | webOS Devices…)

- [ ] **Add** the TV with its IP address, port `9922` and user `prisoner`. It appears in the list.
- [ ] Turn on **Key Server** on the TV, then **Get Key from TV…** with the passphrase the TV shows. A success message
      appears.
- [ ] **Get Key from TV…** with a wrong passphrase shows an error and does not hang.
- [ ] **Set as Default** marks the TV as default.
- [ ] **Edit** the description; the change shows after the dialog reloads.

## New project and run

- [ ] **File | New Project… | webOS App** creates a project that opens `appinfo.json` and has a run configuration.
- [ ] **Run** packages, installs and launches the app; the app shows on the TV and the run ends with exit code 0.
- [ ] Break `appinfo.json` (for example remove `"id"`): the editor warns, and Run fails with a readable reason.

## Apps on the device (Tools | webOS Apps on Device…)

- [ ] The list shows the app just installed, with its title and version, marked **Running**.
- [ ] **Close App** closes it on the TV and the mark goes away.
- [ ] **Launch** opens it again.
- [ ] **Uninstall** asks for confirmation and removes the app from the TV and from the list.
- [ ] With the TV turned off, the dialog shows a reason in place of the list and does not hang for more than a minute.

## Web inspector

- [ ] In the run configuration tick **Open the web inspector** and run. A browser tab opens with the inspector of the
      TV, and the page of the app can be inspected (use a Chromium-based browser).
- [ ] Stopping the run, or closing its tab, ends the session without a failure notification.
- [ ] **Inspect in Browser** in the apps dialog does the same for an installed app.

## Simulator (no TV needed)

- [ ] A run configuration with **Run on: Simulator**, the webOS TV version and the simulator folder starts the app in
      the simulator, and the run ends with exit code 0.
- [ ] With an empty or wrong simulator folder, the run fails with a readable reason.

## Project view actions

- [ ] **BigScreen Studio | Create Package (.ipk)** on the app folder creates the package next to it.
- [ ] **BigScreen Studio | Install Package on Device…** on the package offers the TV and installs it.

## What to note down when something fails

- The webOS version of the TV and the version of the CLI (`ares --version`).
- The text of the Run tool window or of the error dialog.
