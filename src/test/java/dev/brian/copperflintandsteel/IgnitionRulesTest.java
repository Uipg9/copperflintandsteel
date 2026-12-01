package dev.brian.copperflintandsteel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class IgnitionRulesTest {
	@Test
	void durabilityIsFortyUses() {
		assertEquals(40, IgnitionRules.MAX_DURABILITY);
		assertTrue(IgnitionRules.MAX_DURABILITY < IgnitionRules.VANILLA_DURABILITY);
	}

	@Test
	void eachIgnitionCostsOneDurability() {
		assertEquals(1, IgnitionRules.DAMAGE_PER_USE);
	}

	@Test
	void primesTntOnlyWithCopperFlintAndSteelOnTnt() {
		assertTrue(IgnitionRules.shouldPrimeTnt(true, true, false, false));
		assertFalse(IgnitionRules.shouldPrimeTnt(false, true, false, false));
		assertFalse(IgnitionRules.shouldPrimeTnt(true, false, false, false));
	}

	@Test
	void spectatorsCannotPrimeTnt() {
		assertFalse(IgnitionRules.shouldPrimeTnt(true, true, true, false));
	}

	@Test
	void sneakingSkipsTheBlockLikeVanilla() {
		// Vanilla skips Block#useItemOn while secondary-using with an item; the item's useOn runs instead.
		assertFalse(IgnitionRules.shouldPrimeTnt(true, true, false, true));
		assertFalse(IgnitionRules.shouldLightCandleCake(true, true, false, true));
	}

	@Test
	void lightsOnlyUnlitCandleCakesWithCopperFlintAndSteel() {
		assertTrue(IgnitionRules.shouldLightCandleCake(true, true, false, false));
		assertFalse(IgnitionRules.shouldLightCandleCake(false, true, false, false));
		assertFalse(IgnitionRules.shouldLightCandleCake(true, false, false, false));
		assertFalse(IgnitionRules.shouldLightCandleCake(true, true, true, false));
	}

	@Test
	void primesOnlyAdultExplodableSulfurCubes() {
		assertTrue(IgnitionRules.shouldPrimeSulfurCube(true, false, true, false));
		assertFalse(IgnitionRules.shouldPrimeSulfurCube(false, false, true, false));
		assertFalse(IgnitionRules.shouldPrimeSulfurCube(true, true, true, false));
		assertFalse(IgnitionRules.shouldPrimeSulfurCube(true, false, false, false));
		assertFalse(IgnitionRules.shouldPrimeSulfurCube(true, false, true, true));
	}
}
