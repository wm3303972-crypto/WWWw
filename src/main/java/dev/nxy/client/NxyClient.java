package dev.nxy.client;

import dev.nxy.client.manager.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

/** ClientInitializer: registriert Manager und Events. */
public class NxyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.init();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ConfigManager.applyPending();
            KeybindManager.tick();
            ModuleManager.tick();
            ConfigManager.tick();
        });
        // HudRenderCallback ist in neueren Fabric-API-Versionen als deprecated markiert, funktioniert aber.
        HudRenderCallback.EVENT.register((graphics, delta) ->
                HUDManager.render(graphics, delta.getGameTimeDeltaPartialTick(false)));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save());
    }
}
