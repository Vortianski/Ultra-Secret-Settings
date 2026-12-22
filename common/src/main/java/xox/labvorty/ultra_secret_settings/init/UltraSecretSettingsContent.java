package xox.labvorty.ultra_secret_settings.init;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import xox.labvorty.ultra_secret_settings.block.entity.ShaderGlassBlockEntity;

import java.util.function.Supplier;

public final class UltraSecretSettingsContent {
    public static Supplier<Block> SHADER_GLASS;
    public static Supplier<Item> SHADER_GLASS_ITEM;
    public static Supplier<Item> SHADER_WRENCH;
    public static Supplier<BlockEntityType<ShaderGlassBlockEntity>> SHADER_GLASS_ENTITY;
}
