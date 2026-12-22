package xox.labvorty.ultra_secret_settings.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import xox.labvorty.ultra_secret_settings.UltraSecretSettingsMod;
import xox.labvorty.ultra_secret_settings.block.ShaderGlassBlock;
import xox.labvorty.ultra_secret_settings.block.entity.ShaderGlassBlockEntity;
import xox.labvorty.ultra_secret_settings.data.network.ConfigureGlassPacket;
import xox.labvorty.ultra_secret_settings.init.UltraSecretSettingsContent;
import xox.labvorty.ultra_secret_settings.item.ShaderWrenchItem;

/**
 * I don't really care enough to add proper classes so everything is registered here, so PLEASE do not tell me anything about it
 */
public final class UltraSecretSettingsModFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Block glass = Registry.register(
                BuiltInRegistries.BLOCK,
                id("shader_glass"),
                new ShaderGlassBlock(
                        BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).noOcclusion()
                )
        );
        UltraSecretSettingsContent.SHADER_GLASS = () -> glass;
        Item glassItem = Registry.register(
                BuiltInRegistries.ITEM,
                id("shader_glass"),
                new BlockItem(
                        glass,
                        new Item.Properties()
                )
        );
        UltraSecretSettingsContent.SHADER_GLASS_ITEM = () -> glassItem;
        Item wrench = Registry.register(
                BuiltInRegistries.ITEM,
                id("shader_wrench"),
                new ShaderWrenchItem(
                        new Item.Properties().stacksTo(1)
                )
        );
        UltraSecretSettingsContent.SHADER_WRENCH = () -> wrench;
        BlockEntityType<ShaderGlassBlockEntity> entity = Registry.register(
                BuiltInRegistries.BLOCK_ENTITY_TYPE,
                id("shader_glass"),
                BlockEntityType.Builder.of(
                        ShaderGlassBlockEntity::new,
                        glass
                ).build()
        );
        UltraSecretSettingsContent.SHADER_GLASS_ENTITY = () -> entity;

        ItemGroupEvents
                .modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS)
                .register(entries -> entries.accept(glassItem));
        ItemGroupEvents
                .modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.accept(wrench));

        PayloadTypeRegistry.playC2S().register(
                ConfigureGlassPacket.TYPE,
                ConfigureGlassPacket.CODEC
        );
        ServerPlayNetworking.registerGlobalReceiver(
                ConfigureGlassPacket.TYPE,
                (packet, context) -> {
                    context.server().execute(
                            () -> packet.handle(context.player())
                    );
                }
        );
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(UltraSecretSettingsMod.MOD_ID, path);
    }
}
