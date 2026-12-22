package xox.labvorty.ultra_secret_settings.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import xox.labvorty.ultra_secret_settings.client.UltraSecretSettingsClient;
import xox.labvorty.ultra_secret_settings.client.glass.ShaderGlassBlockEntityRenderer;
import xox.labvorty.ultra_secret_settings.client.glass.ShaderGlassClient;
import xox.labvorty.ultra_secret_settings.client.glass.ShaderGlassRenderer;
import xox.labvorty.ultra_secret_settings.init.UltraSecretSettingsContent;

public final class UltraSecretSettingsModFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        UltraSecretSettingsClient.init();
        ShaderGlassClient.init(ClientPlayNetworking::send);
        BlockEntityRenderers.register(UltraSecretSettingsContent.SHADER_GLASS_ENTITY.get(), ShaderGlassBlockEntityRenderer::new);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ShaderGlassRenderer.release());
        KeyBindingHelper.registerKeyBinding(UltraSecretSettingsClient.OPEN_MENU);
        ClientTickEvents.END_CLIENT_TICK.register(UltraSecretSettingsClient::tick);
    }
}
