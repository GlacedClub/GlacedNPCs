<p align="center">
  <img src="assets/banner.png" alt="GlacedNPCs" width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-1.21%2B-0E52FD?style=flat-square" alt="Minecraft 1.21+">
  <img src="https://img.shields.io/badge/Spigot%20%7C%20Paper-supported-0E52FD?style=flat-square" alt="Spigot and Paper">
  <img src="https://img.shields.io/badge/Java-21-0E52FD?style=flat-square" alt="Java 21">
  <img src="https://img.shields.io/badge/License-GPL--3.0-0E52FD?style=flat-square" alt="GPL-3.0">
</p>

**GlacedNPCs** is a modular and lightweight NPC and hologram plugin for Spigot and Paper. Every NPC and hologram is sent to the players as packets, so nothing is added to the world and nothing is saved in your chunks. Everything is edited in game from menus, and players can own, dress and monetize NPCs of their own.

## Features

**NPCs**
- Skins from a player name, an image link, or each viewer's own skin
- Poses: standing, crouching, sitting, swimming and sleeping
- Glow in any color, custom size, six equipment slots
- Heads that follow nearby players, arm swings on click or automatically
- Greeting phrases, in random or sequential order
- Click actions: run a command as the player or the console, send a message, play a sound, or move the player to another server
- Per-NPC permission to interact

**Player NPCs**
- A generator item that lets players place their own NPC
- Per-player limit, raised with a permission
- Placement only inside the player's own WorldGuard or ProtectionStones regions
- Shops: the owner lists items with a price and a stock, buyers pay through Vault
- Chunk loader that keeps the chunks around an NPC loaded

**Holograms**
- Text lines and item lines (`item:diamond`)
- Size, background, text shadow
- PlaceholderAPI placeholders, resolved for each player

**Editor and commands**
- `/npc` and `/hologram` open a menu with the list, creation and editing, no commands to remember
- `/npc select` lets you leave the id out of the commands that follow
- Shift + right click an NPC to open its editor
- Every message is in a language file: English and Italian included

**For developers**
- A small API and two events, see [API](#api)
- Colors everywhere: `&b`, `&#0E52FD` and `<gradient:#0E52FD:#FFFFFF>gradients</gradient>`

## Requirements

- Java 21
- Spigot or Paper 1.21 or newer
- Nothing else is required: [PacketEvents](https://github.com/retrooper/packetevents) is bundled in the jar

Optional plugins:

| Plugin | Adds |
| --- | --- |
| [PlaceholderAPI](https://www.spigotmc.org/resources/6245/) | Placeholders in holograms |
| [Vault](https://www.spigotmc.org/resources/34315/) and an economy plugin | NPC shops |
| [WorldGuard](https://dev.bukkit.org/projects/worldguard) | Region protection for player NPCs (ProtectionStones included) |

## Installation

1. Download `GlacedNPCs-<version>.jar` and put it in your `plugins` folder.
2. Start the server. The config and the language files are created in `plugins/GlacedNPCs`.
3. Run `/npc` in game.

## Commands

Run `/npc` or `/hologram` without arguments to open the menu. From the console, or with `help`, you get the list of commands.

### /npc

| Command | Description |
| --- | --- |
| `/npc create <id> [skin]` | Create an NPC where you stand |
| `/npc list` | List every NPC |
| `/npc select [id]` | Select an NPC, so the commands below need no id |
| `/npc deselect` | Forget the selected NPC |
| `/npc edit <id>` | Open the editor |
| `/npc remove <id>` | Remove an NPC |
| `/npc tp <id>` | Teleport to an NPC |
| `/npc movehere <id>` | Move an NPC to where you stand |
| `/npc skin <id> <player\|url\|mirror>` | Change the skin |
| `/npc name <id> <text\|none>` | Change the name |
| `/npc line <id> <add\|set\|remove\|clear> [line] [text]` | Edit the lines above the NPC |
| `/npc pose <id> <pose>` | Change the pose |
| `/npc glow <id> <color>` | Change the glow |
| `/npc hand <id> <off\|on_interact\|automatic>` | Arm swing |
| `/npc look <id> <true\|false>` | Look at nearby players |
| `/npc scale <id> <0.1-5>` | Change the size |
| `/npc chunkloader <id> <true\|false>` | Keep the chunks loaded |
| `/npc permission <id> <node\|none>` | Permission needed to interact |
| `/npc phrase <id> <add\|remove\|list\|clear\|mode> [value]` | Greeting phrases |
| `/npc action <id> <add\|remove\|list\|clear> [click] [type] [value]` | Click actions |
| `/npc give <player> [amount]` | Give NPC generators |
| `/npc reload` | Reload the config and the language |

Action syntax: `<left|right|any> <player|console|message|sound|server> <value>`

### /hologram

| Command | Description |
| --- | --- |
| `/hologram create <id> [text]` | Create a hologram at your eyes |
| `/hologram list` | List every hologram |
| `/hologram remove <id>` | Remove a hologram |
| `/hologram tp <id>` | Teleport to a hologram |
| `/hologram movehere <id>` | Move a hologram to where you stand |
| `/hologram addline <id> <text>` | Add a line |
| `/hologram setline <id> <line> <text>` | Change a line |
| `/hologram insertline <id> <line> <text>` | Insert a line |
| `/hologram removeline <id> <line>` | Remove a line |
| `/hologram scale <id> <0.1-10>` | Change the size |
| `/hologram background <id> <none\|default\|#AARRGGBB>` | Change the background |
| `/hologram shadow <id> <true\|false>` | Text shadow |

Aliases: `/npc` is also `/gnpc` and `/npcs`; `/hologram` is also `/holo`, `/gholo` and `/holograms`.

## Permissions

| Permission | Default | Description |
| --- | --- | --- |
| `glacednpcs.admin` | op | Everything, including NPCs owned by other players |
| `glacednpcs.command.npc` | op | Use `/npc` |
| `glacednpcs.command.hologram` | op | Use `/hologram` |
| `glacednpcs.generator` | everyone | Place your own NPC with the generator item |
| `glacednpcs.feature.glow` | everyone | Change the glow of your NPCs |
| `glacednpcs.feature.shop` | everyone | Turn your NPCs into shops |
| `glacednpcs.feature.mirrorskin` | everyone | Show each player their own skin |
| `glacednpcs.feature.chunkloader` | op | Turn on the chunk loader of your NPCs |
| `glacednpcs.bypass.region` | op | Place NPCs outside your own regions |
| `glacednpcs.bypass.limit` | op | Place more NPCs than your limit |
| `glacednpcs.limit.<amount>` | | How many NPCs a player can own |
| `glacednpcs.shop.size.<size>` | | How many items a player's shop can list |

## Configuration

`plugins/GlacedNPCs/config.yml` is commented line by line. The main settings:

| Section | What it controls |
| --- | --- |
| `language` | `en`, `it`, or your own file in `plugins/GlacedNPCs/lang` |
| `npc` | View distance, look distance, click cooldown, default name |
| `hologram` | View distance, line spacing, placeholder refresh rate |
| `skins` | MineSkin key for skins from image links, cache time |
| `player-npcs` | Limit, region role, allowed worlds, generator item |
| `chunk-loader` | Radius of the loaded chunks |
| `shop` | Shop sizes and the maximum price |

## API

```java
GlacedNPCsApi api = GlacedNPCsApi.get();

Npc guide = api.npcs().create("guide", location);
guide.setPose(NpcPose.SITTING);
guide.setGlow(NpcGlow.AQUA);
guide.phrases().add("Welcome!");
guide.markChanged();

api.holograms().create("welcome", location, List.of("<gradient:#0E52FD:#FFFFFF>Welcome</gradient>", "item:diamond"));
```

Listen to `NpcInteractEvent` to react to clicks (it can be cancelled) and to `NpcPlaceEvent` to control where players place their NPCs.

## Building

```
mvn package
```

The jar is in `target/GlacedNPCs-<version>.jar`, with PacketEvents inside.

## License

GlacedNPCs is released under the GNU GPL v3, as it bundles [PacketEvents](https://github.com/retrooper/packetevents), which uses the same license.
