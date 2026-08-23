# Cavia's installeren

*[English](INSTALL.md) · **Nederlands***

Je hebt **Minecraft Java Edition 26.2** nodig. Geen Bedrock, geen andere versie —
de mod weigert te laden op iets anders.

Iedereen die samen speelt heeft dezelfde jar nodig. Cavia's zijn echte entities,
dus wie de mod niet heeft ziet helemaal niets staan waar ze lopen.

Kies je launcher:

- [Lunar Client — Windows en Mac](#lunar-client)
- [Officiële Minecraft-launcher — Mac](#officiële-launcher--mac)
- [Officiële Minecraft-launcher — Windows](#officiële-launcher--windows)

Download de jar van de [Releases-pagina](../../releases).

---

## Lunar Client

Lunar draait Fabric-mods op 26.2 — getest en werkend, het start op als
"Lunar Client 26.2 with Fabric".

**Lunar bevat Fabric API al**, dus de jar van deze mod is het enige bestand dat
je hoeft toe te voegen.

1. Open Lunar Client.
2. Klik op het kleine **pijltje** naast **Launch Game** om de versiekiezer te
   openen.
3. Kies de kaart **Lunar 26**.
4. Zet **Version** op **26.2**.
5. Zorg dat onder **Loaders** ook **Fabric** aan staat — dat is het tweede
   icoon, naast het grasblok.
6. Klik één keer op **Launch Game**, laat hem tot het titelscherm komen en sluit
   af. Deze eerste start maakt de profielmap aan.
7. Zet `guineapigs-<versie>.jar` in de mods-map van dat profiel:

   | Platform | Map |
   |---|---|
   | Mac | `~/.lunarclient/profiles/26/mods/fabric-26.2/` |
   | Windows | `%USERPROFILE%\.lunarclient\profiles\26\mods\fabric-26.2\` |

   De jar in Lunars eigen **Mods**-paneel slepen werkt ook.
8. Start opnieuw.

Een mod die je toevoegt terwijl het spel draait wordt niet opgepikt. Altijd
herstarten.

Het profiel heeft een schakelaar tussen een **isolated profile** en **using
global .minecraft**. Op de globale stand deelt Lunar werelden en mods met de
officiële launcher, handig als je beide gebruikt.

---

## Officiële launcher — Mac

1. Download de Fabric-installer van <https://fabricmc.net/use/installer/>.
2. Start hem. Kies het tabblad **Client**, zet **Minecraft Version** op **26.2**
   en klik **Install**.
3. Open de Minecraft-launcher. In de keuzelijst naast Play staat nu een
   installatie **fabric-loader-26.2**. Selecteer die, start één keer en sluit
   af — zo worden de mappen aangemaakt.
4. Open de mods-map:

   ```bash
   mkdir -p ~/Library/Application\ Support/minecraft/mods && open ~/Library/Application\ Support/minecraft/mods
   ```

5. Zet er **twee** jars in:
   - `guineapigs-<versie>.jar`
   - **Fabric API** voor 26.2, van <https://modrinth.com/mod/fabric-api>
6. Start de installatie `fabric-loader-26.2`.

De launcher waarschuwt dat je een aangepaste installatie draait. Dat is normaal
bij elke mod; accepteren om door te gaan.

Je gewone installatie blijft ongemoeid — Fabric is een aparte regel in de
keuzelijst en je kunt altijd terugschakelen.

---

## Officiële launcher — Windows

1. Download de Fabric-installer (`.exe`) van
   <https://fabricmc.net/use/installer/>.
2. Start hem. Op het tabblad **Client** zet je **Minecraft Version** op **26.2**
   en klik je **Install**. Klaagt hij over Java, installeer dan eerst een JDK 21
   of nieuwer, bijvoorbeeld van <https://adoptium.net>.
3. Open de Minecraft-launcher, kies de installatie **fabric-loader-26.2**, start
   één keer en sluit af.
4. Open de mods-map — druk `Win + R`, plak dit en druk Enter:

   ```
   %APPDATA%\.minecraft\mods
   ```

   Bestaat de map niet, maak hem dan aan.
5. Zet er **twee** jars in:
   - `guineapigs-<versie>.jar`
   - **Fabric API** voor 26.2, van <https://modrinth.com/mod/fabric-api>
6. Start de installatie `fabric-loader-26.2`.

---

## Controleren of het werkt

Op het titelscherm hoort linksonder **"Minecraft 26.2 (Modded)"** te staan.

Druk in een wereld op `T` en begin te typen:

```
/summon guineapigs:
```

Vult hij automatisch aan, dan is de mod geladen. Probeer dan:

```
/summon guineapigs:guinea_pig ~ ~ ~ {variant:"guineapigs:himalayan"}
```

Himalayan heeft een licht lijf met een donkere kop en pootjes, dus daarmee zie je
het snelst of de textures goed op het model vallen.

Cavia's spawnen ook vanzelf in **Meadow**, **Plains**, **Savanna** en **Sparse
Jungle**, in groepen van 3–6.

---

## Bediening

| Handeling | Invoer |
|---|---|
| Temmen | Rechtsklik met een wortel, ongeveer één op drie |
| Oppakken / dragen | Rechtsklik met lege hand — werkt ook bij wilde |
| Neerzetten | Rechtsklik met de cavia op een blok |
| Zitten / opstaan | Sluipen + rechtsklik |
| Aaien | Rechtsklik op een **zittende** cavia |
| Fokken | Geef er twee een wortel, biet of paardenbloem |

Elke cavia kun je oppakken, tam of niet. Een gedragen cavia is een voorwerp, dus je kunt hem in een kist leggen of aan iemand geven, en vacht, naam, leeftijd en eigenaar blijven behouden. Laten zitten en aaien kan alleen de eigenaar van een tamme. Dragen
stopt zodra je het water in gaat, in een boot stapt of gaat slapen.

---

## Samen spelen

Wie de wereld host heeft de mod nodig, en iedereen die meedoet ook. Dat geldt
voor een echte server, voor "Open to LAN" vanuit singleplayer, en voor Lunar.

Iedereen moet **dezelfde versie** van de mod draaien.

**De kopie van de host bepaalt het gedrag.** Temmen, fokken, dragen en loot
draaien allemaal server-side, dus in andermans wereld telt zíjn jar, niet die
van jou. Draait de host een oudere versie, dan gebeuren nieuwere features
gewoon niet, ook al heb jij ze.

De twee foutrichtingen verschillen:

| Situatie | Gevolg |
|---|---|
| Host heeft de mod, iemand die inkomt niet | Die speler wordt **eruit gegooid** — Fabric weigert met "Received unknown remote registry entries from server" |
| Host heeft de mod niet, jij wel | Verbinden lukt, maar er is **geen enkele cavia** |
| Allebei wel, verschillende versie | Verbinden lukt, zolang geen van beide versies items of dieren heeft toegevoegd of weggehaald. Het gedrag volgt de host |

Voor een eigen server: zet de jar in de `mods`-map van de server, samen met
Fabric API, op een Fabric-server voor 26.2.

---

## Problemen oplossen

**Het spel sluit bij het opstarten, of meldt een incompatibele mod set.**
De mod vereist precies Minecraft 26.2 en Fabric Loader 0.19.3 of nieuwer. Bij de
officiële launcher heb je daarnaast Fabric API nodig — dat is wat het vaakst
vergeten wordt.

**De mod verschijnt niet nadat je hem hebt toegevoegd.**
Waarschijnlijk toegevoegd terwijl het spel draaide. Volledig afsluiten en
opnieuw starten.

**Eén speler ziet de cavia's niet.**
Die speler heeft de mod niet, of een andere versie ervan.

**Nergens cavia's te vinden.**
Ze spawnen in maar vier biomes, en alleen in nieuw gegenereerde chunks. Verken in
een bestaande wereld verder naar buiten, of gebruik het spawn-ei.

---

## Je eigen vacht toevoegen

Een vacht is één JSON-bestand en één PNG. Geen herbouw, geen nieuwe jar, geen
Java.

In de map `datapacks/<jouwpack>/` van een wereld:

```
pack.mcmeta
data/guineapigs/guineapigs/variant/mijnvacht.json
```

`mijnvacht.json`:

```json
{
  "asset_id": "guineapigs:entity/guinea_pig/mijnvacht",
  "spawn_conditions": [{ "priority": 0 }]
}
```

De texture komt in een resource pack op
`assets/guineapigs/textures/entity/guinea_pig/mijnvacht.png`, 64×32, volgens de
indeling in `tools/generate_textures.py`. Het makkelijkst begin je met een
bestaande vacht-PNG uit de jar en kleur je die om.

Wil je dat een vacht in één biome vaker voorkomt, geef hem dan een voorwaarde met
hogere prioriteit en houd een terugvaloptie:

```json
"spawn_conditions": [
  { "condition": { "type": "minecraft:biome", "biomes": "#minecraft:is_savanna" }, "priority": 1 },
  { "priority": 0 }
]
```
