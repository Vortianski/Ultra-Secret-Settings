package xox.labvorty.ultra_secret_settings.neoforge;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import xox.labvorty.ultra_secret_settings.UltraSecretSettingsMod;
import xox.labvorty.ultra_secret_settings.block.ShaderGlassBlock;
import xox.labvorty.ultra_secret_settings.block.entity.ShaderGlassBlockEntity;
import xox.labvorty.ultra_secret_settings.data.network.ConfigureGlassPacket;
import xox.labvorty.ultra_secret_settings.init.UltraSecretSettingsContent;
import xox.labvorty.ultra_secret_settings.item.ShaderWrenchItem;

@Mod(UltraSecretSettingsMod.MOD_ID)
public final class UltraSecretSettingsModNeoForge {
    /**
     * I don't really care enough to add proper classes so everything is registered here, so PLEASE do not tell me anything about it
     */
    public UltraSecretSettingsModNeoForge(IEventBus modBus) {
        final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, UltraSecretSettingsMod.MOD_ID);
        final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, UltraSecretSettingsMod.MOD_ID);
        final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, UltraSecretSettingsMod.MOD_ID);

        UltraSecretSettingsContent.SHADER_GLASS = BLOCKS.register(
                "shader_glass",
                () -> new ShaderGlassBlock(
                        BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).noOcclusion()
                )
        )::get;
        UltraSecretSettingsContent.SHADER_GLASS_ITEM = ITEMS.register(
                "shader_glass",
                () -> new BlockItem(
                        UltraSecretSettingsContent.SHADER_GLASS.get(),
                        new Item.Properties()
                )
        )::get;
        UltraSecretSettingsContent.SHADER_WRENCH = ITEMS.register(
                "shader_wrench",
                () -> new ShaderWrenchItem(
                        new Item.Properties().stacksTo(1)
                )
        )::get;
        UltraSecretSettingsContent.SHADER_GLASS_ENTITY = BLOCK_ENTITIES.register(
                "shader_glass",
                () -> BlockEntityType.Builder.of(
                        ShaderGlassBlockEntity::new,
                        UltraSecretSettingsContent.SHADER_GLASS.get()
                ).build(null)
        );

        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        modBus.addListener(this::registerNetwork);
        modBus.addListener(this::creativeTabs);
    }

    private void registerNetwork(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
                ConfigureGlassPacket.TYPE,
                ConfigureGlassPacket.CODEC,
                (packet, context) -> {
                    context.enqueueWork(
                            () -> {
                                if (context.player() instanceof ServerPlayer player) {
                                    packet.handle(player);
                                }
                            }
                    );
                }
        );
    }

    private void creativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.BUILDING_BLOCKS)) {
            event.accept(UltraSecretSettingsContent.SHADER_GLASS_ITEM.get());
        }

        if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
            event.accept(UltraSecretSettingsContent.SHADER_WRENCH.get());
        }
    }
}
