package com.fmg1925.nofilllimit;

import net.minecraft.text.*;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockBox;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class FillMessage {
    private FillMessage() {}

    public static void send(Consumer<Supplier<Text>> feedback, BlockBox range) {
        int x1 = range.getMinX(), y1 = range.getMinY(), z1 = range.getMinZ();
        int x2 = range.getMaxX(), y2 = range.getMaxY(), z2 = range.getMaxZ();

        int width = x2 - x1 + 1;
        int height = y2 - y1 + 1;
        int depth = z2 - z1 + 1;

        MutableText message = Text.literal("Filling from ")
                .formatted(Formatting.WHITE)
                .append(coords(x1, y1, z1, "Tp to start"))
                .append(Text.literal(" to ").formatted(Formatting.WHITE))
                .append(coords(x2, y2, z2, "Tp to end"));

        MutableText size = Text.literal("Width: %d, Height: %d, Depth: %d".formatted(width, height, depth));

        feedback.accept(() -> message);
        feedback.accept(() -> size);
    }

    private static MutableText coords(int x, int y, int z, String hint) {
        return Text.literal("[%d, %d, %d]".formatted(x, y, z))
                .setStyle(Style.EMPTY
                        .withColor(Formatting.GREEN)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/tp %d %d %d".formatted(x, y, z)))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal(hint))));
    }
}