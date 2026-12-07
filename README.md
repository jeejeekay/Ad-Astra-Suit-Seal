# Ad Astra Space Suit Sealing

A Forge 1.20.1 add-on for [Ad Astra](https://modrinth.com/mod/ad-astra) (1.15.x, needs Botarium). Seal any armor at a
smithing table so it works as a space suit piece, keeping its looks, stats and enchantments.

## Sealing
Smithing table: **sealing template + any armor piece + the matching suit piece** (helmet with helmet, boots with boots...).
The result is the same armor piece with "Space Suit" (purple) or "Insulated Space Suit" (gold) in its tooltip.

| Template | Suit piece used | Works like |
|---|---|---|
| Space Suit Sealing | Space Suit piece | Space suit: oxygen + cold protection |
| Insulated Suit Sealing | Netherite Space Suit piece | Netherite space suit: oxygen + cold + heat (Venus, Mercury), fire immunity |

- Any mix of sealed pieces and real Ad Astra suit pieces counts as a full suit. The weakest piece decides: heat
  protection needs every piece insulated (or netherite suit).
- A space-sealed piece can be re-sealed as insulated.
- Pieces Ad Astra already counts as a suit (its own suits, or anything in `ad_astra:space_suit_items`) can't be
  sealed. To make another mod's armor space-worthy, seal it rather than adding it to Ad Astra's tags: tagged
  chestplates have no oxygen tank.
- A sealed chestplate gets its own oxygen tank (1,000 mB, like the space suit; 2,000 mB on a netherite chestplate). Fill it in the Oxygen Loader or with a
  held Gas Tank, exactly like a real suit. Oxygen left in a suit chestplate used for sealing moves into the new tank.
- The oxygen bar on screen is Ad Astra's own, in the same place (Ad Astra's client config moves both).

## Unsealing
Put a sealed piece on its own in a **grindstone**: it comes back unsealed, enchantments kept. The seal, its oxygen
and any capacity upgrades are gone, and the template and suit piece are not refunded.

## Getting the templates
- Found in Ad Astra's chests: Space Suit Sealing in Moon dungeons and the Moon village blacksmith, Insulated Suit
  Sealing and Capacity Upgrade in the Mars temple (Capacity Upgrade also in large Moon dungeons).
- Copied like vanilla templates: 7 diamonds, a steel block in the center and the template above it = 2 templates. There is no recipe to make
  one from scratch; the first of each comes from a chest.

## Recipe viewers
JEI shows sealing and capacity upgrades in its Smithing tab, plus an info page on each template. EMI and REI read
JEI plugins through their own JEI support.

## Capacity Upgrade
Smithing table: **Capacity Upgrade template + a sealed chestplate or an Ad Astra suit chestplate + a tank**.

| Tank | Adds | Until the tank holds |
|---|---|---|
| Steel Tank | +100 mB | 2,000 mB |
| Desh Tank | +250 mB | 4,000 mB |
| Ostrum Tank | +500 mB | 8,000 mB |
| Calorite Tank | +2,000 mB | 10,000 mB |

Each tank can be used again and again until its limit (the recipe's `max_capacity`). Nothing goes past `maxCapacity`
in `config/adastra_sealing-common.toml` (10,000 mB).

## For pack makers
- A Sulfur Creeper blast drains a sealed or mixed suit's tank the same way Ad Astra drains a real suit (875 mB).
- Template loot: `data/adastra_sealing/loot_modifiers/*.json` (type `adastra_sealing:add_item`), listed in
  `data/forge/loot_modifiers/global_loot_modifiers.json`.
- Recipes are JSON: `adastra_sealing:sealing` (`template`, `addition`, `seal`: `space`/`insulated`) and
  `adastra_sealing:capacity_upgrade` (`template`, `addition`, `amount`, optional `max_capacity`).
- Tags: `#adastra_sealing:space_suit_pieces`, `#adastra_sealing:insulated_suit_pieces` (what can seal),
  `#adastra_sealing:netherite_tank` (chest pieces whose tank starts at twice the base capacity; the netherite
  chestplate by default),
  `#adastra_sealing:cannot_be_sealed` (armor that can't be sealed; empty by default).
- Stored in item NBT under `AdAstraSealing` (`Seal`, `Oxygen`, `CapacityBonus`).

## On 1.18.2
- The smithing table has no template slot before 1.20, so sealing is armor + the matching suit piece, and a Capacity
  Upgrade is a sealed chest piece + a tank. There are no template items, chest loot or copying recipes.
- Ad Astra's own suits have a fixed tank size here, so Capacity Upgrades only go on sealed chest pieces.
- Ad Astra has no events before 1.20; a mixin on its `ModUtils.armourIsOxygenated / armourIsFreezeResistant /
  armourIsHeatResistant` lets mixed suits count, and the oxygen is used at Ad Astra's rate (1 mB every 30 ticks).
- No JEI pages.
- Ad Astra 1.0's handheld gas tanks only refill its own suits; use the Oxygen Loader for sealed chest pieces.

## Building
This branch is Minecraft 1.18.2 (Fabric only, like Ad Astra 1.0). Each Minecraft version is its own branch, `mc/<version>` (like Rose Gold Equipment), with
one project per loader; Ad Astra 1.0 for 1.18.2 is Fabric only, so this branch only has `fabric/`. Build one with `gradlew build` inside its folder
(Java 17); the jar lands in that folder's `build/libs`. Ad Astra and its libraries are downloaded from Modrinth during the
build (the `*_modrinth_id` lines in `gradle.properties`).

GitHub builds every loader on each push (Actions tab; the jars are under each run's Artifacts). On Jake's PC every
branch is cloned into `Desktop\MODS\Minecraft\AdAstraSealing\<version>` and `build.ps1` there builds them all into
`AdAstraSealing\jars`.
