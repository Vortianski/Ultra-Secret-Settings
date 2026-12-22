package xox.labvorty.ultra_secret_settings.data.network;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import xox.labvorty.ultra_secret_settings.UltraSecretSettingsMod;
import xox.labvorty.ultra_secret_settings.block.entity.ShaderGlassBlockEntity;
import xox.labvorty.ultra_secret_settings.data.glass.ShaderGlassData;
import xox.labvorty.ultra_secret_settings.init.UltraSecretSettingsContent;

public record ConfigureGlassPacket(BlockPos pos, CompoundTag data) implements CustomPacketPayload {
    public static final Type<ConfigureGlassPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(UltraSecretSettingsMod.MOD_ID, "configure_glass"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ConfigureGlassPacket> CODEC = StreamCodec.of(
            (buffer, packet) -> {
                buffer.writeBlockPos(packet.pos);
                buffer.writeNbt(packet.data);
            },
            buffer -> new ConfigureGlassPacket(buffer.readBlockPos(), buffer.readNbt())
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(ServerPlayer player) {
        if (player.isSpectator() || !player.getAbilities().mayBuild || !player.canInteractWithBlock(pos, 0.5)
                || !player.level().hasChunkAt(pos)
                || !player.level().mayInteract(player, pos)
                || (!player.getMainHandItem().is(UltraSecretSettingsContent.SHADER_WRENCH.get())
                && !player.getOffhandItem().is(UltraSecretSettingsContent.SHADER_WRENCH.get()))
                || !(player.level().getBlockEntity(pos) instanceof ShaderGlassBlockEntity glass)) {
            return;
        }

        try {
            glass.setData(ShaderGlassData.load(data));
        } catch (IllegalArgumentException exception) {

        }
    }
}
