package dev.brian.copperflintandsteel;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.jspecify.annotations.Nullable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Copperflintandsteel implements ModInitializer {
	public static final String MOD_ID = "copperflintandsteel";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModConfig.initialize();
		ModItems.initialize();
		UseBlockCallback.EVENT.register(Copperflintandsteel::useOnBlock);
		UseEntityCallback.EVENT.register(Copperflintandsteel::primeSulfurCube);
	}

	private static InteractionResult useOnBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		ItemStack held = player.getItemInHand(hand);
		boolean copper = held.is(ModItems.COPPER_FLINT_AND_STEEL);
		BlockState state = level.getBlockState(hit.getBlockPos());
		if (IgnitionRules.shouldLightCandleCake(copper, CandleCakeBlock.canLight(state), player.isSpectator(),
				player.isSecondaryUseActive())) {
			// Vanilla returns PASS here for Items.FLINT_AND_STEEL so FlintAndSteelItem#useOn lights the cake;
			// do the same via ItemStack#useOn (LIT, sound, game event, 1 damage, ITEM_USED stat) on both sides.
			return held.useOn(new UseOnContext(player, hand, hit));
		}
		if (IgnitionRules.shouldPrimeTnt(copper, state.getBlock() instanceof TntBlock, player.isSpectator(),
				player.isSecondaryUseActive())) {
			// The client cannot prime; claim the click so it does not predict a ghost fire, the server primes.
			return level.isClientSide() ? InteractionResult.SUCCESS : primeTnt(player, level, hand, hit.getBlockPos(), held);
		}
		return InteractionResult.PASS;
	}

	/** Mirrors TntBlock#useItemOn, which only checks Items.FLINT_AND_STEEL by identity. */
	private static InteractionResult primeTnt(Player player, Level level, InteractionHand hand, BlockPos pos, ItemStack held) {
		if (TntBlock.prime(level, pos, player, held)) {
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
			held.hurtAndBreak(IgnitionRules.DAMAGE_PER_USE, player, hand.asEquipmentSlot());
			player.awardStat(Stats.ITEM_USED.get(ModItems.COPPER_FLINT_AND_STEEL));
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	/** Mirrors SulfurCube#mobInteract, which only primes for Items.FLINT_AND_STEEL / FIRE_CHARGE by identity. */
	private static InteractionResult primeSulfurCube(Player player, Level level, InteractionHand hand, Entity entity,
			@Nullable EntityHitResult hit) {
		ItemStack held = player.getItemInHand(hand);
		if (!(entity instanceof SulfurCube cube) || !IgnitionRules.shouldPrimeSulfurCube(
				held.is(ModItems.COPPER_FLINT_AND_STEEL), cube.isBaby(), cube.canExplode(), player.isSpectator())) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel serverLevel) {
			if (!serverLevel.getGameRules().get(GameRules.TNT_EXPLODES)) {
				player.sendOverlayMessage(Component.translatable("block.minecraft.tnt.disabled"));
				return InteractionResult.PASS;
			}
			cube.primeTime(false);
			held.hurtAndBreak(IgnitionRules.DAMAGE_PER_USE, player, hand.asEquipmentSlot());
			player.awardStat(Stats.ITEM_USED.get(ModItems.COPPER_FLINT_AND_STEEL));
		}
		return InteractionResult.SUCCESS_SERVER;
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	/** Translation key following the vanilla convention: {@code category.modid.path}. */
	public static String langKey(String category, String path) {
		return category + "." + MOD_ID + "." + path;
	}
}
