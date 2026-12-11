package com.fmg1925.nofilllimit.mixin;

import com.fmg1925.nofilllimit.FillMessage;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

@Mixin(FillBiomeCommand.class)
public class FillBiomeCommandMixin {

    @Unique
    private static final String TARGET =
            "fill(Lnet/minecraft/server/level/ServerLevel;" +
                    "Lnet/minecraft/core/BlockPos;" +
                    "Lnet/minecraft/core/BlockPos;" +
                    "Lnet/minecraft/core/Holder;" +
                    "Ljava/util/function/Predicate;" +
                    "Ljava/util/function/Consumer;)" +
                    "Lcom/mojang/datafixers/util/Either;";

    // Clamp de Y + mensaje, con los mismos valores para ambos
    @WrapMethod(method = TARGET)
    private static Either<Integer, CommandSyntaxException> nofill$wrapFill(
            ServerLevel level, BlockPos rawFrom, BlockPos rawTo,
            Holder<Biome> biome,
            Predicate<Holder<Biome>> filter,
            Consumer<Supplier<Component>> feedback,
            Operation<Either<Integer, CommandSyntaxException>> original
    ) {
        BlockPos from = nofill$clampY(rawFrom, level);
        BlockPos to = nofill$clampY(rawTo, level);

        FillMessage.send(feedback,
                BoundingBox.fromCorners(nofill$quantize(from), nofill$quantize(to)));

        return original.call(level, from, to, biome, filter, feedback);
    }

    // Quita ERROR_NOT_LOADED: carga/genera el chunk en vez de devolver null
    @ModifyArg(
            method = TARGET,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;getChunk(IILnet/minecraft/world/level/chunk/status/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;"
            ),
            index = 3
    )
    private static boolean nofill$forceLoad(boolean loadOrGenerate) {
        return true;
    }

    @Unique
    private static BlockPos nofill$clampY(BlockPos pos, ServerLevel level) {
        int minY = level.getMinY();
        int maxY = minY + level.getHeight() - 1;
        return new BlockPos(pos.getX(), Math.clamp(pos.getY(), minY, maxY), pos.getZ());
    }

    @Unique
    private static BlockPos nofill$quantize(BlockPos p) {
        return new BlockPos(p.getX() & ~3, p.getY() & ~3, p.getZ() & ~3);
    }

    @ModifyExpressionValue(method = TARGET, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
    private static Object nofill$bypassLimit(Object original) {
        return Integer.MAX_VALUE;
    }
}