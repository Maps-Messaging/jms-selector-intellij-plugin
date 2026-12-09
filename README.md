# JMS Selector IntelliJ Plugin

Standalone IntelliJ IDEA language support for the [MapsMessaging JMS Selector library](https://github.com/Maps-Messaging/jms_selector_parser).

## Features

- `.selector` and `.jmsselector` files, syntax highlighting and delimiter matching.
- Standard JavaCC parser diagnostics, completion, hover and Quick Documentation.
- Native Reformat Code for standard expressions.
- Local playground: one message or an array of property objects, shared JSON payload, optional JSON Schema, per-message match results and compilation/evaluation timing.
- ML function names are recognised for editing; ML execution and validation are not yet available.

## Build

Requires JDK 21 and IntelliJ IDEA 2025.3. Run `./gradlew test` and `./gradlew buildPlugin` (`gradlew.bat` on Windows) from the repository root. Install the resulting ZIP in `build/distributions` using Settings > Plugins > Install Plugin from Disk.

The playground uses the selector library's Boolean evaluation API. A rejected result can also represent an evaluation error swallowed by that API. No server is required.

See [LICENSE](LICENSE).
