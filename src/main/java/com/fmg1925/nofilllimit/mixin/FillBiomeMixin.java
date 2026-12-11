package com.fmg1925.nofilllimit.mixin;

import com.fmg1925.nofilllimit.FillMessage;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.command.FillBiomeCommand;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.rule.GameRule;
import net.minecraft.world.rule.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

@Mixin(FillBiomeCommand.class)
public class FillBiomeMixin {
    @Redirect(
            method = "fillBiome*",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/rule/GameRules;getValue(Lnet/minecraft/world/rule/GameRule;)Ljava/lang/Object;"
            )
    )
    private static Object noFillLimit(GameRules ignore, GameRule rule) {
        return Integer.MAX_VALUE;
    }

    @ModifyArg(
            method = TARGET,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/world/ServerWorld;getChunk(IILnet/minecraft/world/chunk/ChunkStatus;Z)Lnet/minecraft/world/chunk/Chunk;"
            ),
            index = 3
    )
    private static boolean forceLoadChunks(boolean create) {
        return true;
    }

    @Unique
    private static final String TARGET =
            "fillBiome(Lnet/minecraft/server/world/ServerWorld;" +
                    "Lnet/minecraft/util/math/BlockPos;" +
                    "Lnet/minecraft/util/math/BlockPos;" +
                    "Lnet/minecraft/registry/entry/RegistryEntry;" +
                    "Ljava/util/function/Predicate;" +
                    "Ljava/util/function/Consumer;)" +
                    "Lcom/mojang/datafixers/util/Either;";

    @ModifyVariable(method = TARGET, at = @At("HEAD"), argsOnly = true, index = 1)
    private static BlockPos modifyFrom(BlockPos from, ServerWorld world) {
        return clampY(from, world);
    }

    @ModifyVariable(method = TARGET, at = @At("HEAD"), argsOnly = true, index = 2)
    private static BlockPos modifyTo(BlockPos to, ServerWorld world) {
        return clampY(to, world);
    }

    @Unique
    private static BlockPos clampY(BlockPos pos, ServerWorld world) {
        int minY = world.getBottomY();
        int maxY = world.getLogicalHeight() - Math.abs(minY) - 1;
        return new BlockPos(pos.getX(), Math.clamp(maxY, minY, pos.getY()), pos.getZ());
    }

    @Inject(
            method = "fillBiome(Lnet/minecraft/server/world/ServerWorld;" +
                    "Lnet/minecraft/util/math/BlockPos;" +
                    "Lnet/minecraft/util/math/BlockPos;" +
                    "Lnet/minecraft/registry/entry/RegistryEntry;" +
                    "Ljava/util/function/Predicate;" +
                    "Ljava/util/function/Consumer;)" +
                    "Lcom/mojang/datafixers/util/Either;",
            at = @At("HEAD")
    )
    private static void mensaje(
            ServerWorld world,
            BlockPos from,
            BlockPos to,
            RegistryEntry<Biome> biome,
            Predicate<RegistryEntry<Biome>> filter,
            Consumer<Supplier<Text>> feedbackConsumer,
            CallbackInfoReturnable<Either<Integer, CommandSyntaxException>> cir
    ) {
        BlockBox box = BlockBox.create(quantize(from), quantize(to));
        FillMessage.send(feedbackConsumer, box);
    }

    @Unique
    private static BlockPos quantize(BlockPos p) {
        return new BlockPos(p.getX() & ~3, p.getY() & ~3, p.getZ() & ~3);
    }
}