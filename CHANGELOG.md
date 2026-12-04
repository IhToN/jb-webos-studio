# Changelog

What changed for users of the plugin, newest first. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the versions follow
[Semantic Versioning](https://semver.org/spec/v2.0.0.html). Nothing is added here by hand: each release puts its notes
into this file, and those notes list the pull requests merged since the release before; see
[Releasing](README.md#releasing).

## [Unreleased]

## [0.3.4] - 2026-12-04

### Added

- Tizen TV: open the managers of a Tizen SDK installed without Visual Studio Code (#132)

### Fixed

- Tizen TV: say why the new project wizard has no templates (#134)

## [0.3.3] - 2026-12-03

### Added

- Tizen TV: use a Tizen SDK installed without Visual Studio Code (#130)

## [0.3.2] - 2026-12-03

### Added

- Tizen TV: inspect and uninstall an installed app (#128)

## [0.3.1] - 2026-12-03

### Fixed

- Tizen TV: start the SDK service through its Node.js on Windows (#125)

### Dependencies

- Bump kotlinx-serialization-json from 1.9.0 to 1.13.0 (#124)

## [0.3.0] - 2026-12-02

### Added

- **Tizen TV support.** The plugin now works with Samsung's Tizen SDK next to the webOS TV tools.
- **Tizen TV App run configuration**: builds, signs and runs a Tizen web app on a TV or in Samsung's TV simulator, with a choice of device and certificate profile.
- **Tizen TV App in the New Project wizard**, with the TV platforms and templates of the installed SDK.
- **Tools | Tizen TV menu**: a Devices dialog to connect a TV by its address, and Samsung's Package Manager, Certificate Manager, Device Manager and Emulator Manager.
- **Tizen SDK folder setting.** An SDK installed by Samsung's Tizen Extension for Visual Studio Code is found automatically, and Visual Studio Code does not need to be running.

### Changed

- The webOS TV actions moved into their own **Tools | webOS TV** submenu.

### Fixed

- The plugin no longer uses platform methods that the next IDE version removes.

## [0.2.1] - 2026-12-01

### Changed

- The plugin is now called **BigScreen Studio** (before: webOS Studio) and has a new logo.

## [0.2.0] - 2026-12-01

### Added

- **webOS App run configuration**: packages, installs and launches an app on a device. It can be created from an app folder or its `appinfo.json`.
- **webOS TV simulator**: run an app in the simulator, with a link to its download.
- **Web inspector**: open it after launching an app, or for an app that is already on a device.
- **Devices dialog**: add, change and remove devices and set the default one.
- **Apps on Device dialog**: list, launch, close, remove and inspect the apps of a device.
- **webOS app in the New Project wizard.**
- **Completion and validation for `appinfo.json`.**

### Fixed

- App folders with spaces or hyphens in their name are accepted.
- Run configurations can be edited and run while the IDE is indexing.
- The device list says why it could not be loaded.
- A command that was stopped from the IDE is no longer reported as failed.

## [0.1.7] - 2025-03-13

### Changed

- Updated dependencies.

## [0.1.6] - 2025-01-16

### Changed

- The plugin no longer sets a newest supported IDE version, so it stays installable in new IDE releases.

## [0.1.5] - 2024-10-10

### Fixed

- Actions no longer warn about a missing update thread in the IDE log.

## [0.1.4] - 2024-09-20

### Changed

- Compatible with the 2024.3 IDEs.

## [0.1.3] - 2024-08-15

### Changed

- Compatible with the 2024.2 IDEs.

## [0.1.2] - 2024-08-13

### Changed

- Updated dependencies.

## [0.1.1] - 2024-05-13

### Fixed

- The device list is read from the user's CLI configuration instead of the built-in one.

## [0.1.0] - 2024-05-10

### Added

- A setting for the Node.js interpreter that runs the webOS CLI.
- Notifications for the result of a command.

### Changed

- Packaging and installing an app run as IDE tasks with their output shown.

## [0.0.1] - 2024-05-09

### Added

- Actions to generate and package a webOS app, and to install it on one of the configured devices.
- A setting for the folder of the webOS CLI.

[Unreleased]: https://github.com/IhToN/jb-webos-studio/compare/v0.3.4...HEAD
[0.3.4]: https://github.com/IhToN/jb-webos-studio/compare/v0.3.3...v0.3.4
[0.3.3]: https://github.com/IhToN/jb-webos-studio/compare/v0.3.2...v0.3.3
[0.3.2]: https://github.com/IhToN/jb-webos-studio/compare/v0.3.1...v0.3.2
[0.3.1]: https://github.com/IhToN/jb-webos-studio/compare/v0.3.0...v0.3.1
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
