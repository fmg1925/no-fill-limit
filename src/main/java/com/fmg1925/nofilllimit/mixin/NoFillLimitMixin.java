package com.fmg1925.nofilllimit.mixin;

import com.fmg1925.nofilllimit.FillMessage;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.server.commands.FillCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(FillCommand.class)
public class NoFillLimitMixin {
	@ModifyVariable(
			method = "fillBlocks",
			at = @At("STORE"),
			name = "limit")
	private static int bypassBlockLimit(int limit) {
		// Sobreescribimos cualquier límite establecido por la gamerule
		return Integer.MAX_VALUE;
	}

	@ModifyVariable(method = "fillBlocks", at = @At("HEAD"), argsOnly = true, index = 1)
	private static BoundingBox nofill$clampRegion(BoundingBox region, CommandSourceStack source) {
		ServerLevel level = source.getLevel();
		int minY = level.getMinY();
		int maxY = minY + level.getHeight() - 1;
		return new BoundingBox(
				region.minX(), Math.clamp(region.minY(), minY, maxY), region.minZ(),
				region.maxX(), Math.clamp(region.maxY(), minY, maxY), region.maxZ()
		);
	}

	@Inject(method = "fillBlocks", at = @At("RETURN"))
	private static void mensaje(
			CommandSourceStack source, BoundingBox region, BlockInput target, @Coerce Object mode, @Nullable Predicate<BlockInWorld> predicate, boolean strict, CallbackInfoReturnable<Integer> cir
	) {
		FillMessage.send(source, region);
	}
}