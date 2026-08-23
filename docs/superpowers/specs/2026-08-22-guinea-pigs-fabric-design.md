# Guinea Pigs — Fabric mod for Minecraft 26.2

**Date:** 2026-08-22
**Status:** Historical — the design as approved before implementation.

> Kept as a record of the original plan, not as current documentation. Several
> details were overtaken by what the 26.2 jar actually contained: Minecraft 26.2
> ships unobfuscated so no mappings are needed, `spawn_weight` became vanilla's
> selector *priority*, follow range rose from 10 to 24, spawn groups from 2–4 to
> 3–6, and meat, herd behaviour and a spawn egg were added after play testing.
> For what the mod does now see the [README](../../../README.md); for how it was
> built and what changed, see the execution record at the end of the
> [implementation plan](../plans/2026-08-22-guinea-pigs-fabric.md).

## Purpose

Add tameable guinea pigs to Minecraft Java 26.2 so players on the official
launcher and on Lunar Client can find, tame, and breed them together, including
on a world opened to LAN.

This is original work, not a port. The mod that prompted it (Giddy Guinea Pigs)
is Forge 1.20.1 only, All Rights Reserved, and depends on three other mods. Its
source may be read as reference; no code or art from it may be copied.

## Constraints

- **Minecraft 26.2**, Fabric loader 0.19.3, Fabric API 0.158.0+26.2.
- **Mojang official mappings.** Yarn ends at 1.21.11 and has no 26.x builds.
- **Mixin-free.** Lunar Client loads plain Fabric content mods but rejects some
  mods that patch client internals. Avoiding mixins is the one hedge available.
- **Two jars maximum** on the player's side: Fabric API and this mod.
- Client and server logic in one jar; the mod must work as a LAN host's mod.

## Success criteria

1. Both players see guinea pigs, of the same coats, in the same world.
2. A guinea pig can be found naturally, tamed, and bred; the baby's coat
   descends from its parents.
3. Adding a new coat requires one JSON file and one PNG — no Java, no recompile.
4. The jar loads on Lunar Client 26.2.

## Architecture

Five units, each independently understandable:

| Unit | Responsibility | Depends on |
|---|---|---|
| `GuineaPigVariant` | One coat: texture, spawn weight, optional biome tag | Registry codecs |
| `GuineaPigVariants` | Dynamic registry key, JSON loading, weighted selection | `GuineaPigVariant` |
| `GuineaPig` | Entity: attributes, goals, taming, breeding, variant state | `GuineaPigVariants` |
| `GuineaPigModel` + `GuineaPigRenderer` | Client-side geometry and texture binding | `GuineaPig` |
| `GuineaPigsMod` / `GuineaPigsClient` | Registration entrypoints, spawn placement | all of the above |

Client-only code lives behind the client entrypoint so the mod stays valid on a
dedicated server.

## Variant system

A dynamic registry `guineapigs:variant`, loaded from
`data/<namespace>/guineapigs/variant/<name>.json`, following the pattern vanilla
uses for wolf variants since 1.20.5.

```json
{
  "texture": "guineapigs:textures/entity/guinea_pig/ginger.png",
  "spawn_weight": 10,
  "biomes": "#minecraft:is_meadow"
}
```

`biomes` is optional; omitted means the coat spawns anywhere the mob does.
`spawn_weight` is optional and defaults to 10.

The entity stores a `Holder<GuineaPigVariant>` in synced entity data, so clients
resolve the texture without extra packets. Registering the registry as synced
makes datapack-added coats work for joining clients.

**Natural spawn:** pick a variant by weight among those whose biome tag matches
the spawn location; fall back to the unrestricted set if none match.

**Breeding:** the baby copies one parent's variant, chosen at random with equal
probability. With probability 1/20 it instead rolls a random variant from the
full weighted set — a mutation, so breeding has a point beyond replacement.

## Entity behaviour

`GuineaPig extends TamableAnimal`.

- **Attributes:** max health 8, movement speed 0.22, follow range 10.
- **Size:** roughly 0.4 × 0.3 blocks. Baby scale 0.5.
- **Goals:** float, panic, sit-when-ordered, follow owner, tempt with the food
  tag, breed, random stroll, look at player, random look.
- **Untamed:** avoids players within ~8 blocks.
- **Taming:** feeding a carrot has a 1-in-3 chance per attempt, matching the
  ocelot's feel. Success emits heart particles; failure emits smoke.
- **Breeding food:** carrot, beetroot, dandelion — declared as an item tag so a
  datapack can extend it.
- **Sitting:** shift-right-click a tamed guinea pig toggles sitting.
- **Natural spawn:** `MobCategory.CREATURE` in Meadow, Plains, Savanna, and
  Sparse Jungle biomes, group size 2–4, registered through Fabric API biome
  modification.
- **Spawn egg** in the spawn-eggs creative tab.

Explicitly out of scope for v1: carrying or riding, custom sounds, hutch or
enclosure blocks, a guidebook.

## Model and textures

One model assembled from vanilla cube geometry: body, head, two ears, four
stubby legs, no tail. Rendered through 26.x's entity render-state pattern; the
exact API surface is confirmed against the real headers at setup, because it
changed in 1.21.2 and again in 26.x.

Textures are **generated**, not hand-drawn. A Python script takes a palette and
a pattern name and emits the UV-mapped PNG for the model's layout. This keeps
twelve coats visually consistent and makes a thirteenth a one-line change.

v1 coat set — twelve entries:

- Solids: white, cream, ginger, chocolate, black, grey.
- Patterns: dutch belt, tortoiseshell, roan, agouti, himalayan, brindle.

The generator and its palette definitions are committed, so coats are
reproducible rather than binary artifacts nobody can regenerate.

## Testing

**Unit tests**, for logic that runs without a game:

- Weighted variant selection respects weights and biome filtering.
- Biome-filtered selection falls back correctly when no coat matches.
- Breeding inheritance picks a parent variant, and mutation fires at its stated
  rate over a seeded sample.
- Variant JSON codec round-trips, including omitted optional fields.

**In-game verification** via Loom's `runClient`, driven directly:

1. Summon each variant explicitly; confirm all twelve render distinctly.
2. Tame with a carrot; confirm the chance behaviour and particles.
3. Breed two known coats; confirm the baby's coat descends from a parent.
4. Shift-right-click; confirm sitting persists across a save and reload.
5. Travel to each spawn biome — Meadow, Plains, Savanna, Sparse Jungle — and
   confirm natural spawns appear in groups.
6. Add a coat by dropping in one JSON and one PNG; confirm it loads without a
   rebuild.

A manual checklist covering these lives in the repo.

## Delivery

One jar. On the official launcher, install Fabric, then Fabric API and this jar
into the mods folder. On Lunar Client, pick Lunar 26 / version 26.2 / loader
Fabric and add this jar to the profile's mods folder — Lunar already bundles
Fabric API. Everyone must run identical versions.

## Risks

**26.2 API knowledge is stale.** The assistant's knowledge cutoff is May 2026;
26.2 shipped in June. The renderer and registry APIs will need iteration against
the compiler rather than recall. This is the dominant time cost and cannot be
estimated away.

**Lunar Client compatibility is unproven.** Lunar documents that not all mods
work. Staying mixin-free is the hedge. *(Resolved after the fact: Lunar runs
"Lunar Client 26.2 with Fabric" and loads this mod without trouble.)*

**Mojang mappings, not Yarn.** Most community references use Yarn names, so
every borrowed example needs translating.
