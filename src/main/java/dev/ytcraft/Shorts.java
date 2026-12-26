package dev.ytcraft;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.dimaskama.mcef.api.MCEFApi;
import net.dimaskama.mcef.api.MCEFBrowser;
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
        g.guiRenderState.addGuiElement(new BlitRenderState(
                RenderPipelines.GUI_TEXTURED,
                TextureSetup.singleTexture(view, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)),
                new Matrix3x2f(g.pose()), x, y, x + w, y + h,
                0f, 1f, 0f, 1f, 0xFFFFFFFF, g.scissorStack.peek()));
    }
}
