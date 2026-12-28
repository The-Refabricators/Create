package com.simibubi.create.compat.farmersdelight;

import com.simibubi.create.compat.Mods;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class FarmersDelightCompat {
	private static final ResourceLocation RICH_SOIL = Mods.FARMERSDELIGHT.rl("rich_soil");

	public static boolean shouldHarvestMushroom(Level world, BlockPos pos, BlockState state) {
		return !BuiltInRegistries.BLOCK.getKey(world.getBlockState(pos.below()).getBlock()).equals(RICH_SOIL);
	}
}
