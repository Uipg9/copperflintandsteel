package dev.brian.copperflintandsteel.client;

import dev.brian.copperflintandsteel.Copperflintandsteel;
import dev.brian.copperflintandsteel.ModItems;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

/**
 * In-game test: real right-clicks with the copper flint and steel light fire, prime TNT, light candle cakes,
 * nether portals and campfires, ignite creepers and prime Sulfur Cubes; a dispenser lights fire,
 * and the item takes 1 damage per use.
 */
public class CopperflintandsteelClientGameTest implements FabricClientGameTest {
	private static final String ITEM = "copperflintandsteel:copper_flint_and_steel";
	private static final BlockPos TARGET = new BlockPos(3, 100, 5);
	private static final BlockPos ABOVE = TARGET.above();

	@Override
	public void runTest(ClientGameTestContext context) {
		expect(FabricLoader.getInstance().isModLoaded(Copperflintandsteel.MOD_ID), "mod not loaded");

		context.waitForScreen(TitleScreen.class);
		context.waitTicks(60);

		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(100);

			// registration, recipe, tags
			expect(BuiltInRegistries.ITEM.containsKey(Copperflintandsteel.id("copper_flint_and_steel")), "item not registered");
			expect(new ItemStack(ModItems.COPPER_FLINT_AND_STEEL).getMaxDamage() == 40, "max damage should be 40");
			boolean recipe = world.getServer().computeOnServer(server -> server.getRecipeManager()
				.byKey(ResourceKey.create(Registries.RECIPE, Copperflintandsteel.id("copper_flint_and_steel"))).isPresent());
			expect(recipe, "recipe missing");
			boolean tags = world.getServer().computeOnServer(server -> {
				ItemStack stack = new ItemStack(ModItems.COPPER_FLINT_AND_STEEL);
				return stack.is(ItemTags.CREEPER_IGNITERS) && stack.is(ItemTags.DURABILITY_ENCHANTABLE);
			});
			expect(tags, "item should be in creeper_igniters and enchantable/durability");
			pass("registration, recipe, tags");

			world.getServer().runCommand("gamemode survival @p");
			world.getServer().runCommand("fill 0 100 0 8 100 8 stone");
			world.getServer().runCommand("fill 0 101 0 8 104 8 air");
			world.getServer().runCommand("tp @p 3.5 101 3.5 0 0");
			context.waitTicks(10);

			// light fire on top of a block: fire appears, 1 damage
			give(world, ITEM);
			context.getInput().lookAt(TARGET);
			context.waitTicks(2);
			rightClick(context);
			expect(world.getServer().computeOnServer(s -> s.overworld().getBlockState(ABOVE).is(Blocks.FIRE)), "fire should appear");
			expectHeld(world, ITEM, 1, "after lighting fire");
			context.takeScreenshot("fire_lit");
			pass("light fire");

			// TNT: primed entity appears, TNT block removed, 1 damage
			world.getServer().runCommand("setblock 3 101 5 air");
			world.getServer().runCommand("setblock 3 100 5 tnt");
			give(world, ITEM + "[minecraft:damage=5]");
			context.waitTicks(3);
			rightClick(context);
			boolean primed = world.getServer().computeOnServer(s -> !s.overworld().getBlockState(TARGET).is(Blocks.TNT)
				&& !s.overworld().getEntitiesOfClass(PrimedTnt.class, new AABB(TARGET).inflate(3)).isEmpty());
			expect(primed, "TNT should be primed");
			expectHeld(world, ITEM, 6, "after priming TNT");
			context.takeScreenshot("tnt_primed");
			pass("prime TNT");
			// let it blow up harmlessly (creative), then rebuild the platform
			world.getServer().runCommand("gamemode creative @p");
			context.waitTicks(100);
			world.getServer().runCommand("fill 0 90 0 8 100 8 stone");
			world.getServer().runCommand("fill 0 101 0 8 104 8 air");
			world.getServer().runCommand("tp @p 3.5 101 3.5 0 0");
			world.getServer().runCommand("gamemode survival @p");
			context.waitTicks(10);
			context.getInput().lookAt(TARGET);

			// last durability point breaks it
			give(world, ITEM + "[minecraft:damage=39]");
			world.getServer().runCommand("fill 0 101 0 8 104 8 air");
			context.waitTicks(3);
			rightClick(context);
			expectHeld(world, "minecraft:air", 0, "after the 40th use");
			pass("break on last use");

			// dispenser facing up lights fire above it
			world.getServer().runCommand("fill 0 101 0 8 104 8 air");
			world.getServer().runCommand("setblock 6 101 6 dispenser[facing=up]{Items:[{Slot:0b,id:\"" + ITEM + "\",count:1}]}");
			world.getServer().runCommand("setblock 7 101 6 redstone_block");
			context.waitTicks(10);
			boolean dispensed = world.getServer().computeOnServer(s -> s.overworld().getBlockState(new BlockPos(6, 102, 6)).is(Blocks.FIRE));
			expect(dispensed, "dispenser should light fire");
			pass("dispenser");
			world.getServer().runCommand("fill 0 101 0 8 104 8 air");
			context.waitTicks(3);

			// candle cake: a hungry player lights it (vanilla would eat a slice and drop the candle)
			world.getServer().runCommand("setblock 3 101 5 candle_cake[lit=false]");
			world.getServer().runOnServer(server -> player(server).getFoodData().setFoodLevel(5));
			give(world, ITEM);
			context.getInput().lookAt(ABOVE);
			context.waitTicks(3);
			rightClick(context);
			BlockState cake = world.getServer().computeOnServer(s -> s.overworld().getBlockState(ABOVE));
			expect(cake.is(Blocks.CANDLE_CAKE) && cake.getValue(BlockStateProperties.LIT), "candle cake should be lit, was " + cake);
			int food = world.getServer().computeOnServer(server -> player(server).getFoodData().getFoodLevel());
			expect(food == 5, "candle cake should not be eaten, food went 5 -> " + food);
			expectHeld(world, ITEM, 1, "after lighting the candle cake");
			context.takeScreenshot("candle_cake_lit");
			pass("candle cake");
			world.getServer().runCommand("setblock 3 101 5 air");

			// nether portal: obsidian frame (2x3 inside) in the z=6 plane, click the top of the bottom obsidian
			world.getServer().runCommand("fill 2 100 6 5 104 6 obsidian");
			world.getServer().runCommand("fill 3 101 6 4 103 6 air");
			world.getServer().runCommand("tp @p 3.5 101 5.0 0 0");
			give(world, ITEM);
			context.waitTicks(5);
			context.getInput().lookAt(new BlockPos(3, 100, 6));
			context.waitTicks(3);
			rightClick(context);
			boolean portal = world.getServer().computeOnServer(s -> s.overworld().getBlockState(new BlockPos(3, 101, 6)).is(Blocks.NETHER_PORTAL));
			expect(portal, "nether portal should light in the obsidian frame");
			context.takeScreenshot("nether_portal");
			pass("nether portal");
			world.getServer().runCommand("fill 2 100 6 5 104 6 air");
			world.getServer().runCommand("fill 2 100 6 5 100 6 stone");
			world.getServer().runCommand("tp @p 3.5 101 3.5 0 0");
			context.waitTicks(5);

			// campfire: lit=false -> lit
			world.getServer().runCommand("setblock 3 101 5 campfire[lit=false]");
			give(world, ITEM);
			context.getInput().lookAt(ABOVE);
			context.waitTicks(3);
			rightClick(context);
			boolean campfire = world.getServer().computeOnServer(s -> s.overworld().getBlockState(ABOVE).getValue(BlockStateProperties.LIT));
			expect(campfire, "campfire should be lit");
			pass("campfire");
			world.getServer().runCommand("setblock 3 101 5 air");

			// creeper: right-click ignites it (minecraft:creeper_igniters tag); removed before it explodes
			world.getServer().runCommand("difficulty easy");
			world.getServer().runCommand("summon minecraft:creeper 3.5 101 5.5 {NoAI:1b}");
			give(world, ITEM);
			context.getInput().lookAt(ABOVE);
			context.waitTicks(3);
			rightClick(context);
			boolean ignited = world.getServer().computeOnServer(s -> s.overworld()
				.getEntitiesOfClass(Creeper.class, new AABB(ABOVE).inflate(3)).stream().anyMatch(Creeper::isIgnited));
			// discard, not kill: a dying creeper stays pickable for its 20-tick death animation and would
			// swallow the next right-click aimed at the same spot
			world.getServer().runOnServer(s -> s.overworld().getEntitiesOfClass(Creeper.class, new AABB(ABOVE).inflate(3))
				.forEach(Creeper::discard));
			expect(ignited, "creeper should be ignited");
			pass("creeper");

			// Sulfur Cube carrying TNT: right-click primes it (vanilla checks Items.FLINT_AND_STEEL by identity)
			world.getServer().runCommand("summon minecraft:sulfur_cube 3.5 101 5.5 {NoAI:1b,Age:0}");
			world.getServer().runOnServer(s -> s.overworld().getEntitiesOfClass(SulfurCube.class, new AABB(ABOVE).inflate(3))
				.forEach(cube -> cube.setItemSlot(EquipmentSlot.BODY, new ItemStack(Items.TNT))));
			context.waitTicks(5);
			boolean explodable = world.getServer().computeOnServer(s -> s.overworld()
				.getEntitiesOfClass(SulfurCube.class, new AABB(ABOVE).inflate(3)).stream().anyMatch(SulfurCube::canExplode));
			expect(explodable, "test setup: Sulfur Cube with TNT should be able to explode");
			give(world, ITEM);
			context.getInput().lookAt(ABOVE);
			context.waitTicks(3);
			rightClick(context);
			boolean cubePrimed = world.getServer().computeOnServer(s -> s.overworld()
				.getEntitiesOfClass(SulfurCube.class, new AABB(ABOVE).inflate(3)).stream().anyMatch(SulfurCube::isPrimed));
			// discard, not kill: a primed cube must not get a chance to explode next to the player
			world.getServer().runOnServer(s -> s.overworld().getEntitiesOfClass(SulfurCube.class, new AABB(ABOVE).inflate(3))
				.forEach(SulfurCube::discard));
			world.getServer().runCommand("difficulty peaceful");
			expect(cubePrimed, "Sulfur Cube should be primed");
			expectHeld(world, ITEM, 1, "after priming the Sulfur Cube");
			pass("sulfur cube");

			world.getServer().runCommand("item replace entity @p hotbar.0 with " + ITEM);
			world.getServer().runCommand("item replace entity @p hotbar.1 with " + ITEM + "[minecraft:damage=20]");
			world.getServer().runCommand("item replace entity @p hotbar.2 with minecraft:flint_and_steel");
			world.getServer().runCommand("item replace entity @p hotbar.3 with " + ITEM + "[minecraft:enchantments={\"minecraft:unbreaking\":3}]");
			context.getInput().lookAt(0f, 20f);
			context.waitTicks(10);
			context.takeScreenshot("hotbar");
		}
	}

	private static void rightClick(ClientGameTestContext context) {
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(5);
	}

	private static ServerPlayer player(net.minecraft.server.MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}

	private static void give(TestSingleplayerContext world, String stack) {
		world.getServer().runCommand("item replace entity @p weapon.mainhand with " + stack);
	}

	private static void expectHeld(TestSingleplayerContext world, String id, int damage, String when) {
		String actual = world.getServer().computeOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			ItemStack held = player.getMainHandItem();
			return BuiltInRegistries.ITEM.getKey(held.getItem()) + "#" + held.getDamageValue() + "x" + held.getCount();
		});
		String expected = id + "#" + damage + (id.equals("minecraft:air") ? "x0" : "x1");
		expect(actual.equals(expected), when + ": expected " + expected + " but held " + actual);
	}

	private static void pass(String step) {
		System.out.println("[copperflintandsteel-gametest] PASS " + step);
	}

	private static void expect(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
