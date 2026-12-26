package dev.ytcraft.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ytcraft.Shorts;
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

/** L, L = YouTube. Hold L + D three times = Shorts. Hold L + A = move Shorts. */
@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
    @Unique private long ytcraft$lastL;
    @Unique private boolean ytcraft$holdingL;
    @Unique private int ytcraft$dCount;

    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void ytcraft$doubleL(long window, int action, KeyEvent event, CallbackInfo ci) {
        int key = event.key();
        if (key == InputConstants.KEY_L && action != InputConstants.PRESS && action != InputConstants.REPEAT) {
            ytcraft$holdingL = false;
        }
        if (action != InputConstants.PRESS) return;
        Minecraft mc = Minecraft.getInstance();
        Screen current = mc.gui.screen();
        if (mc.player == null || (current != null && !(current instanceof AdvancementsScreen))) return;

        if (ytcraft$holdingL && key == InputConstants.KEY_D) {
            if (++ytcraft$dCount >= 3) {
                ytcraft$dCount = 0;
                Shorts.toggle();
                mc.gui.setScreen(null);
            }
            ci.cancel();
            return;
        }
        if (ytcraft$holdingL && key == InputConstants.KEY_A) {
            if (Shorts.visible) mc.gui.setScreen(new MoveScreen());
            ci.cancel();
            return;
        }
        if (key != InputConstants.KEY_L) return;
        ytcraft$holdingL = true;
        ytcraft$dCount = 0;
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
