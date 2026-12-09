# Eldoria: Forgotten Realms — 0.1.0 preview

An original dark-fantasy/adventure expansion for **Paper 26.2**, built for **Java 25** and **Wyck 3.4.0**.

## Important status

This is the first source preview / foundation, not the finished gigantic RPG expansion. It currently contains:

- 26 registered custom biome definitions with individual fog, sky, water, grass and foliage palettes.
- Deterministic large biome regions, assigned to **new chunks only** in the configured worlds.
- A small procedural ruined waystone point of interest in rare new chunks.
- Ambient particle pass with low configurable particle counts.
- Four summonable boss prototypes and boss-specific legendary drops.
- Periodic global atmosphere events (dark storm / arcane night).
- Optional automatic server resource-pack request (requires a hosted HTTPS ZIP and its SHA-1).
- Admin commands and a configuration file.

Not yet included in this preview: complete custom terrain/noise generation, large multi-room structures, animated custom 3D creature rigs, full quest chains, persistent evolving-region simulation, and a finished production resource pack. Those are planned as subsequent modules; this preview does not pretend they are already finished.

## Requirements

- Paper 26.2
- Java 25+
- Wyck 3.4.0 installed as a separate plugin: https://modrinth.com/plugin/wyck

Wyck 3.4.0 is the 3.x release line for Minecraft 26.2. Do not install Wyck 4.x on Paper 26.2.

## Build

Use JDK 25 and Gradle 9.2+ (or a compatible Gradle installation):

```bash
gradle clean build
```

The plugin JAR will be in `build/libs/`.

## Install

1. Back up the server and its worlds.
2. Install Wyck 3.4.0 in `plugins/`.
3. Build Eldoria and copy `build/libs/Eldoria-Forgotten-Realms-0.1.0-preview.jar` into `plugins/`.
4. Start the server once, then stop it and edit `plugins/EldoriaForgottenRealms/config.yml`.
5. Set `worlds.enabled` to the exact world folder names, e.g. `world_test` and `world`.
6. Restart the server.

## Existing worlds / safety

`worldgen.new-chunks-only: true` is the default. Eldoria only assigns its custom biome to chunks that are generated after the plugin is installed. Already explored chunks are not rewritten. In an existing world, new terrain appears naturally as players explore beyond the old border. The plugin does not reset or regenerate any world.

The preview currently paints a custom biome across a whole 16x16 chunk. It does not yet create a full custom biome source with bespoke terrain noise. That is a later world-generation milestone.

## Resource pack

The server cannot make clients download a file that is not hosted somewhere reachable. Create/host the final ZIP over direct HTTPS, calculate its SHA-1, then set:

```yaml
resource-pack:
  enabled: true
  url: "https://your-domain.example/eldoria-pack.zip"
  sha1: "40-character-lowercase-sha1-hash"
  required: false
```

The current ZIP in this preview is only a pack skeleton and visual-identity starter; it is not yet the final high-detail creature/model pack. Keep `enabled: false` until you have a finished hosted pack.

## Commands

- `/eldoria help`
- `/eldoria biomes`
- `/eldoria locate`
- `/eldoria boss summon dreadknight`
- `/eldoria boss summon frostbound`
- `/eldoria boss summon mire_abomination`
- `/eldoria boss summon wraith_dragon`
- `/eldoria reload`

Boss summoning requires `eldoria.boss` (default: op). Reload requires `eldoria.admin` (default: op).

## Performance notes

The ambience task is deliberately low-frequency and configurable. Ruins are only considered on newly generated chunks and use a small bounded block footprint. For a low-end server, increase `region-size-chunks`, reduce `particles-per-player`, and increase `ruin-chance-denominator`.

## Licenses / inspirations

Eldoria's code and original assets are intended to be original. Third-party plugins (Wyck, MythicMobs, ModelEngine, etc.) retain their own licenses and must be obtained separately. Do not copy model files or textures from other mods without permission; use them as visual references only.
