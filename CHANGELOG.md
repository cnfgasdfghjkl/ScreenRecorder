# Changelog

All notable changes to Screen Recorder are documented here. This project adheres to [Semantic Versioning](https://semver.org/).

## [1.1.1] - 2026-12-07

### Fixed
- **Audio recording no longer fails with "output file not found"**: FFmpeg's stderr is now continuously drained; previously, enabling game audio or microphone filled the stderr pipe buffer, blocked FFmpeg, and prevented the MP4 from being written. Single-audio mode also now maps video and audio streams explicitly.

### Added
- **Automatic Chinese/English UI**: The settings screen and chat messages now follow the Minecraft language setting (`options.txt lang:`). Chinese (`zh*`) shows Chinese; all other languages show English.

## [1.1.0] - 2026-12-06

### Added
- **Full-frame capture via Mixin**: Recording now hooks into `MinecraftClient.render(Z)` at `TAIL`, capturing the **fully composited frame** — world, HUD, open GUI screens, and shader post-processing — instead of only the world.
- **Shader pack support**: Works with Iris/OptiFine-shader setups. The recorder reads the final main framebuffer, so the recorded video matches what you see on screen with shaders enabled. Verified-compatible packs include BSL Classic, MakeUp UltraFast, SoftVoxelsLite, CelShade, and Complementary (COM) low/high; other Iris-based packs work on the same principle.
- **Broad mod compatibility**: Confirmed to coexist with 20+ popular Fabric mods including Sodium, Iris, Lithium, Phosphor, Starlight, Jade, Mod Menu, REI, Tweakeroo, Malilib, Gamma Utils, EntityCulling, Veinminer, OreHarvester, LuckPerms, Baritone, DangoMusic, Fabric Language Kotlin, Cloth Config, and more.

### Changed
- **Recording indicator no longer blocks the view**: Removed the persistent `setOverlayMessage` recording banner that appeared in the center-bottom of the screen (and was captured in videos). Recording start/stop is now announced once via the chat HUD, which fades out naturally and does not obstruct gameplay.
- **Extended version range**: `fabric.mod.json` now declares `minecraft: >=1.20 <=1.21.99`, so a single jar supports 1.20.x and 1.21.x.

### Fixed
- **UI was missing from recordings (the main bug in 1.0.1)**: The old `WorldRenderEvents.LAST` hook fired after world rendering but **before** the HUD and GUI were drawn and before shaders were composited. As a result, 1.0.1 only recorded the bare game world. 1.1.0 captures after the entire frame is rendered, so HUD, held item, opened inventories/menus, and shaders are all included.

## [1.0.1] - 2026-09-28

### Added
- Initial release: record the game world to MP4 via FFmpeg at native speed with wallclock timestamps.
- Configurable resolution presets (160P–4K) and frame rates (10–90 fps).
- Optional audio recording (game audio and/or microphone).
- Settings screen (Ctrl+N) and `N` key toggle to start/stop recording.
- Saved recordings to the `screenshots/` directory.

### Known issues
- Recorded only the world; HUD, GUI, and shader effects were not captured (fixed in 1.1.0).
