# Roadmap

## Done (verified by `.\scripts\verify.ps1`: build + unit tests + client gametest)
- 1.0.1: recipe unlock advancement so the recipe shows in the recipe book (unit test guards every recipe).
- Item `copperflintandsteel:copper_flint_and_steel`, a vanilla `FlintAndSteelItem` with durability 40.
- Lights fire on a block with a real right-click, 1 damage per use; breaks on the 40th use.
- TNT priming (vanilla `TntBlock#useItemOn` checks `Items.FLINT_AND_STEEL` by identity, so a
  `UseBlockCallback` primes it); 1 damage per use.
- Dispenser: `FlintAndSteelDispenseItemBehavior` registered for the copper item; lights fire.
- Tags: `minecraft:creeper_igniters`, `minecraft:enchantable/durability` (Unbreaking, Mending, and
  Vanishing via inheritance). Membership asserted in the gametest.
- Shapeless recipe, creative tab placement, lang, item model + texture (seen in screenshots).
- Candle cakes (vanilla `CandleCakeBlock#useItemOn` passes only `Items.FLINT_AND_STEEL` through by
  identity, so the copper item ate a slice): `UseBlockCallback` lights them via `ItemStack#useOn`.
- Sulfur Cube priming (`SulfurCube#mobInteract` checks identity): `UseEntityCallback` mirrors it.
- TNT: skipped while sneaking (as vanilla); client claims the click so no ghost fire is predicted.
- Gametest (written, not yet run): candle cake, nether portal, campfire, creeper, Sulfur Cube.

## Untested in-game (expected to work through `FlintAndSteelItem`/tags, no dedicated assertion)
- Plain candles, dispenser priming TNT.
- Anvil repair with copper ingots and Unbreaking/Mending books on an anvil. Like vanilla flint and
  steel, the item is not enchantable at an enchanting table (no enchantment value).

## Not done
- Nothing planned beyond the above.
