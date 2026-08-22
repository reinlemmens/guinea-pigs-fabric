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

## Son — also the official launcher, not Lunar

**Lunar Client cannot run this mod.** Checked on 2026-08-22: Lunar's Fabric
module targets **Minecraft 1.21.11**, not 26.2. Its bundled modpack pins
`minecraft: 1.21.11` and ships 1.21.11 builds of Fabric API, Sodium and Iris.
1.21.11 is the last obfuscated Minecraft version — the same point where Yarn
mappings stopped — so Lunar's Fabric support has not crossed into the 26.x era
even though Fabric Loader and Fabric API have.

Dropping this jar into `~/.lunarclient/profiles/*/mods/` fails: `fabric.mod.json`
requires `"minecraft": "26.2"`, so the loader refuses to load it.

So his side is the same as Rein's: Fabric through the official Minecraft
launcher, both jars in the mods folder. On Windows that folder is:

```
%APPDATA%\.minecraft\mods
```

He keeps Lunar installed for anything else; it is a separate launcher and this
does not interfere with it. He just cannot use it for this world.

If Lunar later ships a Fabric module for 26.x, this jar will work there
unmodified — nothing in it depends on the launcher.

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
