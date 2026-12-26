package dev.ytcraft;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.dimaskama.mcef.api.MCEFApi;
import net.dimaskama.mcef.api.MCEFBrowser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import org.cef.browser.CefFrame;
import org.joml.Matrix3x2f;

/** Floating Shorts panel that stays on screen while you play. */
public final class Shorts {
    public static final int NARROW_W = 405, WIDE_W = 900, BROWSER_H = 720;
    public static int browserW = NARROW_W; // wider while comments are open
    public static boolean visible;
    public static MCEFBrowser browser;
    public static int x = 10, y = 10;

    public static int height(int screenHeight) {
        return screenHeight * 3 / 5;
    }

    public static int width(int screenHeight) {
        return height(screenHeight) * browserW / BROWSER_H;
    }

    public static void toggle() {
        visible = !visible;
        browserW = NARROW_W;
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
            browser.resize(browserW, BROWSER_H);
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
        drawRounded(g, view, w, h);
    }

    /** Draws in real screen pixels, trimming each row near the top and bottom to round the corners. */
    private static void drawRounded(GuiGraphicsExtractor g, GpuTextureView view, int w, int h) {
        int scale = (int) Minecraft.getInstance().getWindow().getGuiScale();
        int pw = w * scale, ph = h * scale, r = Math.min(pw, ph) / 14;
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(1f / scale, 1f / scale);
        for (int row = 0; row < r; row++) {
            double dy = r - row - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            strip(g, view, inset, row, pw - inset, row + 1, pw, ph);
            strip(g, view, inset, ph - row - 1, pw - inset, ph - row, pw, ph);
        }
        strip(g, view, 0, r, pw, ph - r, pw, ph);
        g.pose().popMatrix();
    }

    private static void strip(GuiGraphicsExtractor g, GpuTextureView view,
                              int x0, int y0, int x1, int y1, int pw, int ph) {
        g.guiRenderState.addGuiElement(new BlitRenderState(
                RenderPipelines.GUI_TEXTURED,
                TextureSetup.singleTexture(view, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)),
                new Matrix3x2f(g.pose()), x0, y0, x1, y1,
                (float) x0 / pw, (float) x1 / pw, (float) y0 / ph, (float) y1 / ph,
                0xFFFFFFFF, g.scissorStack.peek()));
    }

    private static void run(String js) {
        if (browser == null) return;
        CefFrame f = browser.getCefBrowser().getMainFrame();
        if (f != null) f.executeJavaScript(js, f.getURL(), 0);
    }

    /** Clicks the matching button belonging to the Short in the middle of the page. */
    private static void click(String selector) {
        run("(()=>{const mid=innerHeight/2;const d=e=>{const r=e.getBoundingClientRect();"
                + "return r.height?Math.abs(r.top+r.height/2-mid):1e9;};"
                + "const b=[...document.querySelectorAll('" + selector + "')].sort((a,c)=>d(a)-d(c))[0];"
                + "if(b)b.click();})()");
    }

    public static void next() {
        run("(()=>{const b=document.querySelector('#navigation-button-down button');if(b){b.click();return;}"
                + "const c=document.querySelector('#shorts-container');"
                + "if(c)c.scrollBy({top:c.clientHeight,behavior:'smooth'});})()");
    }

    public static void comments() {
        if (browser == null) return;
        boolean open = browserW == NARROW_W;
        browserW = open ? WIDE_W : NARROW_W;
        browser.resize(browserW, BROWSER_H);
        if (open) click("#comments-button button");
        else click("ytd-engagement-panel-section-list-renderer #visibility-button button");
    }

    public static void like() {
        click("like-button-view-model button");
    }

    public static void dislike() {
        click("dislike-button-view-model button");
    }
}
