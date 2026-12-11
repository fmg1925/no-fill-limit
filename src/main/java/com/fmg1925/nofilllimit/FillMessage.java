package com.fmg1925.nofilllimit;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.*;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class FillMessage {
    private FillMessage() {}

    public static void send(Consumer<Supplier<Component>> feedback, BoundingBox box) {
        int x1 = box.minX(), y1 = box.minY(), z1 = box.minZ();
        int x2 = box.maxX(), y2 = box.maxY(), z2 = box.maxZ();

        int width = x2 - x1 + 1;
        int height = y2 - y1 + 1;
        int depth = z2 - z1 + 1;

        MutableComponent message = Component.literal("Filling from ")
                .withStyle(ChatFormatting.WHITE)
                .append(coords(x1, y1, z1, "Tp to start"))
                .append(Component.literal(" to ").withStyle(ChatFormatting.WHITE))
                .append(coords(x2, y2, z2, "Tp to end"));

        MutableComponent size = Component.literal(
                "Width: %d, Height: %d, Depth: %d".formatted(width, height, depth));

        feedback.accept(() -> message);
        feedback.accept(() -> size);
    }

    private static MutableComponent coords(int x, int y, int z, String hint) {
        return Component.literal("[%d, %d, %d]".formatted(x, y, z))
                .setStyle(Style.EMPTY
                        .withColor(ChatFormatting.GREEN)
                        .withClickEvent(new ClickEvent.SuggestCommand("/tp %d %d %d".formatted(x, y, z)))
                        .withHoverEvent(new HoverEvent.ShowText(Component.literal(hint))));
    }

    public static void send(CommandSourceStack source, BoundingBox region) {
        send(m -> source.sendSuccess(m, true), region);
    }
}