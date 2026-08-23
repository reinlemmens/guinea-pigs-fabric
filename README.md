# Guinea Pigs

***English** · [Nederlands](README.nl.md)*

Tameable guinea pigs for **Minecraft 26.2**, Fabric. Twelve coats, defined as
data so a thirteenth needs one JSON file and one PNG — no rebuild.

Built because [Giddy Guinea Pigs](https://www.curseforge.com/minecraft/mc-mods/giddy-guinea-pigs)
is Forge 1.20.1 only, and at the time of writing no guinea pig mod existed for
26.2 at all. This is original
work, not a port: no code or art is taken from it.

## What it adds

- A tameable guinea pig that spawns in Meadow, Plains, Savanna and Sparse
  Jungle, in groups of 3–6
- Twelve coats — six solids and six patterns, generated from one script, with
  eyes, nose and pink inner ears
- Herd behaviour: a lone guinea pig walks back to its nearest own kind
- Taming with carrots, roughly one try in three
- Breeding with carrot, beetroot or dandelion; the baby inherits a parent's
  coat, with a 1-in-20 chance of a different one. Babies render at 60%
- **Right-click** any guinea pig with an empty hand to **pick it up** — it
  becomes an item you carry, keeping its coat, name, age and owner, and it
  rides visibly on your shoulder while you hold it.
  **Right-click a block** to set it down again
- **Sneak + right-click** to make it **sit**; the same again stands it up
- **Right-click a sitting** guinea pig to **pet** it — hearts and a squeak
- Raw and cooked guinea pig — served on a skewer, cookable in furnace, smoker
  or campfire, and dropped already cooked if the animal dies burning
- A spawn egg

No custom sounds and no hutch blocks. Deliberately.

## Install

See [docs/INSTALL.md](docs/INSTALL.md). Short version: Fabric API and this jar,
on every machine that plays together. Works with the official launcher and with
Lunar Client — pick Lunar 26, version 26.2, loader Fabric. Lunar already bundles
Fabric API, so it needs only this jar.

## Build

```bash
./gradlew build
```

The jar lands in `build/libs/`. Requires nothing preinstalled but a JDK to run
Gradle — the Java 25 toolchain is provisioned automatically.

```bash
./gradlew test        # unit tests
./gradlew runClient   # dev client
./gradlew runServer   # dev server
```

Regenerate the coat textures after editing palettes or patterns:

```bash
python3 tools/generate_textures.py --out src/main/resources/assets/guineapigs/textures/entity/guinea_pig
```

Item icons, and a rendered side/front preview to check the UV mapping without
launching the game:

```bash
python3 tools/generate_item_icons.py --out src/main/resources/assets/guineapigs/textures/item
```

The generator is deterministic — same input, byte-identical output.

## Adding a coat

One JSON file and one PNG, in a datapack and resource pack. No Java, no
rebuild. See the end of [docs/INSTALL.md](docs/INSTALL.md).

## Notes for anyone modding 26.2

Three things cost real time and are worth knowing:

- **26.2 ships unobfuscated.** Real class names are in the jar. Yarn stopped at
  1.21.11 and Mojang publishes no mappings for 26.x because none are needed.
  Loom takes no `mappings` declaration, and `modImplementation` no longer
  exists — use plain `implementation`. Declaring either fails the build.
- **Pin Loom 1.16.2 and Gradle 9.5.1.** Loom 1.17.x and 1.18-alpha both fail on
  26.2; Gradle 9.7 breaks the foojay resolver 0.9.0. Fabric API and ModMenu
  both build 26.x on exactly this pairing.
- **Renames that bite:** `ResourceLocation` → `Identifier`,
  `ResourceKey.location()` → `identifier()`, `CompoundTag` save data →
  `ValueInput`/`ValueOutput`, `Level.isClientSide` is now a method, and animals
  moved into per-family subpackages (`animal/feline/Cat`).

Signatures verified against the real jar are in
[docs/superpowers/specs/2026-08-22-mc-26.2-api-notes.md](docs/superpowers/specs/2026-08-22-mc-26.2-api-notes.md).

## Licence

MIT.
