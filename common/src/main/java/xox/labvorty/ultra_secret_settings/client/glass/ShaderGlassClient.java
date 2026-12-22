package xox.labvorty.ultra_secret_settings.client.glass;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import xox.labvorty.ultra_secret_settings.block.entity.ShaderGlassBlockEntity;
import xox.labvorty.ultra_secret_settings.data.glass.ShaderGlassData;
import xox.labvorty.ultra_secret_settings.data.network.ConfigureGlassPacket;
import xox.labvorty.ultra_secret_settings.gui.ShaderGlassScreen;
import xox.labvorty.ultra_secret_settings.item.ShaderWrenchItem;

import java.util.function.Consumer;

public final class ShaderGlassClient {
    private static Consumer<ConfigureGlassPacket> sender;

    public static void init(Consumer<ConfigureGlassPacket> packetSender) {
        sender = packetSender;
        ShaderWrenchItem.setClientEditor(ShaderGlassClient::open);
    }

    private static void open(BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level != null && minecraft.level.getBlockEntity(pos) instanceof ShaderGlassBlockEntity glass) {
            minecraft.setScreen(new ShaderGlassScreen(pos, glass.getData()));
        }
    }

    public static void apply(BlockPos pos, ShaderGlassData data) {
        sender.accept(new ConfigureGlassPacket(pos, data.save()));
        Minecraft.getInstance().setScreen(null);
    }
}
