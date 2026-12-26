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
import net.minecraft.network.chat.Component;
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
        drawRounded(g, view, w, h);
        if (System.currentTimeMillis() < statusUntil) {
            g.centeredText(Minecraft.getInstance().font, Component.literal(status), x + w / 2, y + 4, 0xFFFFFF55);
        }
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

    private static String status = "";
    private static long statusUntil;

    private static void show(String text) {
        status = text;
        statusUntil = System.currentTimeMillis() + 1500;
    }

    /** Clicks the matching button nearest the middle of the page; matches by element or by its label. */
    private static void click(String selector, String label) {
        run("(()=>{const mid=innerHeight/2;const vis=e=>e.getBoundingClientRect().height>0;"
                + "const d=e=>{const r=e.getBoundingClientRect();return Math.abs(r.top+r.height/2-mid);};"
                + "let l=[...document.querySelectorAll('" + selector + "')].filter(vis);"
                + "if(!l.length)l=[...document.querySelectorAll('button')].filter(e=>vis(e)&&/" + label
                + "/i.test(e.getAttribute('aria-label')||''));"
                + "l.sort((a,c)=>d(a)-d(c));if(l[0])l[0].click();})()");
    }

    public static void next() {
        show("Next");
        run("(()=>{const b=document.querySelector('#navigation-button-down button,"
                + "button[aria-label=\\'Next video\\']');if(b){b.click();return;}"
                + "document.body.dispatchEvent(new KeyboardEvent('keydown',"
                + "{key:'ArrowDown',code:'ArrowDown',keyCode:40,which:40,bubbles:true}));})()");
    }

    public static void comments() {
        if (browser == null) return;
        boolean open = browserW == NARROW_W;
        browserW = open ? WIDE_W : NARROW_W;
        browser.resize(browserW, BROWSER_H);
        show(open ? "Comments" : "Comments closed");
        if (open) click("#comments-button button", "comment");
        else click("ytd-engagement-panel-section-list-renderer #visibility-button button", "^close");
    }

    public static void like() {
        show("Like");
        click("like-button-view-model button", "^like");
    }

    public static void dislike() {
        show("Dislike");
        click("dislike-button-view-model button", "^dislike");
    }
}
