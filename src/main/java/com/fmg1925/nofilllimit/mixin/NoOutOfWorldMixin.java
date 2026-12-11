package com.fmg1925.nofilllimit.mixin;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.argument.BlockPosArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.minecraft.command.argument.BlockPosArgumentType.getBlockPos;

@Mixin(BlockPosArgumentType.class)
public class NoOutOfWorldMixin {
    @Inject(method = "getLoadedBlockPos(Lcom/mojang/brigadier/context/CommandContext;Lnet/minecraft/server/world/ServerWorld;Ljava/lang/String;)Lnet/minecraft/util/math/BlockPos;", at = @At("HEAD"), cancellable = true)
    private static void getLoadedBlockPos(CommandContext<ServerCommandSource> context, ServerWorld world, String name, CallbackInfoReturnable<BlockPos> cir) throws CommandSyntaxException {
        cir.setReturnValue(getBlockPos(context, name));
    }

    @Inject(method = "getValidBlockPos", at = @At("HEAD"), cancellable = true)
    private static void bypassWorldCheck(CommandContext<ServerCommandSource> context, String name, CallbackInfoReturnable<BlockPos> cir) {
        cir.setReturnValue(getBlockPos(context, name));
    }
}