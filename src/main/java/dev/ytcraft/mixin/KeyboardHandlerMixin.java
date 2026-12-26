package dev.ytcraft.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ytcraft.Media;
import dev.ytcraft.MoveScreen;
import dev.ytcraft.Shorts;
import dev.ytcraft.YouTubeScreen;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** L, L = YouTube. Hold L + D three times = Shorts. Hold L + A = mouse. Hold L + A, then D = pause. */
@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
    @Unique private long ytcraft$lastL;
    @Unique private boolean ytcraft$holdingL;
    @Unique private boolean ytcraft$holdingA; // an L + A press that has not been released yet
    @Unique private boolean ytcraft$paused;
    @Unique private int ytcraft$dCount;

    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void ytcraft$keys(long window, int action, KeyEvent event, CallbackInfo ci) {
        int key = event.key();
        Minecraft mc = Minecraft.getInstance();
        Screen current = mc.gui.screen();
        boolean inYouTube = current instanceof YouTubeScreen;
        boolean inGame = current == null || current instanceof AdvancementsScreen || current instanceof MoveScreen;

        if (action != InputConstants.PRESS && action != InputConstants.REPEAT) {
            if (key == InputConstants.KEY_L) ytcraft$holdingL = false;
            if (key == InputConstants.KEY_A && ytcraft$holdingA) {
                ytcraft$holdingA = false;
                // The mouse switches on release, so that L + A + D can mean pause instead.
                if (!ytcraft$paused && inGame) {
                    if (current instanceof MoveScreen) mc.gui.setScreen(null);
                    else if (Shorts.visible) mc.gui.setScreen(new MoveScreen());
                }
            }
            return;
        }
        if (action != InputConstants.PRESS || mc.player == null || (!inGame && !inYouTube)) return;

        if (ytcraft$holdingL && key == InputConstants.KEY_A) {
            ytcraft$holdingA = true;
            ytcraft$paused = false;
            ci.cancel();
            return;
        }
        if (ytcraft$holdingL && key == InputConstants.KEY_D) {
            if (ytcraft$holdingA) {
                ytcraft$paused = true;
                if (inYouTube) YouTubeScreen.togglePlay();
                else Media.toggle(Shorts.browser);
            } else if (!inYouTube && ++ytcraft$dCount >= 3) {
                ytcraft$dCount = 0;
                Shorts.toggle();
                mc.gui.setScreen(null);
                ci.cancel();
                return;
            }
            if (current instanceof AdvancementsScreen) mc.gui.setScreen(null);
            if (!inYouTube || ytcraft$holdingA) ci.cancel();
            return;
        }
        if (key != InputConstants.KEY_L) return;
        ytcraft$holdingL = true;
        ytcraft$dCount = 0;
        if (inYouTube) return; // typing
        if (current instanceof MoveScreen) {
            ci.cancel();
            return;
        }
        long now = System.currentTimeMillis();
        if (now - ytcraft$lastL < 400) {
            ytcraft$lastL = 0;
            mc.gui.setScreen(new YouTubeScreen());
            ci.cancel();
        } else {
            ytcraft$lastL = now;
        }
    }
}
