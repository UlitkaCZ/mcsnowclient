# SnowClient 1.0

Client-side Fabric mod for **Minecraft Java Edition 26.3** by **UlitkaCZ**.
Lunar/Badlion-style interface (dark navy, cyan/light-blue accents), FPS boost, customizable HUD,
keystrokes, CPS counter, client-side Snow Mode and a Mod Menu. No cheats, no PvP advantages, no server-side changes.

## Requirements
* Minecraft 26.3, Fabric Loader >= 0.19.5, Fabric API 0.160.5+26.3 (or newer for 26.3)
* Java 25

## Getting `SnowClient.jar`

### Option A - GitHub (no local setup)
1. Create a repository and upload the contents of this folder (including `.github/`).
2. Open the **Actions** tab -> *Build SnowClient* -> download the **SnowClient** artifact. It contains `SnowClient.jar`.

### Option B - local
1. Install JDK 25 and Gradle 9.x.
2. In this folder run `gradle wrapper` once, then `./gradlew build` (Windows: `gradlew.bat build`).
3. The jar is `build/libs/SnowClient.jar`. Put it in your `mods` folder together with Fabric API.

## Controls
* **Right Shift** - open the Mod Menu (rebindable in Controls -> SnowClient)
* Mod Menu: category navigation, search bar, switch per module, **Options** button for module settings
* Settings page: GUI scale, theme, animations (on/off + speed), snow intensity, HUD editor, reset button
* HUD editor: drag modules (snaps to edges/center), click to select, scale / colour / background in the panel,
  arrow keys nudge by 1px, chips on top show/hide modules

Settings are saved to `config/snowclient.json`.

## Features and how they really work
| Feature | What it does |
|---|---|
| FPS Boost | Sets *real* vanilla options: minimal particles, clouds off, entity distance 50%, biome blend 0, entity shadows off. Your own values are stored and restored when you switch it off (each option can be toggled separately). Optional `System.gc()` on world join/leave only frees leftover garbage - its effect is small. |
| FPS / CPS / Ping / Coordinates | Live values. CPS counts button presses in a sliding 1 s window; ping is the server latency reported by the tab list. |
| Keystrokes | W A S D, Space, LMB, RMB with animated presses and per-button CPS. |
| Snow Mode | Snow drawn as a screen overlay with depth/parallax. It never touches the world, the server or the weather, so only you see it and it works in clear weather. Intensity, particle size, speed, wind, opacity and colour are adjustable. |
| Watermark | Small logo/version badge (Miscellaneous). |

Notes: the font is Minecraft's own (headings are scaled), and Snow Mode is a 2D overlay rather than world-space particles.

## Project layout
```
src/main/java/cz/ulitka/snowclient/
  SnowClient.java        entrypoint
  config/                settings, Config (JSON), Prefs
  module/                Module, Modules registry, FPS Boost, Snow settings
  hud/                   HUD modules, keystrokes, CPS tracker
  snow/                  SnowRenderer
  ui/                    MenuUi, EditorUi, widgets, theme   (no Minecraft types)
  client/                Gfx, ClientHooks, BaseScreen, Boost (the ONLY files that touch Minecraft)
```

## If the build fails
Minecraft 26.x changes its GUI/rendering API often. Everything that touches those APIs is isolated in
`client/Gfx.java`, `client/BaseScreen.java`, `client/ClientHooks.java` and `client/Boost.java`.
Compile errors will almost certainly be in one of those four files (a renamed class or method). Everything else is plain Java.
