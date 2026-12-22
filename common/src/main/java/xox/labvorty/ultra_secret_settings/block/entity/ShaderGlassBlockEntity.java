package xox.labvorty.ultra_secret_settings.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.ultra_secret_settings.data.glass.ShaderGlassData;
import xox.labvorty.ultra_secret_settings.init.UltraSecretSettingsContent;

public final class ShaderGlassBlockEntity extends BlockEntity {
    private ShaderGlassData data = ShaderGlassData.EMPTY;

    public ShaderGlassBlockEntity(BlockPos pos, BlockState state) {
        super(UltraSecretSettingsContent.SHADER_GLASS_ENTITY.get(), pos, state);
    }

    public ShaderGlassData getData() {
        return data;
    }

    public void setData(ShaderGlassData data) {
        this.data = data;
        setChanged();

        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("ShaderGlass", data.save());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        try {
            data = ShaderGlassData.load(tag.getCompound("ShaderGlass"));
        } catch (IllegalArgumentException exception) {
            data = ShaderGlassData.EMPTY;
        }
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
