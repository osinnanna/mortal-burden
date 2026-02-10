# MortalBurden — Consequences for Mortality in Minecraft (Fabric)

MortalBurden adds configurable, lightweight consequences to dying and respawning, aimed at making survival play more tense without being punishing by default. Everything is toggleable via gamerules so servers and single‑player worlds can tune the experience.

## Features at a Glance
**Core penalties and buffs:**
- **Inventory Penalty** — Delete a percentage of inventory on respawn when keepInventory is enabled
- **Burden Debuffs** — Temporary Weakness + Mining Fatigue after respawn
- **Fragile Hearts** — Respawn with half health + short Hunger effect
- **Grief Weight** — Slowness scales with how full your inventory is
- **Memory Grace** — Brief Night Vision + Resistance on respawn to help recovery

**Advanced features:**
- **Death Echo** — Temporary marker at death location with `/reclaim` command to recover lost items
- **Burden Score** — Accumulating death penalty with thresholds and decay via `/burden` command
- **Soulbound Charms** — Protect specific inventory slots from deletion via `/soulbound` command

## Table of Contents
- [What this mod does](#what-this-mod-does)
- [Requirements](#requirements)
- [Installation](#installation)
- [Configuration (Gamerules)](#configuration-gamerules)
- [Gameplay details](#gameplay-details)
- [Commands](#commands)
- [Tips for servers](#tips-for-servers)
- [Compatibility](#compatibility)
- [FAQ](#faq)
- [Development & building](#development--building)
- [License](#license)

## What this mod does
MortalBurden enhances the moment right after you die and respawn. By default it applies light, time‑limited debuffs and respawn modifiers. If your world uses keepInventory, the mod can also delete a configurable portion of your main inventory upon respawn to keep loss/defeat meaningful.

Nothing is forced: every mechanic can be toggled with a gamerule at any time.

## Requirements
- **Minecraft:** 1.21.11
- **Java:** 21+
- **Fabric Loader:** 0.18.4+
- **Fabric API:** latest for 1.21.11

## Installation
1. Install Fabric Loader for 1.21.11.
2. Place Fabric API and this mod's JAR into your mods folder.
3. Launch the game. The mod activates automatically on both client and server. Server‑side is required; clients do not need to install it when connecting to a server that has it (but having it installed is safe).

## Configuration (Gamerules)
All features are controlled by gamerules. Use the in‑game command (requires operator permission in multiplayer):
```
/gamerule <ruleName> <value>
```
Example: `/gamerule mortalburden:enable_inventory_penalty true`

Below are the available rules and their defaults. If a gamerule isn't set explicitly, the default shown here applies.

### Core feature toggles
- **mortalburden:enable_inventory_penalty** (default: `true`)
  - Only applies when vanilla keepInventory is true. Deletes a percentage of your main inventory on respawn.
- **mortalburden:enable_burden_debuffs** (default: `true`)
  - Gives Weakness and Mining Fatigue for a short time after respawn. Duration scales with world difficulty; intensity is slightly higher in Hardcore.
- **mortalburden:enable_fragile_hearts** (default: `true`)
  - Respawn with at most half health; also adds a brief Hunger effect.
- **mortalburden:enable_grief_weight** (default: `true`)
  - Applies Slowness after respawn that scales with how full your inventory is.
- **mortalburden:enable_memory_grace** (default: `true`)
  - Grants short Night Vision and Resistance to help you recover.

### Death Echo configuration
- **mortalburden:enable_death_echo** (default: `true`)
  - Creates a temporary marker at your death location. Use `/reclaim` within range to recover lost items before it expires.
- **mortalburden:death_echo_lifespan_ticks** (default: `2400` / 120 seconds)
  - How long the Death Echo persists before fading.
- **mortalburden:death_echo_reclaim_percent** (default: `20`)
  - Percentage chance to recover each deleted item when using `/reclaim`.
- **mortalburden:death_echo_spawns_wraiths** (default: `false`)
  - Reserved for future hostile mob spawning feature; currently no effect.

### Burden Score configuration
- **mortalburden:enable_burden_score** (default: `true`)
  - Tracks accumulated death penalties with escalating effects. Check with `/burden` command.
- **mortalburden:burden_per_death** (default: `10`)
  - How many burden points you gain per death.
- **mortalburden:burden_decay_per_min** (default: `1`)
  - Burden points removed every minute of survival.
- **mortalburden:burden_minor_threshold** (default: `20`)
  - Burden level that triggers minor penalties (Slowness I for 30s).
- **mortalburden:burden_major_threshold** (default: `50`)
  - Burden level that triggers major penalties (Slowness II + Weakness II for 60s).
- **mortalburden:burden_cap** (default: `100`)
  - Maximum burden score possible.

### Soulbound Charms configuration
- **mortalburden:enable_soulbound** (default: `true`)
  - Allows players to protect inventory slots from deletion. Use `/soulbound <slot>` command.
- **mortalburden:soulbound_slots** (default: `1`)
  - Maximum number of inventory slots that can be soulbound simultaneously.
- **mortalburden:soulbound_consumes_on_save** (default: `true`)
  - Reserved for item consumption mechanic; behavior may vary.

## Gameplay details

### Core Features

#### Inventory Penalty (keepInventory worlds only)
- If vanilla gamerule keepInventory is true and mortalburden:enable_inventory_penalty is true, the mod deletes a percentage of the player's MAIN inventory stacks upon respawn.
- The percentage depends on world difficulty and Hardcore mode:
  - **Peaceful:** 0%
  - **Easy:** 20%
  - **Normal:** 40%
  - **Hard:** 60% (80% in Hardcore)
- Only the main inventory is affected (not armor/off‑hand). Deletion is per‑stack, random, and respects the configured percent.
- Items in Soulbound slots (if configured) are protected from deletion.

#### Burden Debuffs (if enabled)
- After respawn you receive Weakness and Mining Fatigue. 
- Duration by difficulty: Peaceful 10s, Easy 20s, Normal 40s, Hard 60s. 
- Hardcore slightly increases the amplifier.

#### Fragile Hearts (if enabled)
- Sets your health to at most half on respawn (but not below 1 heart) and applies short Hunger.

#### Grief Weight (if enabled)
- Applies Slowness after respawn if your inventory is partially/fully filled. 
- The effect scales up to a modest cap based on inventory fullness (up to Slowness III).

#### Memory Grace (if enabled)
- Brief Night Vision (~15s) and Resistance (~10s) immediately on respawn to help recovery.

### Advanced Features

#### Death Echo (if enabled)
- When you die and respawn, your deleted items are stored at your death location as a temporary "Death Echo."
- A burst of SOUL particles marks the location and a chat message shows coordinates and remaining time.
- Default lifespan: **120 seconds** (configurable).
- Use `/reclaim` when within 5 blocks of your death location to attempt recovery.
- Each deleted item has a **20% chance** (configurable) to be returned to your inventory.
- After reclaiming or when time expires, the Death Echo fades permanently with a visual effect.

#### Burden Score (if enabled)
- Tracks your accumulated deaths as a persistent score (0-100 by default).
- Each death adds **10 burden points** (configurable).
- **At 20+ burden:** Minor penalties (Slowness I for 30s).
- **At 50+ burden:** Major penalties (Slowness II + Weakness II for 60s).
- Score decays by **1 point per minute** of survival (configurable).
- Use `/burden` command to check your current score.

#### Soulbound Charms (if enabled)
- Protect specific inventory slots from deletion during respawn.
- Use `/soulbound <slot>` to bind a slot (0-35 for main inventory).
- Use `/soulbound` without arguments to view currently bound slots.
- Toggle the same slot again to unbind it.
- Default maximum: **1 slot** (configurable up to multiple slots).
- Bound slots are preserved even when Inventory Penalty would normally delete them.

## Commands

### `/reclaim`
- Attempt to recover items from your Death Echo.
- Must be within 5 blocks of your death location.
- Items are recovered based on `death_echo_reclaim_percent` chance.
- Death Echo disappears after successful reclaim or expiration.

### `/burden`
- Check your current Burden Score.
- Shows current score and maximum cap.
- Only works if `enable_burden_score` is true.

### `/soulbound [slot]`
- **Without arguments:** Display currently soulbound slots.
- **With slot number (0-35):** Toggle soulbound status for that inventory slot.
- Respects `soulbound_slots` maximum limit.
- Only works if `enable_soulbound` is true.

## Tips for servers
- Start conservative. Defaults are designed to be light. Consider leaving Inventory Penalty on to keep death meaningful in keepInventory servers.
- Hardcore worlds: Expect stronger inventory penalties (80% loss on Hard). You can offset that by enabling Memory Grace or disabling Fragile Hearts.
- Per‑world tuning: Gamerules can be adjusted per world without restarting the server.
- Public servers: Consider disabling Fragile Hearts for a more forgiving experience.
- Challenge servers: Increase Burden Score thresholds and reduce decay for long-term consequences.

## Compatibility
- Works with most Fabric mods that do not replace the entire respawn flow.
- **keepInventory:** This mod only deletes items when vanilla keepInventory is true. If you rely on classic item drops, the mod will not delete items on respawn (your drops remain vanilla).
- **Client/Server:** Runs server‑side. Safe to include on clients; not required for clients to connect.
- **Data packs:** Compatible with most vanilla data packs.

## FAQ

**Q: Does it delete armor and off‑hand?**
- A: No. Only main inventory stacks (slots 0-35) are considered for deletion.

**Q: Does this work without keepInventory?**
- A: The inventory penalty does not apply when keepInventory is false; other effects (debuffs, fragile hearts, etc.) still apply if their gamerules are enabled.

**Q: Can I disable everything?**
- A: Yes. Every feature has its own gamerule toggle. Set all `enable_*` gamerules to false.

**Q: What happens if I die multiple times quickly?**
- A: Each death creates a new Death Echo, replacing the previous one. Burden Score accumulates up to the cap.

**Q: Are Soulbound slots persistent across sessions?**
- A: Currently no - soulbound slots are stored in memory and reset when the server restarts. Persistence may be added in future versions.

**Q: Can I change gamerules mid-game?**
- A: Yes! All gamerules can be changed at any time and take effect immediately.

## Development & building
- Clone the repository and open it in IntelliJ IDEA or your preferred IDE.
- Requirements: Java 21, Gradle (wrapper included).
- Useful Gradle tasks:
  - Windows: `gradlew.bat build`
  - Linux/macOS: `./gradlew build`
- Dev run configs are provided by Fabric Loom (use your IDE Gradle panel or run tasks).
- Output JAR will be in `build/libs/`

## License
- This project is licensed under CC0-1.0. See LICENSE in the repo for details.

## Credits
- Built with Fabric API. Inspired by making death matter without heavy punishment.
- Developed as a learning project for Minecraft mod development.

## Changelog

### v1.0.0 (Initial Release)
- ✅ **Core Features:**
  - Inventory Penalty with difficulty scaling
  - Burden Debuffs (Weakness + Mining Fatigue)
  - Fragile Hearts (half health respawn)
  - Grief Weight (inventory-based Slowness)
  - Memory Grace (Night Vision + Resistance)
- ✅ **Advanced Features:**
  - Death Echo with `/reclaim` command
  - Burden Score system with `/burden` command
  - Soulbound Charms with `/soulbound` command
- ✅ **Configuration:**
  - 20+ gamerules for full customization
  - Difficulty scaling for all features
  - Hardcore mode support
