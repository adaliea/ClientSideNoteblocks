# ClientSideNoteblocks
Remove lag caused by ping when playing the noteblocks in Minecraft. 

# Download
Curseforge: https://www.curseforge.com/minecraft/mc-mods/client-side-noteblocks

Modrinth: https://modrinth.com/mod/clientsidenoteblocks

Maintainers: see [Publishing](.github/PUBLISHING.md) for the manual release workflow and token setup.

# Building
`./gradlew build` builds every loader. The jars are written to `fabric/build/libs`, `neoforge/build/libs`, and `forge/build/libs`. Shared code is in `common`; each loader project only contains its entrypoint and metadata. Use `./gradlew :<loader>:runClient` to start a development client. Add `-Ploaders=fabric` (or a comma-separated list) to only set up some loaders, which is much faster than setting up all of them.

# Testing
CI runs these on every push and pull request. Run locally, each one opens a game window until it finishes.
- `./gradlew :fabric:runClientGameTest` runs the Fabric client game test in `fabric/src/gametest`. It hits note blocks in a test world, including with simulated latency, and checks which sounds play. The mod logic it covers is shared by every loader.
- `./gradlew :neoforge:runClient :forge:runClient -PsmokeTest` starts the NeoForge and Forge clients, checks that the mod's settings, key mapping and mixins are set up, and quits. These loaders have no client test framework, so this only checks that the mod loads.

# About 
So I was trying to play a noteblock song in skywars, but playing the song with all of the lag that was caused by my ping made it too hard to play. In the past, I would just mute my sounds in-game and play. This mod will eliminate the lag by having the client play the sound. This also even helps reduce lag when playing noteblocks in singleplayer!

Example (Video I made using this mod):
https://youtu.be/5kv47QA2lTo

This mod is available for Fabric, NeoForge, and Forge. Download the version for your loader and add it to your mods folder. On Fabric, you will also need to install the Fabric API.
The mod will automatically prevent unwanted sounds -- duplicate sounds from the server and block break sounds on noteblocks from playing. Once you install the mod it will immediately work and nothing needs to be configured!

Settings are stored in `config/clientsidenoteblocks.json`. On Fabric (with Mod Menu) and NeoForge they can also be changed in game from the mod list. Forge has no in-game settings screen, so edit the file there.

If you want to support me you can subscribe to my youtube channel: https://www.youtube.com/DaCubeKing
If you use this mod while making a video it would be greatly appreciated if you link to this mod and/or my youtube channel in the description. :)

# FAQ
## Can you make this for 1.8?
No, this mod uses block data of noteblocks that are not sent to the client pre 1.13. This data also allows you to use a texture pack to display the current note of noteblock. 
## What does this mod actually do?
To play a noteblock normally in Minecraft (by clicking on it), the game first has to send a packet to the server that you've clicked the block. The server then has to process that packet and sees that a sound needs to be played. Once it sees that a sound needs to be played it sends a packet back to the client to tell it to play a sound. Only once the client receives this packet does it actually start playing the sound. The time for this could reach into the hundreds of ms (depending on your ping to the server) and can make it difficult to play a noteblock song as I did in the video. This mod solves the issue by cutting out the server when trying to play a noteblock. With this mod installed the client checks if you've clicked a noteblock and if you have plays the sound immediately. It also filters out the sounds that the server still sends to the client and the sounds that you get from breaking a block.
## Why isn't this mod working on X server?
This mod will not work on some servers that use a protocol hack (ex. ViaVersion running on a proxy) because this mod requires the proper block data to be sent to the client. (Hypixel does work though)
