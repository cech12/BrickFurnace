# Changelog
All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](http://keepachangelog.com/en/1.0.0/) and this project adheres to [this versioning scheme](https://gist.github.com/cech12/69319028e88c50349a6b044000a6607b).

## [26.4-5.4.0.0] - 2026-12-27
### Changed
- updated to Minecraft 26.4 and 26.4.1 (Fabric 0.169.4+26.4, NeoForge 26.4.0.34-beta, Forge 67.0.8)
- Architectury API 23.0.1 or newer is required if it is installed (needed by REI) (NeoForge)

## [26.3-5.3.1.1] - 2026-12-27
### Changed
- Architectury API 22.0.4 or newer is required if it is installed (needed by REI), older versions crash with NeoForge 26.3 (NeoForge)

### Fixed
- with cook time factor 0 or if the cook time was reduced while an item was cooking, it was never finished, but all fuel was burned #70
- an invalid id in the recipe blocked list crashed the game, now it is ignored #71
- data pack recipes of the type `brickfurnace:blasting` worked in the brick furnace instead of the brick blast furnace #72
- renamed furnaces lost their name when they were broken and the items always survived explosions #73
- pipes of other mods ignored the sides of the furnaces, now they work like with vanilla furnaces: input from above, fuel from the sides, results only from below (NeoForge) #74
- JEI and REI showed twice the cooking time for the recipes of the brick smoker and the brick blast furnace since Minecraft 26.3 (Fabric/Quilt, NeoForge)
- JEI showed no recipes of the brick furnaces on dedicated servers (Fabric/Quilt, NeoForge)

## [26.3-5.3.1.0] - 2026-10-22
### Added
- re-added The One Probe support

## [26.3-5.3.0.0] - 2026-10-18
### Changed
- updated to Minecraft 26.3 (Fabric 0.161.0+26.3, NeoForge 26.3.0.92, Forge 66.0.9)
- updated Cloth Config support (26.3.159) (Fabric/Quilt)
- updated ModMenu support (21.0.0) (Fabric/Quilt)
- updated JEI support (31.9.0.56) (NeoForge, Fabric/Quilt)
- updated REI support (26.3.823) (NeoForge, Fabric/Quilt)
- temporary removed The One Probe support until it is ported to 26.3 (NeoForge)

## [26.2-5.2.1.0] - 2026-09-06
### Added
- re-added The One Probe support

### Fixed
- incompatibility with mods that are registering points of interest for butcher or armorer (NeoForge) (thanks to Dado and bigdighenry for the report) #60

### Changed
- updated NeoForge to 26.2.0.75

## [26.2-5.2.0.0] - 2026-06-21
### Changed
- updated to Minecraft 26.2 (Fabric 0.152.2+26.2, NeoForge 26.2.0.6-beta, Forge 65.0.0)
- updated Cloth Config support (26.2.155) (Fabric/Quilt)
- updated ModMenu support (20.0.0-beta.3) (Fabric/Quilt)
- updated JEI support (30.0.0.1) (NeoForge, Fabric/Quilt)
- updated REI support (26.2.820) (NeoForge, Fabric/Quilt)

## [26.1.2-5.1.0.0] - 2026-06-15
### Changed
- Updated to Minecraft 26.1.2 (Fabric 0.150.0+26.1.2, NeoForge 26.1.2.71, Forge 64.0.9)
- Updated Cloth Config support (26.1.154) (Fabric/Quilt)
- Updated ModMenu support (18.0.0-beta.1) (Fabric/Quilt)
- Updated JEI support (29.6.2.31) (NeoForge, Fabric/Quilt)
- Re-added REI support (26.1.818) (NeoForge, Fabric/Quilt) #55

## [26.1.1-5.0.0.3] - 2026-05-24
### Removed
- Environmental's kiln recipe variant using a brick furnace, because the kiln does not exist in Environmental anymore

## [26.1.1-5.0.0.2] - 2026-05-23
### Fixed
- fixed startup warning about missing mixin refmap

## [26.1.1-5.0.0.1] - 2026-05-16
### Fixed
- fixed game crash if the brick furnace's fuel runs out (all loaders) (thanks to KnowledieBook for the report) #53

## [26.1.1-5.0.0.0] - 2026-04-03
### Changed
- updated to Minecraft 26.1.1 (Fabric 0.145.3+26.1.1, NeoForge 26.1.1.1-beta, Forge 63.0.0)
- updated Cloth Config support (26.1.154) (Fabric/Quilt)
- updated ModMenu support (18.0.0-alpha.8) (Fabric/Quilt)
- updated JEI support (29.3.0.22) (Fabric/Quilt & NeoForge)
- temporary removed REI support until it is ported to 26.1.1 (Fabric/Quilt, NeoForge)

## [1.21.11-4.10.0.0] - 2026-01-27
### Changed
- updated to Minecraft 1.21.11 (Fabric 0.141.2+1.21.11, NeoForge 21.11.37-beta, Forge 61.0.5)
- updated Cloth Config support (21.11.153) (Fabric/Quilt)
- updated ModMenu support (17.0.0-beta.2) (Fabric/Quilt)
- updated JEI support (27.4.0.15) (Fabric/Quilt & NeoForge)
- updated REI support (21.11.814) (Fabric/Quilt & NeoForge)

## [1.21.10-4.9.2.0] - 2025-12-04
### Added
- re-added REI support (21.9.812) (Fabric/Quilt & NeoForge)

## [1.21.10-4.9.1.0] - 2025-11-11
### Added
- burn time (fuel efficiency) can now be configured (all loaders) (thanks to Phyne_ for the idea) #47

## [1.21.10-4.9.0.0] - 2025-11-06
### Changed
- updated to Minecraft 1.21.10 (Fabric 0.138.0+1.21.10, NeoForge 21.10.48-beta, Forge 60.0.17)
- updated Cloth Config support (20.0.149) (Fabric/Quilt)
- updated ModMenu support (16.0.0-rc.1) (Fabric/Quilt)
- updated JEI support (26.1.0.16) (NeoForge)
- re-added JEI support (26.1.0.16) (Fabric)

## [1.21.9-4.8.0.0] - 2025-10-14
### Changed
- updated to Minecraft 1.21.9 (Fabric 0.134.0+1.21.9, NeoForge 21.9.15-beta, Forge 59.0.5)
- updated Cloth Config support (20.0.148) (Fabric/Quilt)
- updated ModMenu support (16.0.0-rc.1) (Fabric/Quilt)
- updated JEI support (25.0.1.4) (NeoForge)
- temporary removed REI support until it is ported to 1.21.9/10 (Fabric/Quilt & NeoForge)

## [1.21.7-4.7.0.0] - 2025-10-09
- updated to Minecraft 1.21.7 (Fabric 0.129.0+1.21.7, NeoForge 21.7.21-beta, Forge 57.0.3)
- updated Cloth Config support (19.0.147) (Fabric/Quilt)
- updated ModMenu support (15.0.0) (Fabric/Quilt)
- updated REI support (20.0.811) (Fabric/Quilt & NeoForge)
- re-added JEI support (23.1.0.8) (NeoForge)

## [1.21.6-4.6.1.0] - 2025-10-09
- re-added REI support (20.0.811) (Fabric/Quilt & NeoForge) (thanks to EnderFox1983 & Secretname2009 for the reports) #45 #46

## [1.21.6-4.6.0.0] - 2025-06-21
### Changed
- Updated to Minecraft 1.21.6 (Fabric 0.127.1+1.21.6, NeoForge 21.6.6-beta, Forge 56.0.3)
- Updated Cloth Config support (19.0.147) (Fabric/Quilt)
- Updated ModMenu support (15.0.0-beta.2) (Fabric/Quilt)
- temporary removed REI support until it is ported to 1.21.6 (Fabric/Quilt & NeoForge)

## [1.21.5-4.5.0.0] - 2025-04-26
### Changed
- updated to Minecraft 1.21.5 (Fabric 0.120.0+1.21.5, NeoForge 21.5.47-beta, Forge 55.0.21)
- updated Cloth Config support (18.0.145) (Fabric/Quilt)
- updated ModMenu support (14.0.0-rc.2) (Fabric/Quilt)
- updated REI support (19.0.806) (Fabric/Quilt & NeoForge)

## [1.21.4-4.4.0.0] - 2025-05-26
### Changed
- updated to Minecraft 1.21.4 (Fabric 0.116.0+1.21.4, NeoForge 21.4.88-beta, Forge 54.0.26)
- updated Cloth Config support (17.0.144) (Fabric/Quilt)
- updated ModMenu support (13.0.1) (Fabric/Quilt)
- updated REI support (18.0.804) (Fabric/Quilt & NeoForge)

## [1.21.3-4.3.0.0] - 2024-02-17
- Updated to Minecraft 1.21.3 (Fabric 0.107.0+1.21.3, NeoForge 21.3.56, Forge 53.0.45)
- Updated Cloth Config support (16.0.141) (Fabric/Quilt)
- Updated ModMenu support (12.0.0) (Fabric/Quilt)
- updated REI support (17.0.789) (Fabric/Quilt & NeoForge)
- temporary removed JEI support until it is ported to 1.21.3 (Forge & NeoForge)
- temporary removed The One Probe support until it is ported to 1.21.3 (NeoForge)
- temporary removed Immersive Engineering support until it is ported to 1.21.3 (NeoForge)

## [1.21.1-4.2.0.0] - 2024-10-27
### Changed
- updated to Minecraft 1.21.1 (Fabric 0.105.0+1.21.1, Neoforge 21.1.62, Forge 52.0.21)
- updated Cloth Config support (15.0.140) (Fabric/Quilt)
- updated ModMenu support (11.0.2) (Fabric/Quilt)
- updated JEI support (19.19.0.219) (Forge & NeoForge)
- updated REI support (16.0.788) (Fabric/Quilt & NeoForge)
- updated The One Probe support (1.21_neo-12.0.3) (NeoForge)
- re-added Immersive Engineering (1.21.1-12.0.0) (NeoForge)

### Fixed
- fixed JEI loading errors since 19.19.0.219 (all loaders)

## [1.21-4.1.1.0] - 2024-08-30
### Changed
- cook time factor config option is now a text field instead of a slider (thanks to NattoRiisa for the hint) #34

## [1.21-4.1.0.1] - 2024-08-10
### Fixed
- fixed startup crash for Forge

## [1.21-4.1.0.0] - 2024-07-14
### Changed
- updated NeoForge to 21.0.94-beta
- the `config` directory is used for the default configuration (NeoForge)

### Fixed
- crashed on startup with NeoForge (caused by a breaking change in 21.0.82-beta)

## [1.21-4.0.0.0] - 2024-06-29
### Changed
- updated to Minecraft 1.21 (Fabric 0.100.3+1.21, Neoforge 21.0.42-beta, Forge 51.0.18)
- updated Cloth Config support (15.0.127) (Fabric/Quilt)
- updated ModMenu support (11.0.1) (Fabric/Quilt)
- updated JEI support (19.0.0.11) (Forge & NeoForge)
- updated REI support (16.0.729) (Fabric/Quilt & NeoForge)
- updated The One Probe support (1.21_neo-12.0.0) (NeoForge)
- temporary deactivation of Immersive Engineering support until it is ported to 1.21 (NeoForge)

## [1.20.6-3.2.0.0] - 2024-06-29
### Changed
- updated to Minecraft 1.20.6 (Fabric 0.98.0+1.20.6, NeoForge 20.6.119, Forge 50.1.9)
- updated Cloth Config support (14.0.126) (Fabric/Quilt)
- updated ModMenu support (10.0.0) (Fabric/Quilt)
- updated JEI support (18.0.0.65) (Forge & NeoForge)
- updated REI support (15.0.728) (Fabric/Quilt & NeoForge)
- updated The One Probe support (1.20.5_neo-11.1.1) (NeoForge)
- temporary deactivation of Immersive Engineering support until it is ported to 1.20.6 (NeoForge)

### Fixed
- crafting recipe of Brick Blast Furnace used bricks instead of brick blocks (all loaders)

### Removed
- removed REI support for Forge

## [1.20.4-3.1.2.0] - 2024-06-05
### Added
- added Roughly Enough Items (REI) support (version 14.1.727) (all loaders)

## [1.20.4-3.1.1.0] - 2024-05-11
### Added
- registering ItemHandlers to be more compatible with other mods (NeoForge)

### Fixed
- Brick Furnace recipe advancement triggered with first inventory change (Fabric/Quilt)

## [1.20.4-3.1.0.1] - 2024-04-27
### Fixed
- JEI plugin was not loaded in Fabric/Quilt

## [1.20.4-3.1.0.0] - 2024-04-25
### Added
- add Fabric (>=0.96.11+1.20.4) support (Fabric, Quilt)

## [1.20.4-3.0.0.0] - 2024-04-06
### Changed
- updated to Minecraft 1.20.4 (Forge 49.0.38, Neoforge 20.4.218)
- updated JEI support to 17.3.0.49 (Forge & Neoforge)
- updated The One Probe support to 1.20.4_neo-11.0.2-3 (Neoforge)
- updated Immersive Engineering support to 1.20.4-11.1.0-172 (Neoforge)
- rename config option "recipeBlacklist" to "recipeBlockedList"

## [1.20.2-2.2.0.3] - 2024-03-31
### Fixed
- fuel consumption of Brick Smoker & Brick Blast Furnace were incorrect (thanks to t3chdelicious for the report)

## [1.20.2-2.2.0.2] - 2023-11-12
### Fixed
- cook time factor was sometimes ignored (thanks to Lcannine for the report) #31

## [1.20.2-2.2.0.1] - 2023-11-08
### Fixed
- cook time factor was ignored for every first smelted item (thanks to Lcannine for the report) #29

## [1.20.2-2.2.0.0] - 2023-10-23
### Changed
- update and move back to Forge 1.20.2-48.0.23 (from NeoForge) until it is stable
- Temporary deactivation of The One Probe support until it is ported to 1.20.2
- Temporary deactivation of Immersive Engineering support until it is ported to 1.20.2
- deactivate game tests, because they are not working yet

## [1.20.1-2.1.1.0] - 2023-09-24
### Added
- Added Russian translation (thanks to FishermanHMeM) #26

## [1.20.1-2.1.0.0] - 2023-08-03
### Changed
- Changed Forge to NeoForge 1.20.1-47.1.54 (compatible with Forge 47.1.0) 
- Updated compat with JEI to 1.20.1-15.2.0.23
- Re-added compat with Immersive Engineering 1.20.1-9.4.0 #22

## [1.20.1-2.0.0.0] - 2023-06-19
### Changed
- Update mod to Forge 1.20.1-47.0.1 #21
- Update compat with JEI to 1.20.1-15.0.0.17 #21
- Update compat with The One Probe to 1.20.0-9.0.0 #21
- Temporary deactivation of Immersive Engineering support until it is ported to 1.20

## [1.19.4-1.10.1.0] - 2023-05-29
### Changed
- Update mod to Forge 1.19.4-45.0.59
- Update compat with JEI to 1.19.4-13.1.0.9
- re-add Immersive Engineering 1.19.4-9.4.0+ support

## [1.19.4-1.10.0.0] - 2023-04-04
### Changed
- Update mod to Forge 1.19.4-45.0.40
- Update compat with The One Probe to 1.19.4-8.0.0
- Update compat with JEI to 1.19.4-13.0.0.1
- Temporary deactivation of Immersive Engineering support until it is ported to 1.19.4

## [1.19.3-1.9.3.0] - 2023-02-06
### Changed
- update mod to Forge 1.19.3-44.1.5
- re-add Immersive Engineering 1.19.3-9.2.0+ support

## [1.19.3-1.9.2.1] - 2023-01-18
### Changed
- fix startup issue with mod "REI Plugin Compatibilities (REIPC)" version 10.0.45 (thanks to subsonicer for the report)

## [1.19.3-1.9.2.0] - 2023-01-17
### Changed
- re-add JEI support

## [1.19.3-1.9.1.0] - 2023-01-06
### Added
- Added Portuguese translation (thanks to alofh) #17

## [1.19.3-1.9.0.0] - 2022-12-30
### Changed
- Update mod to Forge 1.19.3-44.0.41
- Changed the recipes to use the forge tags for brick & iron ingots
- Update compat with The One Probe to 1.19.3-7.0.0
- Temporary deactivation of JEI & Immersive Engineering support until they are ported to 1.19.3

## [1.19.2-1.8.3.0] - 2022-11-04
### Added
- Support for External Heater of Immersive Engineering #16

### Changed
- Update mod to Forge 1.19.2-43.1.2

## [1.19-1.8.2.0] - 2022-09-20
### Added
- The One Probe support - Show cooking time of Brick Furnaces

## [1.19-1.8.1.0] - 2022-07-14
### Changed
- Update mod to Forge 1.19-41.0.96 to fix startup crashes since Forge 1.19-41.0.94

## [1.19-1.8.0.0] - 2022-07-12
### Changed
- Update mod to Forge 1.19-41.0.63

## [1.18.2-1.7.0.0] - 2022-04-30
### Changed
- Update mod to Forge 1.18.2-40.0.31 (fix Log4J security issue)

### Fixed
- Fix compatibility with JEI 1.18.2-9.7.0.192 and later (startup crash)

## [1.18-1.6.0.0] - 2021-12-05
### Changed
- Update mod to Forge 1.18-38.0.14

## [1.17.1-1.6.0.0] - 2021-12-05
### Changed
- Update mod to Forge 1.17.1-37.0.32
- changed versioning to fit [Forge Recommended Versioning](https://mcforge.readthedocs.io/en/latest/conventions/versioning/)
- change mappings to official channel

## [1.5.2_1.16] - 2021-04-29
### Changed
- added recipe variant for Environmental's kiln #9 (thanks to randomnickname2137 for the hint)
- Known bug: incompatibile with Polymorph (smelting recipes are used for all brick furnaces, vanilla recipes cannot be disabled)

## [1.5.1_1.16] - 2020-11-10
### Changed
- Small change to support mods like Just Enough Professions (JEP)

## [1.5.0_1.16] - 2020-10-30
### Changed
- Feature Changes:
- added new recipe types "brickfurnace:smelting", "brickfurnace:blasting", "brickfurnace:smoking" for data packs to add special recipes #6
- Villagers can now use the Brick Blast Furnace and the Brick Smoker as workplace. #5
- removed "clay to brick at campfire" recipe (can be added via a data pack)
- removed "minecart with furnace" recipe (to avoid transforming a Brick Furnace to a vanilla Furnace)
- JEI integration changed: each brick furnace has now its own JEI category
- Config Changes:
- Config file moved to server for consistant configuration
- add config option for disabling vanilla recipes inside of brick furnaces
- add config option for blacklisting single vanilla recipes inside of brick furnaces
- removed config of "clay to brick at campfire" recipe enabling

### Fixed
- tool was not needed to break the furnaces

## [1.4.1_1.16] - 2020-08-25
### Changed
- Mod also supports MC 1.16.2 now.

## [1.4.0_1.16] - 2020-08-07
### Changed
- Mod is available for MC 1.16.1 now.
- Added a cook time factor config value

## [1.3.0] - 2020-04-19
### Changed
- JEI integration
- Spanisch language support

## [1.2.1] - 2020-02-27
### Changed
- Chinese (zh_cn, zh_tw) language support (thanks to aikinitt)
- Korean (ko_kr) language support (thanks to MilkissWhite)
- texture rotation fixed (for better fitting in brick emvironment)

## [1.2.0] - 2020-02-21
### Changed
- Brick Blast Furnace and Brick Smoker added
- also with FastFurnace performace enhancement
- with own recipes
- Villagers don't use them as workplace
- support for Forge 28.1.X (1.14.4)

## [1.1.0] - 2020-02-20
### Changed
- Performance Enhancement
- Add code from FastFurnace mod (https://github.com/Shadows-of-Fire/FastFurnace) to enhance performance (thanks to tfarecnim for the hint)

## [1.0.0] - 2020-02-19
### Changed
- Adds a Brick Furnace to the game:
- acts like a normal furnace
- has brick textues
- is craftable with 8 bricks
- you can enable brick melting at campfire with a config option (default: disabled)
