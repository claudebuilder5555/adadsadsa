package dev.ytcraft;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Gives you a mouse: drag the panel to move it, click to use it, scroll for the next short. */
public class MoveScreen extends Screen {
    private double grabX, grabY;
    private boolean holding, dragged;

    public MoveScreen() {
        super(Component.literal("Move Shorts"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        Shorts.draw(g); // the HUD copy sits behind the screen blur, so draw it again on top
        Help.draw(g);
        g.centeredText(font, Component.literal("Drag to move. Click to use. Scroll for next. Hold L + A to finish."),
                width / 2, 6, 0xFFFFFFFF);
    }

    private boolean inside(double mx, double my) {
        return mx >= Shorts.x && my >= Shorts.y
                && mx < Shorts.x + Shorts.width(height) && my < Shorts.y + Shorts.height(height);
    }

    private int bx(double mx) {
        return (int) ((mx - Shorts.x) * Shorts.browserW / Shorts.width(height));
    }

    private int by(double my) {
        return (int) ((my - Shorts.y) * Shorts.BROWSER_H / Shorts.height(height));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        holding = inside(e.x(), e.y());
        dragged = false;
        grabX = e.x() - Shorts.x;
        grabY = e.y() - Shorts.y;
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (holding && (dragged || Math.abs(e.x() - grabX - Shorts.x) > 2 || Math.abs(e.y() - grabY - Shorts.y) > 2)) {
            dragged = true;
            Shorts.x = (int) (e.x() - grabX);
            Shorts.y = (int) (e.y() - grabY);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        if (holding && !dragged && Shorts.browser != null) {
            MouseButtonEvent page = new MouseButtonEvent(bx(e.x()), by(e.y()), e.buttonInfo());
            Shorts.browser.setFocus(true);
            Shorts.browser.onMouseClicked(page, false);
            Shorts.browser.onMouseReleased(page);
        }
        holding = false;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (inside(mx, my) && Shorts.browser != null) Shorts.browser.onMouseScrolled(bx(mx), by(my), vertical * 3);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (e.isEscape()) return true; // only L + A puts the mouse away
        if (Shorts.browser != null) Shorts.browser.onKeyPressed(e);
        return true;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(null);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
