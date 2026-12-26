package dev.ytcraft.mixin;

import com.mojang.blaze3d.platform.InputConstants;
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

/** Double-tap L opens YouTube. The first tap may open Advancements, so that screen counts too. */
@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
    @Unique private long ytcraft$lastL;

    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void ytcraft$doubleL(long window, int action, KeyEvent event, CallbackInfo ci) {
        if (action != InputConstants.PRESS) return;
        // Arrow up/down changes the Short while you play.
        if (Minecraft.getInstance().gui.screen() == null && Shorts.arrow(event)) {
            ci.cancel();
            return;
        }
        if (event.key() != InputConstants.KEY_L) return;
        Minecraft mc = Minecraft.getInstance();
        Screen current = mc.gui.screen();
        if (mc.player == null || (current != null && !(current instanceof AdvancementsScreen))) return;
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
