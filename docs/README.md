# LambdaAttackPlus

**LambdaAttackPlus** is a Minecraft bot designed for server stress testing and connection testing. It is based on the original LambdaAttack project, with an updated build system using Gradle and support for newer Minecraft versions.

## Features

- Graphical User Interface (GUI)
- Command Line Interface (CLI)
- Configurable number of bots
- Configurable connection delay
- Configurable server address and port
- Customizable bot name format or name list
- Integrated LogPanel to monitor errors and connection events
- Optional rotating chat messages, configured one per line
- Support for Spigot and Paper servers
- Graceful bot disconnection after testing
- Automatic registration and login on cracked servers
- SOCKS proxy support
- Multiple Minecraft protocol versions
- Free and open source

## Supported Minecraft Versions

LambdaAttackPlus currently includes support for the following versions:

| Minecraft Version |
| ------------------- |
| 1.21.4 |
| 1.21.5 |
| 1.21.6 |
| 1.21.7 |
| 1.21.9 |
| 1.21.11 |
| 26.1 |
| 26.2 |
| 26.3 |
| 26.4 |

Support for additional versions may be added in future releases.

## Requirements

- Java 21 or newer
- Minecraft server compatible with one of the supported protocol versions

## Downloads

Download the latest version from the official releases page:

**[LambdaAttackPlus Releases](https://github.com/katei32/LambdaAttackPlus/releases)**

## Building from Source

LambdaAttackPlus uses Gradle Wrapper, so you don't need to install Gradle manually.

### 1. Clone the repository

```bash
git clone https://github.com/katei32/LambdaAttackPlus.git
cd LambdaAttackPlus
```

### 2. Build the project

**Linux / macOS:**

```bash
./gradlew clean build
```

**Windows:**

```powershell
.\gradlew.bat clean build
```

### 3. Locate the compiled JAR

After a successful build, the standalone JAR will be available in:

```text
build/libs/LambdaAttackPlus-1.0.2.jar
```

The JAR contains the application and all supported protocol modules. It can be
moved and launched on its own.

## Usage

### Graphical Interface

Launch the application using:

```bash
java -jar LambdaAttackPlus-1.0.0.jar
```

The graphical interface allows you to configure and manage bot connections.
The amount is limited to 1,000 clients, and the delay between connections can be
configured to pace a controlled test. Run tests only against servers you own or
have permission to assess.
In the GUI, enter one optional chat message per line and choose the interval in
seconds. At startup, each bot adds a unique random five-character suffix to
each configured message line when the option is checked. Leaving the list blank disables chat messages. The CLI accepts
`--message` and `--message-interval` (seconds).
Each bot waits one full configured interval after joining before sending its first automatic message.
Name lists use one Minecraft username per line (3–16 letters, numbers, or
underscores); blank lines and lines starting with `#` are ignored.
Account and proxy shuffling are off by default. The GUI provides separate
checkboxes; the CLI can enable them with `--shuffle-accounts` and
`--shuffle-proxies`.
The Console tab accepts `say <message>` and sends the message text from every
currently connected bot through regular in-game chat.
Identical incoming chat lines received across bots within 10 seconds appear once
in the console. Disconnect entries include the server reason and any available
exception chain and stack trace.

### Command Line Interface

To run LambdaAttackPlus without the graphical interface, use:

```bash
java -jar LambdaAttackPlus-1.0.0.jar --help
```

This displays the available command-line options.

## Project Structure

The project is organized into multiple Gradle modules:

```text
LambdaAttackPlus/
├── common/
├── core/
├── versions/
│   ├── v1_21_4/
│   ├── v1_21_5/
│   ├── v1_21_6/
│   ├── v1_21_7/
│   ├── v1_21_9/
│   ├── v1_21_11/
│   ├── ...
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
└── gradlew.bat
```

- **common:** Shared code and utilities.
- **core:** Main application, GUI and CLI.
- **versions:** Minecraft protocol implementations for individual versions.

## Dependencies

- Java 21
- Gradle
- MCProtocolLib
- FlatLaf
- Apache Commons CLI

## Credits

LambdaAttackPlus is based on the original [LambdaAttack](https://github.com/games647/LambdaAttack) project by [games647](https://github.com/games647).

This project maintains the original idea while using an updated Gradle-based build system and expanding Minecraft version support.

## License

This project is distributed under the MIT License. See [LICENSE](LICENSE) for details.
