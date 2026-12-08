# SuperCheat v3.2

A **joke / prank Fabric mod** for Minecraft **1.21.1**. It looks and feels like a real
"undetected cheat client" — dark click GUI, module list, `UNDETECTED ✓` badge, corner HUD —
but every module secretly works **against** whoever runs it.

> ⚠️ **This is a self-inflicted gag for a video.** You install it on *yourself*, knowingly.
> It only ever affects the local player. It does not touch other players, cannot deal damage
> on an authoritative server, sends no data anywhere, and contains nothing that would work as
> a real cheat. It is a troll, not a hack.

## What each module actually does

| Module | Looks like | Actually does |
| --- | --- | --- |
| **Aimbot** | Snaps aim to enemies | Yanks your camera to a random wrong direction the instant you attack, so you whiff |
| **KillAura** | Auto-hits nearby mobs | Swaps your held item to a random slot, drops it, or smacks a mob once to aggro it |
| **Speed** | Movement boost | Forces short forward bursts (into walls / off ledges), then a sluggish stutter |
| **Flight** | Creative flight | A limp upward hop that immediately dies — "failed to engage" |
| **X-Ray** | Ores through walls | Renders **fake** ore veins that aren't really there, so you mine nothing |
| **AutoClicker** | Rapid auto-click | Randomly flickers your inventory open/closed or throws a whole stack |
| **AutoTotem** | Keeps a totem in offhand | Swaps the totem *out* of your offhand at the worst moments |
| **ESP** | Players through walls | Draws fake red player boxes in empty directions |

Everything is **probabilistic and delay-gated**, so nothing fires in the first few seconds —
it reads like the cheat is "glitching," not obviously trolling.

## Controls

| Key | Action |
| --- | --- |
| **Right Shift** | Open / close the SuperCheat menu (toggle modules, set intensity) |
| **P** | **Panic** — instantly disables every module and hides the HUD |

Both are rebindable in the config file *and* in vanilla **Options → Controls → SuperCheat**.

## Config

Created on first launch at `.minecraft/config/supercheat.json`:

```json
{
  "intensity": 3,
  "menuKey": 344,
  "panicKey": 80,
  "hudEnabled": true,
  "modules": {
    "Aimbot": true, "KillAura": true, "Speed": true, "Flight": true,
    "X-Ray": true, "AutoClicker": true, "AutoTotem": true, "ESP": true
  }
}
```

- **`intensity`** (1–10): the master chaos dial. `1` = rare and subtle (good for the slow
  reveal in a video), `10` = near-constant sabotage. It scales every module's random delays
  and trigger chances.
- **`menuKey` / `panicKey`**: GLFW key codes (`344` = Right Shift, `80` = `P`).
- **`hudEnabled`**: draw the always-on corner HUD.
- **`modules`**: per-module on/off. Toggling in the GUI writes back here.

## Build

Requires **JDK 21**.

```bash
./gradlew build
```

Output jar: `build/libs/supercheat-1.0.0.jar`.

> The Gradle wrapper JAR (`gradle/wrapper/gradle-wrapper.jar`) is a binary and is not
> committed. If it's missing, generate it once with a local Gradle install:
> ```bash
> gradle wrapper --gradle-version 8.10.2
> ```
> After that, `./gradlew` works normally.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for **1.21.1**.
2. Drop these into `.minecraft/mods/`:
   - [Fabric API](https://modrinth.com/mod/fabric-api) for 1.21.1
   - `supercheat-1.0.0.jar`
3. Launch the **fabric-loader-1.21.1** profile.

## Run in a dev environment

```bash
./gradlew runClient
```

## How the sabotage works (technical)

A client-side mod can't deal damage or move the player on an authoritative server directly —
the server is the source of truth. So SuperCheat only ever performs **legitimate client
actions** the server already accepts:

- **Camera / input**: `setYaw`/`setPitch` and a `KeyboardInput` mixin that overrides
  `movementForward` during Speed bursts.
- **Item handling**: `UpdateSelectedSlotC2SPacket` (hotbar swap), `dropSelectedItem`, and
  `PlayerActionC2SPacket.SWAP_ITEM_WITH_OFFHAND` (the same action the vanilla F key sends).
- **Fake rendering**: `WorldRenderEvents` line boxes for the fake X-Ray ores and ESP players —
  purely client-side visuals with no real blocks or entities behind them.

Key source files:

- `SuperCheatClient` — entrypoint, keybinds, event wiring
- `module/Module`, `module/ModuleManager` — the module system + panic state
- `module/impl/*` — the eight modules
- `mixin/client/MinecraftClientMixin` — attack-timing hook for Aimbot
- `mixin/client/KeyboardInputMixin` — input injection for Speed
- `gui/ClickGuiScreen`, `gui/HudOverlay` — the menu and HUD
- `config/SuperCheatConfig` — JSON config

## License

MIT. Do whatever; it's a joke mod.
