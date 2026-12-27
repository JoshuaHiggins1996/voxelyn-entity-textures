# Voxelyn Entity Textures

Resource pack features for mobs and block entities on [Voxelyn](https://voxelyn.net), in the OptiFine format that
packs already use:

- **Random and conditional textures**: `optifine/random/entity/.../<name>.properties` rules (also `optifine/mob/` and
  `etf/random/`), or simply numbered textures (`zombie2.png`, `zombie3.png`) picked per mob.
- **Emissive textures**: `<name>_e.png` overlays drawn at full brightness (suffixes from `optifine/emissive.properties`).
- **Blinking**: `<name>_blink.png` and `<name>_blink2.png`.

It is a client-side mod; servers do not need it.

## Credit and licence

This is a fork of **[Entity Texture Features](https://github.com/Traben-0/Entity_Texture_Features) by Traben**, ported
from a Mixin mod for Fabric, Forge and NeoForge to a native Voxelyn mod. All of the rule parsing and texture selection
logic is Traben's work. This fork is a separate mod: it is not Entity Texture Features, is not endorsed by its author,
and problems with it belong in this project, not the original's issue tracker or Discord.

Licensed under the GNU Lesser General Public License v3 (`LICENSE`), the same licence as the original. `NOTICE.md`
lists what was taken from upstream and what was changed.

## What works

| Feature | State |
| --- | --- |
| `.properties` rules: `textures`/`skins`, `weights`, and the OptiFine properties (`biomes`, `name`, `heights`, `health`, `baby`, `nbt`, `professions`, `colors`/`collarColors`, `sizes`, `dayTime`, `weather`, `moonPhase`, `blocks`) | Ported. Biome and name rules checked in game (see `testpack/`) |
| ETF's extra properties (`teams`, `items`, `speed`, `light`, `distance`, `dimension`, `variant`, date and time, `modLoaded` and so on) | Ported (compile; not each checked in game) |
| Numbered textures with no properties file ("true random") | Ported, checked in game |
| Rule re-checks as a mob changes (health, name), spawn-locked properties (biome, height) | Ported, with an "update frequency" setting |
| Emissive textures on mobs, their layers and block entity models | Ported, checked in game on mobs and on a chest |
| Chests, shulker boxes, banners and other block entities drawn from a texture atlas | Checked in game for a chest (variant files in the OptiFine folder) and a shulker box (variant beside the vanilla texture, drawn from the atlas). A banner's pole and cloth, bells, and lectern and enchanting table books go the same way and were not checked. Banner patterns, conduits and items drawn with these models (a shield or chest in a mob's hand) are not covered |
| Spider, enderman and phantom eyes, the guardian beam | Spider eyes checked in game (they follow the body's variant); the others go the same way and were not checked |
| Blinking | Simplified: a short blink about every 7 seconds, eyes closed while asleep. Upstream's blink length and frequency settings and per-texture blink properties are not ported |
| Settings | In Voxelyn's Mods menu: random textures, emissive textures, blinking, update frequency, emissive mode, texture logging |

## Not ported

- Player skin features (ETF's skin pixel markers: emissive, enchanted, capes, coat and villager nose options, the skin editor).
- Enchanted-glint overlay textures (`_enchant.png`).
- Decorated pots and paintings (the game looks their sprites up once, not per block), and the ender dragon's and
  breeze's eyes. Signs and beds are ordinary block models in Minecraft 26.4, not entity textures, so OptiFine-format
  rules for them do nothing here.
- Special cases upstream handles one by one: mooshroom mushrooms, parrots on shoulders, the ender dragon's parts,
  skulls, elytra and capes, armour trims, the entity shown inside a spawner (`isSpawner`), the warden's and other
  vanilla emissive layers being replaced.
- `vanillaBrightnessOverride`, `suppressParticles` and the render layer override keys in a properties file.
- Patching emissive pixels out of the base texture (not needed here: the overlay is a second pass of the same geometry).
- ETF's config screens and per-property/per-entity overrides, debug printouts and the entity debug click.
- Compatibility code for other mods (Iris, Sodium, Skin Layers, EMF and others) and ETF's public API for other mods.
- `TemperatureProperty` is not height-adjusted; `shadersEnabled` is always false.
- Upstream's language files, GUI textures and icon (left out: their licence is not stated separately).

## How it hooks the game

Entity Texture Features uses about sixty Mixin classes. This mod uses none: Voxelyn's mod API has four hooks for it
(`net.voxelyn.api.client.render.entity`, added to Voxelyn alongside this port).

1. **State**: `EntityRendering.renderStateData` and `EntityTextures.blockEntityStateData` run in the extract phase and
   put a `LiveState` (a wrapper over the live entity or block entity) on the vanilla render state, under a
   `RenderStateKey`. Upstream: mixins on `Entity`, `BlockEntity`, every render state class and both render dispatchers.
2. **Texture resolver**: `EntityTextures.resolver((subject, texture) -> replacement)` is called whenever a renderer or
   layer asks for a render type for a texture while an entity or block entity is being submitted. The mod looks the
   texture's rules up and returns the variant. Voxelyn says whether a texture is the model's own or one of its layers'
   (`RenderSubject.layer()`); layers follow the base texture's variant number when they have no rules of their own.
   Block entity models drawn from an atlas are asked about with the sprite's texture file, and eye layers and the
   guardian beam on every submit.
   Upstream: `MixinRenderLayer` on the render type factories plus one mixin per special renderer.
3. **Overlay passes**: `EntityTextures.overlay((subject, texture, renderType, passes) -> ...)` is called for each model
   a renderer submits; the mod adds a second pass of the same model with the emissive texture at full light.
   Upstream: `MixinModelPart` re-rendering model parts at draw time.
4. **Reload**: `ClientContext.resourceReloadListener` throws the caches away when resource packs change.

Because the overlay is submitted as an ordinary model with an ordinary render type, it goes through whatever the
renderer does with any other entity model, including a shader mod's pipeline.

## Building and testing

Needs a Voxelyn checkout (`voxelynDir` in `gradle.properties`) and JDK 25.

    gradlew build          # build/libs/voxelyn-entity-textures-<version>.jar
    gradlew runClient      # the game with this mod

The build runs unit tests for the limits on what a resource pack can ask for, as a server can send one. A properties
file that lists more than 10,000 textures or weights in one rule, or 50,000 in all, is ignored with a warning, and so is
one with a pattern (`regex:`, `pattern:`) that is too complex. A pattern that turns out to need too much work for a
name stops matching until the pack is loaded again.

`testpack/make_pack.py` writes a small resource pack with original, generated textures: zombies are purple with
glowing markings when named `Glow`, sand-striped when they spawned in a desert, and otherwise normal, blue or red;
creepers get a glowing pattern. `testpack/world-check.txt` is a script for Voxelyn's dev client that sets that scene
up and takes screenshots. `testpack/world-check-blocks.txt` does the same for block entities and layers: chests
and shulker boxes inside and outside a desert patch, and a spider named `Glow` beside a plain one.

`tools/preprocess.py` resolves upstream's multi-version preprocessor comments for one Minecraft version; it is how the
carried-over files were produced and is kept for pulling in later upstream changes.

## Screenshots

From `testpack/world-check.txt` with the test pack (in `screenshots/`):

- `etf-variants.png`: one row of zombies. Left to right: two that spawned in a desert patch (sand stripes, the biome
  rule), five unnamed ones (normal, blue or red by id), the one named `Glow` (purple, the name rule), and a creeper.
- `etf-emissive-dark.png`, `etf-emissive-close.png`: the same row at midnight with no night vision. Only the emissive
  overlays (Glow's eyes and markings, the creeper's pattern) stay bright.

From `testpack/world-check-blocks.txt`:

- `etf-blocks.png`, `etf-blocks-dark.png`: on the left, in the desert patch, a shulker box (magenta, drawn from the
  atlas) and a chest (teal; its lattice stays bright at midnight). On the right the same two blocks outside the desert,
  unchanged. (From 24 to 26 December the game draws its Christmas chest, a different texture; the pack carries the
  same rule for it.) The zombie named `Glow`
  wears iron armour, which keeps its own texture.
- `etf-spider-eyes.png`, `etf-spider-eyes-dark.png`: the spider named `Glow` is blue with green eyes
  (`spider_eyes2.png` follows `spider2.png`); the plain spider keeps vanilla's red eyes.
