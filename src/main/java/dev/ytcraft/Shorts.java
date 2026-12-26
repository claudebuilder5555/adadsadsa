package dev.ytcraft;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.dimaskama.mcef.api.MCEFApi;
import net.dimaskama.mcef.api.MCEFBrowser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import org.joml.Matrix3x2f;

/** Floating Shorts panel that stays on screen while you play. */
public final class Shorts {
    public static final int BROWSER_W = 405, BROWSER_H = 720;
    public static boolean visible;
    public static MCEFBrowser browser;
    public static int x = 10, y = 10;

    public static int height(int screenHeight) {
        return screenHeight * 3 / 5;
    }

    public static int width(int screenHeight) {
        return height(screenHeight) * BROWSER_W / BROWSER_H;
    }

    public static void toggle() {
        visible = !visible;
        if (!visible && browser != null) {
            browser.close(); // stops the sound too
            browser = null;
        }
    }

    public static void draw(GuiGraphicsExtractor g) {
        if (!visible) return;
        if (browser == null) {
            if (!MCEFApi.initialize().isDone()) return;
            browser = MCEFApi.getInstance().createBrowser("https://www.youtube.com/shorts", false);
            browser.resize(BROWSER_W, BROWSER_H);
        }
        GpuTextureView view = browser.getTextureView();
        if (view == null) return;
        int w = width(g.guiHeight()), h = height(g.guiHeight());
        x = Math.max(0, Math.min(x, g.guiWidth() - w));
        y = Math.max(0, Math.min(y, g.guiHeight() - h));
        // Draw in real screen pixels so the curve stays smooth at any GUI scale.
        int scale = (int) Minecraft.getInstance().getWindow().getGuiScale();
        int pw = w * scale, ph = h * scale;
        int r = pw / 12; // corner radius
        TextureSetup texture = TextureSetup.singleTexture(view,
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
        Matrix3x2f pose = new Matrix3x2f(g.pose()).scale(1f / scale);
        for (int row = 0; row < r; row++) {
            double dy = r - row - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            strip(g, texture, pose, scale, pw, ph, inset, row, row + 1);
            strip(g, texture, pose, scale, pw, ph, inset, ph - row - 1, ph - row);
        }
        strip(g, texture, pose, scale, pw, ph, 0, r, ph - r);
    }

    private static void strip(GuiGraphicsExtractor g, TextureSetup texture, Matrix3x2f pose, int scale,
                              int pw, int ph, int inset, int top, int bottom) {
        g.guiRenderState.addGuiElement(new BlitRenderState(
                RenderPipelines.GUI_TEXTURED, texture, pose,
                x * scale + inset, y * scale + top, x * scale + pw - inset, y * scale + bottom,
                (float) inset / pw, (float) (pw - inset) / pw, (float) top / ph, (float) bottom / ph,
                0xFFFFFFFF, g.scissorStack.peek()));
    }

    /** Same as one notch of the mouse wheel over the middle of the video. */
    public static void next() {
        if (visible && browser != null) browser.onMouseScrolled(BROWSER_W / 2, BROWSER_H / 2, -3);
    }
}
