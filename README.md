<img src="src/main/resources/assets/chat-shelf/icon.png" width="96" align="right" alt="">

# Chat Shelf

Search old chat, copy a message with one click, and get a ping when somebody says your name.

![Screenshot](docs/screenshot.png)

## What it does

- Keeps the last 500 messages of every world and server, also after you restart the game.
- Search by word or player, with the time of every message.
- Click a message to copy it: coordinates, names, links.
- A soft ping when your name is said. Type any other word and press **Ping me** to be told about that too.
- **Only pings** shows what you missed while you were away.

## Keys

| Key | What it does |
|---|---|
| Y | Open the shelf |

Every key can be changed in Options > Controls.

## Good to know

- Client side only, works on any server.
- Messages are saved in `config/chat-shelf/` on your computer and never sent anywhere. The game keeps chat in its own log files as well.
- Your own messages never ping you, and neither do join, death or advancement messages with your name.
- English and Turkish.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the jar from [Releases](https://github.com/wKerem-tech/chat-shelf/releases) in your `mods` folder.

## Build

`./gradlew build` needs Java 25 for Gradle and Java 21 for the mod, and puts the jar in `build/libs`. `./gradlew runClientGameTest` starts the real game and plays through the mod; the same test runs on every push.

## License

[MIT](LICENSE). The code was written with [Claude Code](https://claude.com/claude-code).
