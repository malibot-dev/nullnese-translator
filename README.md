# Nullnese Translator

A lightweight, client-side Minecraft Fabric mod for translating chat to and from Nullnese. Nullnese is a Caesar cipher that shifts English letters eight places forward; translation runs locally and makes no requests to external services.

## Features

- Translate a player's recent incoming messages with `/translate`.
- Keep independent, newest-first histories for each player, capped at 100 messages.
- Recognize common server-formatted chat (`username » message`, `username: message`, `<username> message`, and `[username] » message`), including optional rank/channel prefixes when sender metadata is missing.
- Optionally translate ordinary outgoing chat automatically while leaving the text in the chat input unchanged.
- Never transform slash commands or add translated outgoing messages to incoming history.
- Store the automatic-translation setting locally between game launches.
- Clear message history or reset settings at any time.
- Client-only; the server does not need the mod.

## Compatibility

- Minecraft **1.21.11**
- Fabric Loader **0.20.1 or newer**
- Fabric API **0.141.6+1.21.11**
- Java **21 or newer**

## Installation

1. Install Fabric Loader for Minecraft 1.21.11 and add a compatible Fabric API release.
2. Download `nullnese-translator-1.0.0.jar` from a release or build it from source.
3. Place the mod JAR in your Minecraft `mods` directory.
4. Launch the Fabric profile.

### Build from source

Install a Java 21 (or newer) JDK, then run:

```sh
./gradlew build
```

The distributable JAR is written to `build/libs/`. To run the client in a development environment, use `./gradlew runClient`.

## Commands

| Command | Description |
| --- | --- |
| `/translate <username>` | Translate that player's newest stored message. |
| `/translate <username> <number>` | Translate a specific message; `1` is newest and `2` is the one before it. |
| `/translate on` | Enable automatic translation of ordinary outgoing chat. |
| `/translate off` | Disable automatic outgoing translation. |
| `/translate status` | Show whether automatic translation is enabled. |
| `/translate clear` | Clear all stored incoming-message history. |
| `/translate reset` | Reset settings by disabling automatic outgoing translation. |
| `/translate help` | Show command help. |

Only player-sent messages are recorded. In addition to normal player chat events, common formats such as `username » message`, `username: message`, `<username> message`, `[username] » message`, and rank/channel-prefixed versions are recognized when a server sends them as system chat without sender metadata. A bare bracket label is not treated as a player name, to avoid confusing system tags with senders. History is kept separately for each sender, capped at 100 messages, and cleared when leaving a server. An unavailable message produces an explanatory error.

Example: if the newest message from `Alex` is `Pmttw`, `/translate Alex` displays `Hello`. `/translate Alex 2` translates the second-newest stored message from Alex.

With automatic translation enabled, typing `Hello!` sends `Pmttw!` while the input field continues to show `Hello!`. Slash commands are not translated.

## Cipher

Each ASCII letter is shifted by eight positions, wrapping around the alphabet. Uppercase stays uppercase, lowercase stays lowercase, and all non-letter characters are unchanged.

| English | Nullnese |
| --- | --- |
| `Hello` | `Pmttw` |
| `World` | `Ewztl` |
| `Secret` | `Amkzmb` |

Incoming messages are shifted backward by eight. This is a simple substitution cipher, not encryption or a privacy/security feature.

## Settings and privacy

The automatic-translation preference is stored in `config/nullnese-translator.properties` in the Minecraft game directory. Chat history stays in memory and is cleared on disconnect; it is not written to disk. The mod uses no external APIs, websites, or translation services.

## Credits

Created by [malibot-dev](https://github.com/malibot-dev). Built with Fabric Loader, Fabric API, and Gradle.

## Contributing

Bug reports and pull requests are welcome. Please include the Minecraft and Fabric API versions, steps to reproduce bugs, and relevant logs. Keep contributions focused, preserve client-only behavior, and avoid adding external translation services or unnecessary dependencies. Run `./gradlew test build` before submitting a change.
