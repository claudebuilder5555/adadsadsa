package dev.ytcraft;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.dimaskama.mcef.api.MCEFApi;
import net.dimaskama.mcef.api.MCEFBrowser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.network.chat.Component;
import org.cef.browser.CefFrame;
import org.joml.Matrix3x2f;

public class YouTubeScreen extends Screen {
    // Static: the page stays loaded (and keeps playing) after you press Esc.
    private static MCEFBrowser browser;
    private static int lastW, lastH;
    private final long openedAt = System.currentTimeMillis();

    public YouTubeScreen() {
        super(Component.literal("YouTube"));
    }

    @Override
    protected void init() {
        minecraft.onTextInputFocusChange(this, true); // needed for typing on 26.3
        if (browser != null) browser.setFocus(true);
    }

    private void ensureBrowser() {
        if (browser == null) {
            if (!MCEFApi.initialize().isDone()) return; // Chromium still downloading
            browser = MCEFApi.getInstance().createBrowser("https://www.youtube.com", false);
            browser.setFocus(true);
            lastW = lastH = 0;
        }
        Window w = Minecraft.getInstance().getWindow();
        if (w.getWidth() != lastW || w.getHeight() != lastH) {
            lastW = w.getWidth();
            lastH = w.getHeight();
            browser.resize(lastW, lastH);
        }
    }

    private static void pauseVideo() {
        if (browser == null) return;
        CefFrame f = browser.getCefBrowser().getMainFrame();
        if (f != null) f.executeJavaScript("document.querySelectorAll('video').forEach(v=>v.pause())", f.getURL(), 0);
    }

    private static int px(double v) {
        return (int) Math.round(v * Minecraft.getInstance().getWindow().getGuiScale());
    }

    private static MouseButtonEvent scaled(MouseButtonEvent e) {
        return new MouseButtonEvent(px(e.x()), px(e.y()), e.buttonInfo());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        ensureBrowser();
        GpuTextureView view = browser == null ? null : browser.getTextureView();
        if (view == null) {
            g.centeredText(font, Component.literal("Loading browser... (first run can take a few minutes)"),
                    width / 2, height / 2, 0xFFFFFFFF);
            return;
        }
        g.guiRenderState.addGuiElement(new BlitRenderState(
                RenderPipelines.GUI_TEXTURED,
                TextureSetup.singleTexture(view, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)),
                new Matrix3x2f(g.pose()), 0, 0, width, height,
                0f, 1f, 0f, 1f, 0xFFFFFFFF, g.scissorStack.peek()));
        if (browser.getCursorType() != null) g.requestCursor(browser.getCursorType());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        if (browser != null) {
            browser.setFocus(true);
            browser.onMouseClicked(scaled(e), doubled);
        }
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        if (browser != null) browser.onMouseReleased(scaled(e));
        return true;
    }

    @Override
    public void mouseMoved(double x, double y) {
        if (browser != null) browser.onMouseMoved(px(x), px(y));
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (browser != null) browser.onMouseMoved(px(e.x()), px(e.y()));
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (browser != null) browser.onMouseScrolled(px(x), px(y), vertical * 3);
        return true;
    }

    private static CefFrame frame() {
        CefFrame f = browser.getCefBrowser().getFocusedFrame();
        return f != null ? f : browser.getCefBrowser().getMainFrame();
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (e.isEscape()) {
            onClose();
            return true;
        }
        // A third quick L switches to the Shorts overlay.
        if (e.key() == InputConstants.KEY_L && System.currentTimeMillis() - openedAt < 500) {
            pauseVideo();
            onClose();
            Shorts.toggle();
            return true;
        }
        if (browser == null) return true;
        int key = e.key();
        CefFrame f = frame();
        if (e.hasControlDown() && f != null) {
            if (key == InputConstants.KEY_V) { f.paste(); return true; }
            if (key == InputConstants.KEY_C) { f.copy(); return true; }
            if (key == InputConstants.KEY_X) { f.cut(); return true; }
            if (key == InputConstants.KEY_A) { f.selectAll(); return true; }
        }
        // 26.3 sends no character for these, so handle them ourselves.
        if (key == InputConstants.KEY_BACKSPACE && f != null) {
            f.executeJavaScript("document.execCommand('delete')", f.getURL(), 0);
            return true;
        }
        if (key == InputConstants.KEY_RETURN) browser.onCharTyped(new CharacterEvent(13));
        if (key == InputConstants.KEY_TAB) browser.onCharTyped(new CharacterEvent(9));
        browser.onKeyPressed(e);
        return true;
    }

    @Override
    public boolean keyReleased(KeyEvent e) {
        if (browser != null) browser.onKeyReleased(e);
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent e) {
        // Skip the stray "l" from the double-tap that opened the screen.
        if (browser != null && System.currentTimeMillis() - openedAt > 150) browser.onCharTyped(e);
        return true;
    }

    @Override
    public void onClose() {
        minecraft.onTextInputFocusChange(this, false);
        if (browser != null) browser.setFocus(false);
        minecraft.gui.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
