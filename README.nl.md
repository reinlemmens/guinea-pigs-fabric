# Cavia's

*[English](README.md) · **Nederlands***

Temmbare cavia's voor **Minecraft 26.2**, Fabric. Twaalf vachtkleuren, vastgelegd
als data — een dertiende is één JSON-bestand en één PNG, zonder opnieuw te
bouwen.

Gemaakt omdat [Giddy Guinea Pigs](https://www.curseforge.com/minecraft/mc-mods/giddy-guinea-pigs)
alleen voor Forge 1.20.1 bestaat, en er op het moment van schrijven helemaal
geen cavia-mod voor 26.2 was. Dit is origineel werk, geen port: er is geen code
of beeldmateriaal uit overgenomen.

## Wat het toevoegt

- Een temmbare cavia die spawnt in Meadow, Plains, Savanna en Sparse Jungle, in
  groepen van 3–6
- Twaalf vachten — zes effen en zes met patroon, uit één script gegenereerd, met
  ogen, neus en roze binnenoortjes
- Kuddegedrag: een losse cavia loopt terug naar de dichtstbijzijnde soortgenoot
- Temmen met wortels, ongeveer één op de drie pogingen
- Fokken met wortel, biet of paardenbloem; het jong erft de vacht van een ouder,
  met 1 kans op 20 op een andere. Baby's zijn 60% van de grootte
- **Rechtsklik** elke cavia met lege hand om hem **op te pakken** — hij wordt
  een voorwerp dat je draagt, met vacht, naam, leeftijd en eigenaar erin, en
  hij zit zichtbaar op je schouder zolang je hem vasthoudt.
  **Rechtsklik op een blok** om hem weer neer te zetten
- **Sluipen + rechtsklik** laat hem **zitten**; nogmaals en hij staat weer op
- **Rechtsklik een zittende** cavia om te **aaien** — hartjes en een piepje
- Rauw en gebakken caviavlees aan een spies, te bereiden in oven, rookoven of
  op een kampvuur, en meteen gebakken als het dier in brand sterft
- Een spawn-ei

Geen eigen geluiden, geen hokken. Bewuste keuze.

## Installeren

Zie [docs/INSTALL.nl.md](docs/INSTALL.nl.md). Kort: Fabric API en deze jar, op
elke machine die meespeelt. Werkt met de officiële launcher én met Lunar Client
— kies daar Lunar 26, versie 26.2, loader Fabric. Lunar bevat Fabric API al, dus
daar volstaat deze ene jar.

## Zelf bouwen

```bash
./gradlew build
```

De jar komt in `build/libs/`. Je hebt niets vooraf nodig behalve een JDK om
Gradle te draaien — de Java 25-toolchain wordt automatisch opgehaald.

```bash
./gradlew test        # unit tests
./gradlew runClient   # ontwikkelclient
./gradlew runServer   # ontwikkelserver
```

Vachttextures opnieuw genereren na het aanpassen van kleuren of patronen:

```bash
python3 tools/generate_textures.py --out src/main/resources/assets/guineapigs/textures/entity/guinea_pig
```

Item-iconen, en een zij-/vooraanzicht om de UV-mapping te controleren zonder het
spel te starten:

```bash
python3 tools/generate_item_icons.py --out src/main/resources/assets/guineapigs/textures/item
```

De generator is deterministisch — zelfde invoer, byte-identieke uitvoer.

## Een vacht toevoegen

Eén JSON-bestand en één PNG, in een datapack en een resource pack. Geen Java,
geen herbouw. Zie het einde van [docs/INSTALL.nl.md](docs/INSTALL.nl.md).

## Voor wie zelf voor 26.2 gaat modden

Drie dingen kosten echt tijd en zijn het weten waard:

- **26.2 is niet meer geobfusceerd.** De echte klassennamen staan in de jar.
  Yarn stopte bij 1.21.11 en Mojang publiceert geen mappings meer voor 26.x,
  omdat ze overbodig zijn. Loom accepteert geen `mappings`-regel, en
  `modImplementation` bestaat niet meer — gebruik gewoon `implementation`. Beide
  wél opgeven laat de build falen.
- **Zet Loom vast op 1.16.2 en Gradle op 9.5.1.** Loom 1.17.x en 1.18-alpha
  falen allebei op 26.2, en Gradle 9.7 breekt de foojay-resolver 0.9.0. Fabric
  API en ModMenu bouwen 26.x op precies deze combinatie.
- **Hernoemingen die pijn doen:** `ResourceLocation` → `Identifier`,
  `ResourceKey.location()` → `identifier()`, opslag via `CompoundTag` →
  `ValueInput`/`ValueOutput`, `Level.isClientSide` is nu een methode, en dieren
  zitten in subpackages per familie (`animal/feline/Cat`).

Signaturen die tegen de echte jar zijn geverifieerd staan in
[docs/superpowers/specs/2026-08-22-mc-26.2-api-notes.md](docs/superpowers/specs/2026-08-22-mc-26.2-api-notes.md)
(Engels).

## Licentie

MIT.
