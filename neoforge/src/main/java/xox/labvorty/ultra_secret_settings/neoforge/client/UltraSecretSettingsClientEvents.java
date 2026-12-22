package xox.labvorty.ultra_secret_settings.neoforge.client;

import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import xox.labvorty.ultra_secret_settings.UltraSecretSettingsMod;
import xox.labvorty.ultra_secret_settings.client.UltraSecretSettingsClient;
import xox.labvorty.ultra_secret_settings.client.glass.ShaderGlassBlockEntityRenderer;
import xox.labvorty.ultra_secret_settings.client.glass.ShaderGlassClient;
import xox.labvorty.ultra_secret_settings.client.glass.ShaderGlassRenderer;
import xox.labvorty.ultra_secret_settings.init.UltraSecretSettingsContent;

@EventBusSubscriber(modid = UltraSecretSettingsMod.MOD_ID, value = Dist.CLIENT)
public final class UltraSecretSettingsClientEvents {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            UltraSecretSettingsClient.init();
            ShaderGlassClient.init(PacketDistributor::sendToServer);
        });
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(UltraSecretSettingsClient.OPEN_MENU);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(UltraSecretSettingsContent.SHADER_GLASS_ENTITY.get(), ShaderGlassBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        ShaderGlassRenderer.release();
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        UltraSecretSettingsClient.tick(Minecraft.getInstance());
    }
}
