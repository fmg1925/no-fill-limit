package com.fmg1925.nofilllimit.mixin;

import com.fmg1925.nofilllimit.FillMessage;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.command.FillBiomeCommand;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

@Mixin(FillBiomeCommand.class)
public class FillBiomeCommandMixin {

    @Unique
    private static final String TARGET =
            "fillBiome(Lnet/minecraft/server/world/ServerWorld;" +
                    "Lnet/minecraft/util/math/BlockPos;" +
                    "Lnet/minecraft/util/math/BlockPos;" +
                    "Lnet/minecraft/registry/entry/RegistryEntry;" +
                    "Ljava/util/function/Predicate;" +
                    "Ljava/util/function/Consumer;)" +
                    "Lcom/mojang/datafixers/util/Either;";

    @WrapMethod(method = TARGET)
    private static Either<Integer, CommandSyntaxException> wrapFillBiome(
            ServerWorld world, BlockPos from, BlockPos to,
            RegistryEntry<Biome> biome,
            Predicate<RegistryEntry<Biome>> filter,
            Consumer<Supplier<Text>> feedback,
            Operation<Either<Integer, CommandSyntaxException>> original
    ) {
        BlockPos f = clampY(from, world);
        BlockPos t = clampY(to, world);

        FillMessage.send(feedback, BlockBox.create(quantize(f), quantize(t)));

        return original.call(world, f, t, biome, filter, feedback);
    }

    // Quita el UNLOADED_EXCEPTION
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

    // Clamp de Y (opcional, el de antes)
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
        int maxY = world.getLogicalHeight() - Math.abs(world.getBottomY()) - 1;
        int y = Math.clamp(pos.getY(), world.getBottomY(), maxY);
        return new BlockPos(pos.getX(), y, pos.getZ());
    }

    @Unique
    private static BlockPos quantize(BlockPos p) {
        return new BlockPos(p.getX() & ~3, p.getY() & ~3, p.getZ() & ~3);
    }
}