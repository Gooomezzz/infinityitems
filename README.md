# Infinity Random Items (NeoForge 1.21.1)

Every block type in the game (vanilla and modded) drops one fixed random item, chosen per world and saved
permanently. Every item obtained this way carries the custom **Infinity** property.

## Build

Requirements: JDK 21 and Gradle 8.10+ (`gradle wrapper --gradle-version 8.10.2` creates the wrapper once).

    gradle build            # or ./gradlew build after creating the wrapper

The JAR is created at `build/libs/infinityrandomitems-1.0.0.jar`. Without a local setup, push this folder to a
GitHub repository: the workflow in `.github/workflows/build.yml` builds the JAR and uploads it as an artifact.

Dev runs: `gradle runClient`, `gradle runServer`.

## Install

Copy the JAR into the `mods` folder of a NeoForge 1.21.1 instance (client AND dedicated server: the mod adds a
data component and mixins, so both sides need it). Existing worlds work: assignments are created lazily the
first time each block type drops something.

## How it works

| Requirement | Implementation |
|---|---|
| Fixed random drop per block type | Global loot modifier (`RandomDropsModifier`) that *replaces* the drop list of any block loot table. |
| Per world, persistent | `RandomItemsData` (SavedData in the Overworld data storage, shared by Overworld/Nether/End), with a random per-world salt. |
| Modded blocks and items | Assignments are created lazily from the live registries, so any installed mod's blocks/items are included. |
| Infinity property | Custom data component `infinityrandomitems:infinity` (persistent + network synced), so it survives chests, hoppers, inventories, shulkers, multiplayer. |
| Placing / using does not consume | Mixin on `ItemStack#consume` (the vanilla "use up item" method). Moving stacks and taking crafting ingredients do not use it, so they behave normally. |
| Crafting result is never Infinity | Mixin on `ResultContainer#setItem` (backs crafting, smithing, stonecutter, anvil, grindstone result slots) + `ItemCraftedEvent` / `ItemSmeltedEvent` safety net. |
| No extra / duplicate drops | The loot list is replaced, not appended to; second halves of doors, tall plants and beds are skipped; shulker contents are preserved. |
| Exclusions | `config/infinityrandomitems-common.toml` -> `excludedItems` (ids and `*` globs), `excludedBlocks`. |

## Config (`config/infinityrandomitems-common.toml`)

`excludedItems`, `excludedBlocks`, `dropCountMin`, `dropCountMax`, `dropWhenVanillaDropsNothing`,
`harvestWithAnyTool`, `infiniteDurability`.

## Commands (op level 2)

- `/infinityrandom get <block>`: shows the item assigned to that block in this world.
- `/infinityrandom reroll <block>`: assigns a new random item to that block type.

## Known limitations

- Items that vanilla consumes with a direct `ItemStack#shrink` (bone meal, arrows fired from bows, dispenser
  placements, some modded items) are still consumed.
- A falling block (sand/gravel) that cannot land drops its vanilla item, outside the loot system.
- Anvil/grindstone/smithing results are normal items by design, so those operations remove Infinity.

## Test checklist

1. New world: break dirt, stone (with pickaxe), sand, oak log. Break the same type again: same item every time.
2. Close and reopen the world: same assignments. Create another world: different assignments.
3. Place an Infinity block repeatedly: the stack never shrinks. Eat/throw an Infinity item: not consumed.
4. Move the stack through chests, hoppers, shulker boxes: still Infinity (glint + tooltip).
5. Craft with Infinity ingredients (normal click and shift-click): ingredients are consumed, result has no glint/tooltip.
6. Break a door, bed, tall flower, shulker box: exactly one reward, shulker contents drop.
7. Dedicated server with a second client.
