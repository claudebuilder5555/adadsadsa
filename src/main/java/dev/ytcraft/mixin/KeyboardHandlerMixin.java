package dev.ytcraft.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ytcraft.Help;
import dev.ytcraft.HelpScreen;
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

/** L, L = YouTube. Hold L + D = Shorts. Hold L + A = mouse. Hold L + P = pause/play. Hold L + 1 = next Short. */
@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
    @Unique private long ytcraft$lastL;
    @Unique private boolean ytcraft$holdingL;
    @Unique private long ytcraft$lAt;
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void ytcraft$keys(long window, int action, KeyEvent event, CallbackInfo ci) {
        int key = event.key();
        Minecraft mc = Minecraft.getInstance();
        Screen current = mc.gui.screen();
        boolean inYouTube = current instanceof YouTubeScreen;
        boolean inGame = current == null || current instanceof AdvancementsScreen || current instanceof MoveScreen
                || current instanceof HelpScreen;

        if (action != InputConstants.PRESS && action != InputConstants.REPEAT) {
            if (key == InputConstants.KEY_L) ytcraft$holdingL = false;
            return;
        }
        if (action != InputConstants.PRESS || mc.player == null || (!inGame && !inYouTube)) return;

        if (ytcraft$holdingL && !inYouTube && key == InputConstants.KEY_H) {
            Help.visible = !Help.visible;
            if (current instanceof AdvancementsScreen) mc.gui.setScreen(null);
            ci.cancel();
            return;
        }
        if (ytcraft$holdingL && key == InputConstants.KEY_P) {
            if (inYouTube) {
                YouTubeScreen.togglePlay();
                return;
            }
            Media.toggle(Shorts.browser);
            if (current instanceof AdvancementsScreen) mc.gui.setScreen(null);
            ci.cancel();
            return;
        }
        if (ytcraft$holdingL && !inYouTube && key == InputConstants.KEY_H) {
            mc.gui.setScreen(current instanceof HelpScreen ? null : new HelpScreen());
            ci.cancel();
            return;
        }
        if (ytcraft$holdingL && !inYouTube && key == InputConstants.KEY_D) {
            Shorts.toggle();
            mc.gui.setScreen(null);
            ci.cancel();
            return;
        }
        if (ytcraft$holdingL && !inYouTube && key == InputConstants.KEY_A) {
            if (current instanceof MoveScreen) mc.gui.setScreen(null);
            else if (Shorts.visible) mc.gui.setScreen(new MoveScreen());
            else mc.gui.setScreen(null);
            ci.cancel();
            return;
        }
        // Numbers work with L held, or tapped within 1.5 seconds after L.
        boolean afterL = ytcraft$holdingL || System.currentTimeMillis() - ytcraft$lAt < 1500;
        if (afterL && !inYouTube && Shorts.visible && ytcraft$shortsKey(key)) {
            if (current instanceof AdvancementsScreen) mc.gui.setScreen(null);
            ci.cancel();
            return;
        }
        if (key != InputConstants.KEY_L) return;
        ytcraft$holdingL = true;
        ytcraft$lAt = System.currentTimeMillis();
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

    /** L + 1 next, L + 2 comments, L + 3 like or unlike, L + 4 dislike. */
    @Unique
    private boolean ytcraft$shortsKey(int key) {
        if (key == InputConstants.KEY_1) Shorts.next();
        else if (key == InputConstants.KEY_2) Shorts.comments();
        else if (key == InputConstants.KEY_3) Shorts.like();
        else if (key == InputConstants.KEY_4) Shorts.dislike();
        else return false;
        return true;
    }
}
