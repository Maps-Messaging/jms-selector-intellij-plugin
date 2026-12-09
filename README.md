# JMS Selector IntelliJ Plugin

Standalone IntelliJ IDEA language support for the MapsMessaging JMS Selector library. Supports `.selector` and `.jmsselector` files.

## Development

Requires JDK 21 and IntelliJ IDEA 2025.3. Run `gradle test` and `gradle buildPlugin` from the repository root. The initial editor supports syntax highlighting and delimiter matching; validation, playground and ML execution are being developed separately. ML names are highlighted for editing only, not executed.

The authoritative selector implementation is [jms_selector_parser](https://github.com/Maps-Messaging/jms_selector_parser).

See [LICENSE](LICENSE).
