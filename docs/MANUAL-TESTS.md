# Manual test checklist

Automated coverage and its limits are recorded honestly below. Anything marked
**needs a player** cannot be driven from a server console, because it requires
someone to hold an item and right-click.

## Already verified automatically

These ran against a real dedicated Minecraft 26.2 server on 2026-08-22 and
passed. Re-run them with `./gradlew runServer` if you change the relevant code.

- [x] Mod loads on a dedicated server — log shows `Guinea Pigs loaded`
- [x] Entity registers and summons — `summon guineapigs:guinea_pig`
- [x] Entity survives its AI tick without crashing
- [x] All twelve coats load from datapack JSON and are reachable — 60 summons
      produced every one of white, cream, ginger, chocolate, black, grey,
      dutch_belt, tortoiseshell, roan, agouti, himalayan, brindle
- [x] Explicit coats round-trip through NBT — summoning with
      `{variant:"guineapigs:black"}` reads back black
- [x] Breeding produces a baby whose coat descends from a parent — black × white
      gave one baby with a negative `Age` and a parent's coat
- [x] Coats survive a server restart
- [x] A thirteenth coat added as a world datapack loads with **no rebuild**
- [x] Spawn egg item is registered
- [x] Unit tests: variant codec round-trip, `asset_id` key, baby texture
      fallback, breeding inheritance, mutation rate (`./gradlew test`, 8 tests)

### Added after first play test, verified on a server

- [x] Loot table drops raw guinea pig — `/loot spawn` produced one
- [x] A guinea pig killed while on fire drops **cooked** meat — produced 2
- [x] Herd behaviour clumps them — mean nearest-neighbour spacing fell from
      6.2 to 1.6 blocks over two minutes and stayed there
- [x] Smelting, smoking and campfire recipes load without error

## Still to check in game

### Rendering — needs a person to look at it

- [ ] Summon one of each coat and confirm all twelve look distinct and
      correctly mapped (no scrambled or stretched texture):
      ```
      /summon guineapigs:guinea_pig ~ ~ ~ {variant:"guineapigs:tortoiseshell"}
      ```
- [ ] The body proportions read as a guinea pig — rounded, short-legged, no tail
- [ ] Babies render noticeably smaller (60%) and are not visually broken
- [ ] Eyes, nose and pink inner ears read correctly on the head
- [ ] Ears sit on the sides of the head, not on top
- [ ] Himalayan shows a pale body with dark head, ears and feet
- [ ] Dutch belt shows a band around the middle, not a smear

### Items — needs a player

- [ ] Spawn egg appears in the Spawn Eggs creative tab and works
- [ ] Raw and cooked guinea pig appear under Food and Drinks
- [ ] Raw guinea pig cooks in a furnace, smoker and on a campfire
- [ ] Killing one drops meat

### Carrying and petting — needs a player

- [ ] Right-clicking any guinea pig with an empty hand picks it up as an item
- [ ] Right-clicking a block sets it back down, facing you
- [ ] The one you set down has the same coat, name, age and owner as before
- [ ] A carried guinea pig survives being put in a chest and taken out again
- [ ] Picking up a baby gives back a baby, not an adult
- [ ] While held, the guinea pig appears on your shoulder with the right coat
- [ ] It sits at a sensible height — not floating, not sunk into your neck
- [ ] Other players see it on your shoulder too
- [ ] Sneak + right-click still toggles sitting
- [ ] Right-clicking a sitting guinea pig pets it — hearts, squeak, no spam when
      the button is held
- [ ] Another player cannot pick up or pet a guinea pig they do not own

### Behaviour — needs a player

- [ ] An untamed guinea pig flees when you approach
- [ ] Feeding carrots tames it after a few tries, with heart particles on
      success and smoke on failure
- [ ] A tamed guinea pig follows you when you walk away
- [ ] Shift-right-click makes it sit; it stays sitting when you walk off
- [ ] Sitting survives a save and reload
- [ ] A lone guinea pig walks back towards the others
- [ ] Two tamed guinea pigs fed carrots breed, and the baby's coat matches a
      parent (or occasionally neither — that is the 1-in-20 mutation)

### Natural spawning — needs world exploration

Server-console testing cannot cover this: natural spawning requires a player
nearby.

- [ ] Guinea pigs generate in **Meadow**
- [ ] ... in **Plains**
- [ ] ... in **Savanna**
- [ ] ... in **Sparse Jungle**
- [ ] They appear in small groups (2–4), not singly
- [ ] Regionally-flavoured coats skew correctly: agouti commoner in savanna,
      roan in meadow, tortoiseshell in plains, brindle in sparse jungle

Find a biome quickly with:

```
/locate biome minecraft:meadow
```

### Multiplayer — needs both machines

- [ ] Both players see guinea pigs
- [ ] Both see the **same** coat on the same animal
- [ ] A coat added by datapack on the host shows correctly on the joining client
- [x] **The Lunar Client question — answered: it works.** Lunar launches
      "Lunar Client 26.2 with Fabric" and loads this mod; `guineapigs` appears
      in its resource pack list with no errors. An earlier note claiming the
      opposite was wrong. See docs/INSTALL.md.
