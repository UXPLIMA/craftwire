<p align="center">
  <img src="docs/images/banner.jpg" alt="Craftwire: let AI agents see and drive Minecraft" width="100%">
</p>

<p align="center">
  <a href="https://github.com/uxplima/craftwire/releases"><img alt="Release" src="https://img.shields.io/github/v/release/uxplima/craftwire?color=4c9a2a"></a>
  <a href="https://www.npmjs.com/package/craftwire"><img alt="npm" src="https://img.shields.io/npm/v/craftwire?color=cb3837"></a>
  <a href="https://github.com/uxplima/craftwire/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/uxplima/craftwire/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Minecraft 26.2 | 26.3 | 26.4" src="https://img.shields.io/badge/Minecraft-26.2%20%7C%2026.3%20%7C%2026.4-62b47a">
  <img alt="MIT" src="https://img.shields.io/badge/license-MIT-blue">
</p>

**Craftwire** is an MCP server that gives AI agents eyes and hands in Minecraft. The agent takes screenshots from any angle, reads and clicks menus, chats, presses keys and reads the HUD on a **Fabric client**. On a **Paper server** it runs console commands and JavaScript against the Bukkit API, reads and edits the world, spawns bots that play like real players, and builds, deploys and restarts your plugin in one step.

It works with Claude Code, Codex, Gemini CLI, Antigravity, Cursor, Windsurf, VS Code, Claude Desktop and any other MCP client that runs local servers.

Every picture on this page was taken by Craftwire itself, through the tools below, on a throwaway test server.

## What it can do

### Build with code, not block by block

`build` runs a build script on the server: `fill`, `hollow`, `sphere`, `cylinder`, `roof`, hand-drawn `layers`, weighted block `mix`es, `rotate` and `mirror`. The agent keeps the script in a file and edits it in place; each run writes only the blocks that changed, the hub reads the file itself so the script never passes through the conversation twice, and one `iso4` preview shows the build from all four corners. Every run can be undone, a part can be taken away with what was under it coming back, and `build_manage clear` puts the world back as it was. The `minecraft-building` skill teaches the workflow, and `--profile build` trims the tool list for building sessions. See [docs/building.md](docs/building.md).

```js
// builds/tower.build.js -> build {project:"tower", file:"builds/tower.build.js", origin:{x:120, y:64, z:-40}, preview:"iso4"}
part("shell", () => cylinder(0, 0, 0, 4, 20, mix({stone_bricks: 6, cracked_stone_bricks: 2, mossy_stone_bricks: 1}), {hollow: true}));
part("roof", () => cone(0, 21, 0, 5, 8, "deepslate_tiles"));
```

<img src="docs/images/m10-tower.png" alt="A stone keep with corner turrets, built in five calls, seen from all four corners in one preview" width="100%">

| | before (0.9.0) | 0.10.0 |
|---|---:|---:|
| Tool definitions sent with every request | 55,046 chars | 27,141 chars (10,476 with `--profile build`) |
| The keep above: 25 x 25, ~16,000 blocks | ~274,000 tokens with `set_blocks` | ~9,950 tokens in 5 calls |
| 1,000,000 blocks | | 4-8 s at 20 TPS |

How these were measured: [docs/acceptance/m10-build.md](docs/acceptance/m10-build.md).

### See the game from any angle

`screenshot` captures what the player sees, or renders from any camera pose without moving the player. Terrain behind the player is rendered too, with or without Sodium. Use it to check a build from above, frame a scene for a promo shot, or watch a test from the side.

<img src="docs/images/camera.jpg" alt="The same scene from above, from behind and from the front, all rendered without moving the player" width="100%">

### Record promo videos

`record` films the client with its sound and saves an MP4 through your ffmpeg. The camera can circle a build or fly a path while the game plays on: bots walk, menus open, your plugin does its thing. Presets go from `max` (60 fps, near-lossless, for editing) to `light` (720p, small enough for Discord), and every setting can be changed on its own. See [docs/video.md](docs/video.md).

```jsonc
record {action:"start", savePath:"videos/castle.mp4", preset:"high", wait:true,
        camera:{action:"orbit", center:{x:120, y:70, z:-40}, radius:30, height:12, durationMs:12000}}
```

### Menus and lore without a background

`screenshot` and `record` can capture just the open menu, just the hovered item's tooltip, or both, on a transparent background: PNG for images, ProRes 4444 `.mov` or VP9 `.webm` for video. Drop them over your footage in Premiere, Resolve or OBS, no cutting out by hand. See [docs/gui-capture.md](docs/gui-capture.md).

<img src="docs/images/gui-capture.jpg" alt="A kit menu and an item's lore tooltip, captured on a transparent background and placed over a forest" width="100%">

```jsonc
screenshot {layer:"gui+tooltip", split:true, guiScale:4, savePath:"shots/kit.png"}   // kit.gui.png + kit.tooltip.png
record {action:"start", layer:"gui+tooltip", savePath:"videos/kit.mov", durationMs:8000, wait:true}
```

### Read and click menus like a player

`gui_read` returns the open screen as data: every slot with its item, name and lore, plus buttons and text fields. `gui_action` hovers, clicks, drags and types. Plugin menus built from chests work like any other screen.

<img src="docs/images/gui.jpg" alt="A plugin kit menu with the VIP item hovered" width="100%">

```jsonc
// gui_read, trimmed
{
  "open": true, "title": "Kit Selector", "type": "ContainerScreen",
  "hovered": { "slot": 16, "item": { "id": "minecraft:golden_apple", "name": "VIP", "lore": ["Requires the VIP rank", "Locked"] } },
  "slots": [
    { "slot": 14, "id": "minecraft:diamond_pickaxe", "name": "Miner", "lore": ["Efficiency V pickaxe", "Click to select", "..."] },
    { "slot": 22, "id": "minecraft:barrier", "name": "Close", "lore": [] }
  ]
}
```

### Bots that plugins treat as players

`bot_spawn` puts bots on a server. `plugin` bots are fake players inside your Paper server (thousands of them, cheap); `java` and `bedrock` bots are real protocol clients from a bot runner that join any server by address: Spigot, Fabric, Velocity and BungeeCord proxies, Bedrock Dedicated Server, Geyser, other versions, with an offline name or your own signed-in account, and a simulated bad network if you want one. They join with a join event and a tab-list entry. `bot_action` makes them chat, run commands (and returns what the server answered), walk, look, use items, attack, break blocks, sneak, sprint, jump, drop items, open and click plugin menus, and read their own HUD (scoreboard sidebar, tab list, boss bars, titles). `move_to` finds a path: around walls, up steps, down drops, through doors and gates, up ladders and through water, never into lava or fire. Bots click every kind of menu the way a player can (shift, number keys, off hand, drag, double click, drop, outside) and use the special screens: anvils, signs, books, villager trades, beacons, enchanting tables, recipe book, server dialogs and Bedrock forms. Plugins see the same events a real client would cause, so you can test a shop, a minigame or a permission check without a second account. `bot_behavior` keeps many bots busy on their own (wander, follow, patrol, chat, menu clicks, or a script), and `load_test` ramps them up in steps and profiles each step. See [docs/bots.md](docs/bots.md).

On [Folia](docs/folia.md) the bots tick on their own region threads. Put them in far-apart regions and `exceptions` names the line of your plugin that touched a block or entity from the wrong thread, and the scheduler to use instead.

<img src="docs/images/bots.jpg" alt="Three bots named BuilderBot, MinerBot and ScoutBot standing in a meadow, holding items" width="100%">

### Drive the server and your plugin dev loop

- `server_command` runs console commands and returns their output. `server_eval` runs JavaScript with the full Bukkit API.
- `world_query` and `world_edit` read and change blocks, and take snapshots you can restore.
- `world_render` draws a region as an image on the server, no client needed: a map from above, a floor plan at one height, or a front view, with a coordinate grid and players marked.
- `server_process` starts, stops and restarts a local Paper server. It never accepts the EULA for you.
- `events` records every Bukkit event, your plugin's own events included: what fired, with which values, whether it ended up cancelled, and which plugins listen to it.
- `exceptions` groups the stack traces of the server and the clients into distinct bugs, with a count and the plugin and line to blame.
- `plugin_deploy` builds your plugin (Gradle or Maven), swaps the jar, restarts the server and reports whether the plugin enabled and what it logged. Compiler errors come back as `file:line`.

> *"Build my plugin, deploy it to ~/servers/test, spawn two bots, have one open /shop and buy the first item, and tell me what the plugin answered."*

### Find what makes the game lag

`profile` samples the server's tick (or a client's frame) for a few seconds and tells you whose code uses the time: each plugin or mod by name, the listener and the event it handles or the scheduler task, the hot methods, and the tick times (average, p95, the slowest ticks). Mixins count for the mod that injected them. `trace` then times every call of one method without changing any code (Java Flight Recorder method tracing): call counts, average and worst times, and who called it.

```jsonc
// profile, trimmed
{ "thread": "Server thread", "busyPercent": 31.4,
  "owners": [ { "owner": "MyShop", "kind": "plugin", "percent": 18.2 }, { "owner": "minecraft", "kind": "minecraft", "percent": 9.1 } ],
  "entryPoints": [ { "owner": "MyShop", "kind": "plugin", "method": "com.example.shop.MoveListener.onMove", "event": "PlayerMoveEvent", "percent": 17.9 } ],
  "ticks": { "count": 200, "msptAvg": 15.7, "p95": 22.3, "over50ms": 0 } }
```

`client_eval` runs JavaScript on a client, like `server_eval` on a server: read a mod's state or the client's, call a method, check a value no other tool shows. Its engine (GraalJS) is downloaded on first use and checked against a sha256 list.

> *"The server lags when players walk around. Spawn ten bots, make them walk, profile it and tell me which plugin is responsible and why."*

### Test your plugin with scenarios

A scenario is a plugin test written as JSON: bots run commands and click menus, and checks wait for the message, the block, the item or the event that should follow. When a check fails you get the expected and actual values plus what the bots saw, which events fired and which exceptions were logged at that moment. Run them from the AI with `scenario_run`, or in CI with `npx craftwire test --server <dir> --junit report.xml`. Did a flow by hand (or let the AI do it)? `scenario_record` turns that session into a scenario. In GitHub Actions, `uses: uxplima/craftwire@v1` runs your scenarios and a short load test against a real Paper server in Docker and comments the results on the pull request. See [docs/scenarios.md](docs/scenarios.md), [docs/ci.md](docs/ci.md) and [docs/docker.md](docs/docker.md).

```json
{ "name": "shop sells a diamond", "bots": ["Buyer"],
  "steps": [
    { "bot": "Buyer", "command": "/shop" },
    { "bot": "Buyer", "action": "gui_click", "slot": 13 },
    { "expect_message": { "bot": "Buyer", "matches": "you bought a diamond" } },
    { "expect_no_exceptions": {} } ] }
```

### Hunt dupes and untranslated texts

`dupe_hunt` has a bot try the click sequences that duplicate or lose items in GUI plugins (spam with no delay, clicks racing a close, number-key and off-hand swaps out of a menu, drags, double clicks, creative middle clicks) and counts the items before and after each one. `locale_tour` opens your menus and commands with a bot per locale and lists every text that stayed in the base language, and every message key or placeholder that was never filled in.

> *"Run dupe_hunt on /auction with a bot holding 32 diamonds, then check the menus in tr_tr and de_de for untranslated text."*

### Give the AI your plugin's own tools

A plugin or mod can add its own tools through a small API (`craftwire-api`, no dependencies), for example `myshop_coins` to read a player's balance, or a tool that sets up a test auction in one call. They appear next to the built-in tools, run on the game thread, and are removed when the plugin is disabled. See [docs/extensions.md](docs/extensions.md).

### Let the AI run its own client

You don't have to keep the game open. `client_process` starts a Minecraft client the hub runs itself:
- The window is hidden, the client runs in offline mode, and it joins the server that `server_process` started.
- Every client tool then works on it: screenshots, menus, input, the HUD.
- The first start downloads Minecraft and Fabric straight from Mojang and Fabric (about 250 MB, cached in `~/.craftwire/client`). Later starts take about 10 seconds.
- `mods` loads extra jars next to the agent, such as the Fabric mod you are building or Sodium.
- No server needed for a mod: `world` opens a singleplayer world instead, or creates one (`flat`, `void` or `normal`, creative with cheats by default; `replace` starts fresh every run).

The launcher is part of Craftwire: no third-party launcher, every file checked against its published sha1, and your own `.minecraft` is never touched. Offline mode needs a dev server with `online-mode=false`. You still need to own Minecraft Java Edition; this is the same model as Fabric's development client.

> *"Start a client, open /kits on the test server and show me what the VIP kit's tooltip looks like."*

> *"Start a client in a fresh void world with my mod, place my machine block and show me what it looks like running."*

## Install

You need three parts:
- **The hub**, which your AI client starts. It is the `craftwire` npm package and needs Node.js 20 or newer.
- **The agent mod** for the Minecraft client (`craftwire-agent-fabric-<version>.jar`). It is a Fabric mod and needs Fabric API.
- **The plugin** for a Paper server (`craftwire-paper-<version>.jar`), if you want the server tools.

Both jars are on [Releases](https://github.com/uxplima/craftwire/releases). One jar of each runs on Minecraft 26.2, 26.3 and 26.4: it picks the right code for the game it is loaded into.

### 1. Connect your AI client

<details open>
<summary><b>Claude Code</b>: plugin (hub, skills and updates in one)</summary>

```
/plugin marketplace add uxplima/craftwire
/plugin install craftwire@uxplima
```
</details>

<details>
<summary><b>Codex</b></summary>

```
npx craftwire setup codex
```
This adds `[mcp_servers.craftwire]` to `~/.codex/config.toml` and copies the Craftwire skills to `~/.codex/skills/`.
</details>

<details>
<summary><b>Gemini CLI</b></summary>

```
npx craftwire setup gemini
```
This adds `craftwire` to `~/.gemini/settings.json` and copies the skills to `~/.gemini/skills/`.
</details>

<details>
<summary><b>Antigravity</b></summary>

```
npx craftwire setup antigravity
```
This adds `craftwire` to `~/.gemini/config/mcp_config.json`.
</details>

<details>
<summary><b>Cursor</b> · <b>Windsurf</b> · <b>VS Code</b> · <b>Claude Desktop</b></summary>

```
npx craftwire setup cursor          # ~/.cursor/mcp.json
npx craftwire setup windsurf        # ~/.codeium/windsurf/mcp_config.json
npx craftwire setup vscode          # user mcp.json (Copilot agent mode)
npx craftwire setup claude-desktop  # claude_desktop_config.json
```
</details>

<details>
<summary><b>Any other MCP client</b></summary>

Run it over stdio: command `npx`, arguments `-y craftwire`. On Windows use `cmd /c npx -y craftwire`.
</details>

`npx craftwire setup` with no client lists the ones it finds on your computer. Add `--dry-run` to see the change without writing it. Setup only touches the `craftwire` entry, and it backs the old file up as `.bak` first. Manual configs for every client are in [docs/clients.md](docs/clients.md). Restart the client afterwards.

### 2. Add the game side

- **Client:** put the agent mod and Fabric API in your Fabric profile's `mods/` folder and start the game. When the hub is running, a green **⚡ Craftwire connected** appears in the top-left corner. **F8** pauses AI control at any time.
- **Server:** put the plugin in the Paper (or Folia) server's `plugins/` folder and start it. The plugin connects to the hub on its own. The first start downloads GraalJS (for `server_eval`), so it needs network access once.

Then ask your AI: *"take a screenshot of what I'm looking at"* or *"what's the TPS, and which plugins logged errors since startup?"*.

### One hub for several AI clients, or another machine

`npx craftwire serve` runs the hub as a server with MCP over HTTP: several AI clients share the same game and server, an AI on another machine can connect (`--allow-remote`, TLS), and `--read-only` gives observers only the tools that change nothing. Every request needs a bearer token; `npx craftwire token add <name> --role dev|bots|read-only` gives each teammate their own, and every call is audited by person. A web panel at `/panel` shows the instances, the bots on a map, logs, a live view of a client and each session's calls step by step. See [docs/http.md](docs/http.md).

### Velocity proxies

The Craftwire Velocity plugin connects a proxy to the hub: the `proxy` tool pings the backend servers, shows who is on which one, moves and kicks players and runs proxy commands, and `wait_for` follows a bot from the lobby to a game server. See [docs/velocity.md](docs/velocity.md).

## Tools

| Area | Tools |
|---|---|
| Hub | `list_instances` · `wait_for` · `get_request_status` · `logs` · `exceptions` · `more_tools` |
| Client | `screenshot` · `record` · `camera` · `gui_read` · `gui_action` · `input` · `chat` · `hud_read` · `player_state` · `client_settings` |
| Server | `server_command` · `server_eval` · `world_query` · `world_edit` · `world_render` · `server_info` · `plugin_manage` · `events` |
| Dev loop | `server_process` · `plugin_deploy` · `client_process` · `scenario_run` |
| Bots | `bot_spawn` · `bot_action` · `bot_remove` · `bot_list` · `bot_form` · `botrunner_process` |
| Debugging | `profile` · `trace` · `client_eval` |
| Extras (off until `more_tools` turns them on) | `bot_behavior` · `load_test` · `dupe_hunt` · `locale_tour` · `scenario_record` · `profile_diff` · `bedrock_client` |
| Proxy | `proxy` (while a Velocity proxy is connected) |
| CLI | `npx craftwire setup` · `npx craftwire doctor` · `npx craftwire test` · `npx craftwire serve` · `npx craftwire token` · `npx craftwire load-test` |

Resources: `craftwire://instances`, `craftwire://exceptions`, each game's log (`craftwire://instances/<name>/log`), a client's chat and a fresh screenshot, and the docs (`craftwire://docs/tools`, `scenarios`, `extensions`, `http`, `video`, `bots`, `velocity`, `docker`, `ci`). Prompts: `test_plugin`, `debug_lag`, `write_scenario` and `setup`.

Skills that teach the agent the workflows ship with the Claude Code plugin, and `setup` installs them for Codex and Gemini CLI:
- `craftwire`: the tools in general.
- `paper-plugin-dev`: the plugin dev loop.
- `fabric-mod-dev`: Fabric mod development.
- `minecraft-promo-shots`: promo screenshots and videos.

## How it works

```
AI client ──stdio──▶ craftwire hub ◀──WebSocket (127.0.0.1)── Fabric agent mod (your game)
                                    ◀──────────────────────── Paper plugin (your server)
                                    ◀──────────────────────── Velocity plugin (your proxy)
                                    ◀──────────────────────── bot runner (java and bedrock bots)
```

The hub listens on `127.0.0.1` only. It writes its port and a random token to `~/.craftwire/hub.json`, and the mod and the plugin read that file to connect to it. The game and the server open no ports of their own. Every tool call is logged to `~/.craftwire/logs/`.

## Security

- **Use it on development servers only.** Anyone who can run the hub on your computer gets full control of the game and the server: console commands, JavaScript, world edits. The plugin logs a warning on every start.
- The `plugins/Craftwire/config.yml` file has a switch for each risky feature: `allow-eval`, `allow-world-edit`, `allow-bots` and `max-edit-volume`. A disabled feature answers `PERMISSION_DISABLED`.
- On a client, `client_eval` can be turned off with `allow-eval=false` in `config/craftwire.properties` (or `-Dcraftwire.allowEval=false`).
- Bots skip the login checks (whitelist and bans). Their player data is deleted when they leave.
- **F8** in the game stops all AI input until you press it again.

## FAQ

<details>
<summary><b>Do I have to keep the game open while the AI works?</b></summary>

No. Ask it to use `client_process`: the hub starts a hidden client of its own and joins your dev server. Your server needs `online-mode=false`, because these clients play offline. Open the game yourself only when you want to watch, or when you want shots with your own resource packs and shaders.
</details>

<details>
<summary><b>Nothing connects. Where do I start?</b></summary>

Run `npx craftwire doctor`. It checks Node.js, Java, the running hub, and the games and servers connected to it, including their versions. Add `--server <folder>` to check a server folder as well: the server jar, the EULA and the plugin.
</details>

<details>
<summary><b>Can I use two AI clients at once?</b></summary>

No, use one at a time. Each client starts its own hub, and the mod and the plugin follow the newest hub in `hub.json`. Close the other client, or remove `craftwire` from its config. See [docs/clients.md](docs/clients.md#one-ai-client-at-a-time).
</details>

<details>
<summary><b>Does it work with ChatGPT?</b></summary>

No. ChatGPT only connects to remote HTTPS MCP servers, and the hub never leaves `127.0.0.1` by design. Use Codex, OpenAI's coding agent, instead: `npx craftwire setup codex`.
</details>

<details>
<summary><b>Does it work on online servers, or with other mods?</b></summary>

- The client mod works on any server you join. Screenshots, menus and input happen on your own client.
- The server tools need the Craftwire plugin, so they only work on servers you run.
- The camera and screenshots are tested with Sodium.
</details>

<details>
<summary><b>Does it work on Folia?</b></summary>

Yes, on Minecraft 26.2 (Folia has no newer build yet). The same plugin jar runs on Paper and Folia. A few tools behave differently there: `server_eval` takes `at` or `asPlayer` to run where the data is, and `plugin_manage` cannot enable or disable plugins. See [docs/folia.md](docs/folia.md).
</details>

<details>
<summary><b>On Windows the server does not start in my client.</b></summary>

Many clients start commands without a shell and cannot find `npx`. `craftwire setup` already writes the `cmd /c npx` form for this. If you write the config by hand, use `"command": "cmd", "args": ["/c", "npx", "-y", "craftwire"]`.
</details>

## Development

- Hub: `cd hub && npm install && npm test`
- Agents: `./gradlew build` (unit tests, both jars, and `checkCompat`: every game class, method and field the jars use must exist in every supported version)
- Client game tests, per version: `./gradlew :fabric-gametest-v26_2:runClientGameTest` (or `v26_3`, `v26_4`); they load the built agent jar
- Paper plugin: `./gradlew :agent-paper:integrationTest -Pmc=26.3` (downloads that Paper build and runs the plugin in a real server; default 26.2)
- Dev-loop E2E with a real Paper server: run `./gradlew :agent-paper:build :test-fixtures:build`, then `cd hub && npm run test:e2e` (`CRAFTWIRE_E2E_MC=26.3` for the other version)
- Supported versions live in `versions/<mc>.properties` and `mc_versions` in `gradle.properties`; version-specific code in `agent-fabric/compat/<mc>` and `agent-paper/compat/<mc>`
- Dev client with the built mod: `./gradlew :fabric-gametest-v26_3:runClient` (or `v26_2`, `v26_4`)

By [UXPLIMA](https://github.com/uxplima) · MIT licensed
