package com.fmg1925.nofilllimit.mixin;

import com.fmg1925.nofilllimit.FillMessage;
import net.minecraft.block.pattern.CachedBlockPosition;
import net.minecraft.command.argument.BlockStateArgument;
import net.minecraft.server.command.FillCommand;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.rule.GameRule;
import net.minecraft.world.rule.GameRules;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(FillCommand.class)
public class NoFillLimitMixin {
	@Redirect(
			method = "execute",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/rule/GameRules;getValue(Lnet/minecraft/world/rule/GameRule;)Ljava/lang/Object;"
			)
	)
	private static Object noFillLimit(GameRules ignore, GameRule rule) {
		 return Integer.MAX_VALUE;
	 }

	@ModifyVariable(method = "execute", at = @At("HEAD"), argsOnly = true)
	private static BlockBox modifyCoords(BlockBox range, ServerCommandSource source) {
		int minBuildY = source.getWorld().getBottomY();
		int maxBuildY = source.getWorld().getLogicalHeight() - Math.abs(source.getWorld().getBottomY()) - 1;

		int x1 = range.getMinX();
		int x2 = range.getMaxX();
		int y1 = Math.max(minBuildY, range.getMinY());
		int y2 = Math.min(maxBuildY, range.getMaxY());
		int z1 = range.getMinZ();
		int z2 = range.getMaxZ();
		range = null;

		return new BlockBox(x1, y1, z1, x2, y2, z2);
	}

	@Inject(method = "execute", at = @At("HEAD"))
	private static void mensaje(
			ServerCommandSource source,
			BlockBox range,
			BlockStateArgument block,
			@Coerce Object mode,
			@Nullable Predicate<CachedBlockPosition> filter,
			boolean strict,
			CallbackInfoReturnable<Integer> cir
	) {
		FillMessage.send(s -> source.sendFeedback(s, true), range);
	}
}