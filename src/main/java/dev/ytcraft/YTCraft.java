package dev.ytcraft;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

public class YTCraft implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("ytcraft", "shorts"),
                (graphics, delta) -> {
                    Shorts.draw(graphics);
                    Help.draw(graphics);
                });
        // Leaving a world or server closes both browsers, so nothing keeps playing.
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            YouTubeScreen.shutdown();
            if (Shorts.visible) Shorts.toggle();
        }));
    }
}
