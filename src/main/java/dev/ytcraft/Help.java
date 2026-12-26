package dev.ytcraft;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/** The L + H list of keys. */
public final class Help {
    public static boolean visible;

    private static final String[] LINES = {
            "YTCraft keys",
            "L, L : open YouTube",
            "L + D : Shorts on/off",
            "L + A : mouse on/off for Shorts",
            "L + P : pause/play",
            "L + 1 : next Short",
            "L + 2 : comments",
            "L + 3 : like/unlike",
            "L + 4 : dislike",
            "L + H : show/hide this list",
            "In YouTube: Esc pause and close, Ctrl+V paste",
    };

    public static void draw(GuiGraphicsExtractor g) {
        if (!visible) return;
        int cx = g.guiWidth() / 2;
        int top = g.guiHeight() / 2 - LINES.length * 6;
        g.fill(cx - 125, top - 6, cx + 125, top + LINES.length * 12 + 4, 0xD0000000);
        for (int i = 0; i < LINES.length; i++) {
            g.centeredText(Minecraft.getInstance().font, Component.literal(LINES[i]), cx, top + i * 12,
                    i == 0 ? 0xFFFFFF55 : 0xFFFFFFFF);
        }
    }
}
