package dev.brian.copperflintandsteel;

/** Pure rules for the copper flint and steel (no Minecraft types, unit-tested). */
public final class IgnitionRules {
	public static final int VANILLA_DURABILITY = 64;
	public static final int MAX_DURABILITY = 40;
	public static final int DAMAGE_PER_USE = 1;

	private IgnitionRules() {
	}

	/**
	 * Vanilla TNT only accepts the iron flint and steel by identity, so the mod primes it itself.
	 * While secondary-using (sneaking) vanilla skips the block and runs the item, so the mod does too.
	 */
	public static boolean shouldPrimeTnt(boolean heldCopperFlintAndSteel, boolean targetIsTnt, boolean spectator,
			boolean secondaryUse) {
		return heldCopperFlintAndSteel && targetIsTnt && !spectator && !secondaryUse;
	}

	/**
	 * Vanilla CandleCakeBlock passes only the iron flint and steel through to the item by identity;
	 * any other item eats a slice. {@code canLight} is CandleCakeBlock#canLight (unlit candle cake).
	 */
	public static boolean shouldLightCandleCake(boolean heldCopperFlintAndSteel, boolean canLight, boolean spectator,
			boolean secondaryUse) {
		return heldCopperFlintAndSteel && canLight && !spectator && !secondaryUse;
	}

	/** Mirrors SulfurCube#mobInteract: only adults that can explode (has TNT, alive, not primed). */
	public static boolean shouldPrimeSulfurCube(boolean heldCopperFlintAndSteel, boolean baby, boolean canExplode,
			boolean spectator) {
		return heldCopperFlintAndSteel && !baby && canExplode && !spectator;
	}
}
