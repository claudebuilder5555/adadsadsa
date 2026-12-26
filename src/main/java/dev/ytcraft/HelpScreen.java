package dev.ytcraft;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** L + H: every control in one place. */
public class HelpScreen extends Screen {
    private static final String[] LINES = {
            "#YouTube",
            "L, L  -  open",
            "L + P  -  pause / play",
            "Ctrl+V / C / A  -  paste, copy, select all",
            "Enter  -  search",
            "Esc  -  pause and close",
            "#Shorts",
            "L + D  -  show / hide",
            "L + A  -  mouse on / off (drag to move)",
            "L + 1  -  next Short",
            "L + 2  -  comments",
            "L + 3  -  like / unlike",
            "L + 4  -  dislike",
            "L + P  -  pause / play",
            "#Menu",
            "L + H or Esc  -  close this"
    };

    public HelpScreen() {
        super(Component.literal("YTCraft keys"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int step = Math.min(12, height / (LINES.length + 2));
        int top = (height - step * LINES.length) / 2;
        g.fill(width / 2 - 130, top - 8, width / 2 + 130, top + step * LINES.length + 6, 0xD0000000);
        for (int i = 0; i < LINES.length; i++) {
            boolean title = LINES[i].startsWith("#");
            g.centeredText(font, Component.literal(title ? LINES[i].substring(1) : LINES[i]),
                    width / 2, top + i * step, title ? 0xFFFF5555 : 0xFFFFFFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
