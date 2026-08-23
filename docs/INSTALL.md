# Installing Guinea Pigs

Two jars go on **every** machine that plays together: **Fabric API** and
**Guinea Pigs**. Both machines must run identical versions of both. A mismatch
shows up as a failed connection or missing guinea pigs, not a helpful error.

- Minecraft **26.2** exactly
- Fabric Loader **0.19.3** or newer
- Fabric API **0.158.0+26.2**
- Guinea Pigs **0.1.0** — `build/libs/guineapigs-0.1.0.jar`

Download Fabric API for 26.2 from <https://modrinth.com/mod/fabric-api>.

## Rein — official Minecraft launcher

1. Get the Fabric installer from <https://fabricmc.net/use/installer/>.
2. Run it, choose **Client**, Minecraft version **26.2**, and install.
3. Open the launcher; a "fabric-loader-26.2" installation appears. Launch it
   once so it creates its folders, then quit.
4. Put both jars in the mods folder:

   ```
   ~/Library/Application Support/minecraft/mods
   ```

   Open it quickly with:

   ```bash
   mkdir -p ~/Library/Application\ Support/minecraft/mods && open ~/Library/Application\ Support/minecraft/mods
   ```

5. Launch the Fabric installation. The title screen should list two mods.

Your vanilla 26.2 installation is untouched — Fabric is a separate entry in the
launcher, and you can switch back at any time.

## Son — Lunar Client works

Verified on 2026-08-23 by actually running it: Lunar Client launches
**"Lunar Client 26.2 with Fabric"**, and this mod loads inside it.

An earlier note in this repo claimed the opposite. That was wrong — it was
inferred from a single launch that happened to be on 1.21.11, not from what
Lunar offers. Lunar's version picker has a **Lunar 26** entry whose version
dropdown includes 26.2, with Fabric selectable as a loader.

Steps:

1. Open Lunar Client and go to the version picker (the chevron beside
   **Launch Game**).
2. Pick the **Lunar 26** card.
3. Set **Version** to **26.2**.
4. Make sure **Fabric** is selected under **Loaders** (the second icon, next
   to the grass block).
5. Launch once. That creates the profile folder.
6. Drop `guineapigs-0.1.0.jar` into:

   ```
   ~/.lunarclient/profiles/26/mods/fabric-26.2/
   ```

   On Windows the equivalent is `%USERPROFILE%\.lunarclient\profiles\26\mods\fabric-26.2\`.
   You can also drag it in through Lunar's own Mods panel.
7. Relaunch. A mod added while the game is running is not picked up.

**He does not need to install Fabric API separately.** Lunar's 26.2 Fabric
profile already ships `fabric-api-0.158.0+26.2`, the exact version this mod is
built against. Only this one jar is needed on his side.

Lunar's profile has a toggle between an **isolated profile** and **using global
.minecraft**. With the global setting it shares worlds and mods with the normal
launcher, which is convenient if he also uses that.

## Playing together

The person hosting needs the mods; so does everyone joining. Guinea pigs are
real entities, so a client without the mod cannot see them at all.

## Adding your own coat

A coat is one JSON file plus one PNG. No rebuild, no new jar.

In a world's `datapacks/<yourpack>/` folder:

```
pack.mcmeta
data/guineapigs/guineapigs/variant/mycoat.json
```

`mycoat.json`:

```json
{
  "asset_id": "guineapigs:entity/guinea_pig/mycoat",
  "spawn_conditions": [{ "priority": 0 }]
}
```

The texture goes in a resource pack at
`assets/guineapigs/textures/entity/guinea_pig/mycoat.png`, 64×32, matching the
layout in `tools/generate_textures.py`. Easiest route: copy an existing coat
PNG from the jar and recolour it.

To restrict a coat to a biome, raise its priority and add a condition:

```json
"spawn_conditions": [
  { "condition": { "type": "minecraft:biome", "biomes": "#minecraft:is_savanna" }, "priority": 1 },
  { "priority": 0 }
]
```
