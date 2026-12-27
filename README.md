# Wurst Client 7.58 - unofficial NeoForge port (Minecraft 1.21.11)

Modified December 2026 from [Wurst 7](https://github.com/Wurst-Imperium/Wurst7) (Fabric) by
Alexander01998 and contributors. Licensed under GPL-3.0, like the original. Not affiliated with
the Wurst project, so please don't report bugs in this port to them.

## Build

Needs Java 21 installed and an internet connection.

- Windows: `gradlew.bat build`
- Linux/macOS: `sh gradlew build`

The mod is `build/libs/Wurst-Client-NeoForge-7.58-MC1.21.11.jar` (not the `-sources` one).
To test it without installing it, run `gradlew.bat runClient`.

Or push this folder to a GitHub repo and download the jar from the Actions tab.

## What changed from the Fabric version

- Wurst starts from `MinecraftMixin`, since NeoForge constructs mods before Minecraft exists.
- Fabric API and Fabric Loader calls were replaced (`ModUtils`, `ScreenUtils`,
  `LevelChangeListeners`, `ClientHandshakePacketListenerImplMixin`).
- The access widener became `META-INF/accesstransformer.cfg`.
- X-Ray (blocks and fluids) and AntiWaterPush target NeoForge's rewritten methods.
- InvWalk works around NeoForge ignoring movement keys while a screen is open.
- The Indigo X-Ray mixins and Fabric game tests were removed.
- Usage statistics are off by default and the updater is disabled, because both belong to the
  official Fabric version.
