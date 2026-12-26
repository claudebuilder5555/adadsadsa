package dev.ytcraft;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.dimaskama.mcef.api.MCEFApi;
import net.dimaskama.mcef.api.MCEFBrowser;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.joml.Matrix3x2f;

/** A tall Shorts window drawn over the game while you keep playing. */
public class Shorts implements ClientModInitializer {
    private static boolean on;
    private static MCEFBrowser browser;

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("ytcraft", "shorts"),
                (g, delta) -> render(g));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(Shorts::stop));
    }

    public static void toggle() {
        if (on) stop();
        else on = true;
    }

    private static void stop() {
        on = false;
        if (browser != null) browser.close();
        browser = null;
    }

    public static boolean arrow(KeyEvent e) {
        if (!on || browser == null) return false;
        if (e.key() != InputConstants.KEY_UP && e.key() != InputConstants.KEY_DOWN) return false;
        browser.onKeyPressed(e);
        browser.onKeyReleased(e);
        return true;
    }

    private static void render(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (!on || mc.player == null || mc.gui.screen() != null) return;

        int h = g.guiHeight() * 65 / 100;
        int w = h * 9 / 16;
        int x = (g.guiWidth() - w) / 2;
        int y = (g.guiHeight() - h) / 2;

        if (browser == null) {
            if (!MCEFApi.initialize().isDone()) {
                g.centeredText(mc.font, Component.literal("Loading browser..."), g.guiWidth() / 2, y, 0xFFFFFFFF);
                return;
            }
            browser = MCEFApi.getInstance().createBrowser("https://www.youtube.com/shorts", false);
            browser.resize(405, 720);
            browser.setFocus(true);
        }
        GpuTextureView view = browser.getTextureView();
        if (view == null) return;
        g.guiRenderState.addGuiElement(new BlitRenderState(
                RenderPipelines.GUI_TEXTURED,
                TextureSetup.singleTexture(view, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)),
                new Matrix3x2f(g.pose()), x, y, x + w, y + h,
                0f, 1f, 0f, 1f, 0xFFFFFFFF, g.scissorStack.peek()));
    }
}
