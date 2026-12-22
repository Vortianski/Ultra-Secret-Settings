package xox.labvorty.ultra_secret_settings.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import org.jetbrains.annotations.NotNull;
import xox.labvorty.ultra_secret_settings.block.entity.ShaderGlassBlockEntity;

import java.util.List;
import java.util.function.Consumer;

public final class ShaderWrenchItem extends Item {
    private static Consumer<BlockPos> clientEditor = pos -> {};

    public ShaderWrenchItem(Properties properties) {
        super(properties);
    }

    public static void setClientEditor(Consumer<BlockPos> editor) {
        clientEditor = editor;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.ultra_secret_settings.shader_wrench").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof ShaderGlassBlockEntity)) {
            return InteractionResult.PASS;
        }

        if (context.getLevel().isClientSide) {
            clientEditor.accept(context.getClickedPos());
        }

        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }
}
