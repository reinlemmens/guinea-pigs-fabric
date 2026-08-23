# Installing Guinea Pigs

***English** · [Nederlands](INSTALL.nl.md)*

You need **Minecraft Java Edition 26.2**. Not Bedrock, not another version — the
mod refuses to load on anything else.

Everyone who plays together needs the same mod jar. Guinea pigs are real
entities, so a player without the mod sees nothing where they stand.

Pick your launcher:

- [Lunar Client — Windows and Mac](#lunar-client)
- [Official Minecraft launcher — Mac](#official-launcher--mac)
- [Official Minecraft launcher — Windows](#official-launcher--windows)

Download the jar from the [Releases page](../../releases).

---

## Lunar Client

Lunar runs Fabric mods on 26.2 — confirmed working, it launches as
"Lunar Client 26.2 with Fabric".

**Lunar already bundles Fabric API**, so this mod's jar is the only file to add.

1. Open Lunar Client.
2. Click the small **chevron** beside **Launch Game** to open the version picker.
3. Choose the **Lunar 26** card.
4. Set **Version** to **26.2**.
5. Under **Loaders**, make sure **Fabric** is selected — the second icon, beside
   the grass block.
6. Click **Launch Game** once, let it reach the title screen, then quit. This
   first run creates the profile folder.
7. Put `guineapigs-<version>.jar` in the profile's mods folder:

   | Platform | Folder |
   |---|---|
   | Mac | `~/.lunarclient/profiles/26/mods/fabric-26.2/` |
   | Windows | `%USERPROFILE%\.lunarclient\profiles\26\mods\fabric-26.2\` |

   Dragging the jar into Lunar's own **Mods** panel works too.
8. Launch again.

Lunar's profile has a toggle between an **isolated profile** and **using global
.minecraft**. On the global setting it shares worlds and mods with the official
launcher, which is convenient if you use both.

---

## Official launcher — Mac

1. Download the Fabric installer from <https://fabricmc.net/use/installer/>.
2. Run it. On the **Client** tab set **Minecraft Version** to **26.2**, then
   **Install**.
3. Open the Minecraft launcher. A **fabric-loader-26.2** installation appears in
   the dropdown beside Play. Select it, launch once, then quit — this creates
   the folders.
4. Open the mods folder:

   ```bash
   mkdir -p ~/Library/Application\ Support/minecraft/mods && open ~/Library/Application\ Support/minecraft/mods
   ```

5. Put **two** jars in it:
   - `guineapigs-<version>.jar`
   - **Fabric API** for 26.2, from <https://modrinth.com/mod/fabric-api>
6. Launch the `fabric-loader-26.2` installation.

The launcher warns that you are running a modified installation. That is normal
for any mod; accept it to continue.

Your vanilla installation is untouched — Fabric is a separate entry in the
dropdown, and you can switch back at any time.

---

## Official launcher — Windows

1. Download the Fabric installer (`.exe`) from
   <https://fabricmc.net/use/installer/>.
2. Run it. On the **Client** tab set **Minecraft Version** to **26.2**, then
   **Install**. If it complains about Java, install a JDK 21 or newer first,
   for example from <https://adoptium.net>.
3. Open the Minecraft launcher, select the **fabric-loader-26.2** installation,
   launch once, then quit.
4. Open the mods folder — press `Win + R`, paste the following, press Enter:

   ```
   %APPDATA%\.minecraft\mods
   ```

   Create the folder if it is not there.
5. Put **two** jars in it:
   - `guineapigs-<version>.jar`
   - **Fabric API** for 26.2, from <https://modrinth.com/mod/fabric-api>
6. Launch the `fabric-loader-26.2` installation.

---

## Checking it worked

On the title screen the bottom left should read **"Minecraft 26.2 (Modded)"**.

In a world, press `T` and start typing:

```
/summon guineapigs:
```

If it autocompletes, the mod is loaded. Then try:

```
/summon guineapigs:guinea_pig ~ ~ ~ {variant:"guineapigs:himalayan"}
```

Himalayan has a pale body with a dark head and feet, which makes it the quickest
way to see that textures are mapping correctly.

Guinea pigs also generate naturally in **Meadow**, **Plains**, **Savanna** and
**Sparse Jungle**, in groups of 3–6.

---

## Controls

| Action | Input |
|---|---|
| Tame | Right-click with a carrot, roughly one try in three |
| Pick up / carry | Right-click with an empty hand — works on wild ones too |
| Put down | Right-click a block with the carried guinea pig |
| Sit / stand | Sneak + right-click |
| Pet | Right-click a **sitting** guinea pig |
| Breed | Feed two of them a carrot, beetroot or dandelion |

Any guinea pig can be picked up, tame or not. A carried guinea pig is an item, so it can go in a chest or be handed to someone else, and it keeps its coat, name, age and owner. Sitting and petting are for the owner of a tamed one. Carrying one is
interrupted by entering water, boarding a boat or going to sleep.

---

## Playing together

Whoever hosts the world needs the mod, and so does everyone joining. That
applies to a dedicated server, to "Open to LAN" from single player, and to
Lunar.

Everyone must run the **same version** of the mod.

**The host's copy decides how things behave.** Taming, breeding, carrying and
loot all run server-side, so in someone else's world it is their jar that
matters, not yours. If the host runs an older version, features added in a
newer one simply do not happen, even if you have it.

The two failure directions are not the same:

| Situation | Result |
|---|---|
| Host has the mod, a joining player does not | That player is **disconnected** — Fabric refuses with "Received unknown remote registry entries from server" |
| Host does not have the mod, a joining player does | Connects fine, but there are **no guinea pigs at all** |
| Both have it, different versions | Connects, as long as neither version added or removed items or entities. Behaviour follows the host |

For a dedicated server, put the jar in the server's `mods` folder alongside
Fabric API, on a Fabric server for 26.2.

---

## Troubleshooting

**The game closes at startup, or reports an incompatible mod set.**
The mod needs exactly Minecraft 26.2 and Fabric Loader 0.19.3 or newer. On the
official launcher it also needs Fabric API — the most common omission.

**The mod does not appear after adding it.**
It was probably added while the game was running. Quit fully and relaunch.

**One player cannot see the guinea pigs.**
That player has no mod, or a different version of it.

**No guinea pigs anywhere.**
They spawn in four biomes only, and only in newly generated chunks. In an
existing world, explore further out or use the spawn egg.

---

## Adding your own coat

A coat is one JSON file plus one PNG. No rebuild, no new jar, no Java.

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
`assets/guineapigs/textures/entity/guinea_pig/mycoat.png`, 64×32, following the
layout in `tools/generate_textures.py`. The easiest start is to copy an existing
coat PNG out of the jar and recolour it.

To make a coat favour one biome, give it a higher-priority condition and keep a
fallback:

```json
"spawn_conditions": [
  { "condition": { "type": "minecraft:biome", "biomes": "#minecraft:is_savanna" }, "priority": 1 },
  { "priority": 0 }
]
```
