package xox.labvorty.ultra_secret_settings.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import xox.labvorty.ultra_secret_settings.client.glass.ShaderGlassClient;
import xox.labvorty.ultra_secret_settings.data.glass.ShaderGlassData;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderDefinition;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderRegistry;

import java.util.List;

public final class ShaderGlassScreen extends ShaderMenuScreen {
    private final BlockPos pos;
    private final ShaderGlassData original;
    private List<ShaderDefinition> definitions = List.of();

    public ShaderGlassScreen(BlockPos pos, ShaderGlassData original) {
        super(Component.literal("Shader Glass"), null);
        this.pos = pos.immutable();
        this.original = original;
    }

    @Override
    protected void init() {
        layout(56, ROW_HEIGHT);
        definitions = ShaderRegistry.getShaders();
        clampPage(definitions.size());

        button("Clear Effect", listX, 31, 90, () -> ShaderGlassClient.apply(pos, ShaderGlassData.EMPTY))
                .active = original.shader() != null;

        if (original.shader() != null) {
            ShaderRegistry.get(original.shader()).ifPresent(definition -> {
                Button current = button("Configure Current", listX + listWidth - 116, 31, 116, () -> minecraft.setScreen(new ShaderGlassConfigureScreen(this, pos, definition, original)));
                setTooltip(current, definition.getName().getString());
            });
        }

        for (int row = 0; row < rows; row++) {
            int index = page * rows + row;

            if (index >= definitions.size()) {
                break;
            }

            ShaderDefinition definition = definitions.get(index);
            int y = listTop + row * ROW_HEIGHT;
            boolean selected = definition.getId().equals(original.shader());
            button(selected ? "Configure" : "Select", listX + listWidth - 68, y, 68, () -> minecraft.setScreen(new ShaderGlassConfigureScreen(this, pos, definition, selected ? original : ShaderGlassData.EMPTY)));
        }

        pager(definitions.size(), next -> {
            page = next;
            refresh();
        });

        button("Cancel", width / 2 - 50, footerY + 4, 100, this::onClose);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawFrame(graphics, mouseX, mouseY, partialTick);

        for (int row = 0; row < rows; row++) {
            int index = page * rows + row;

            if (index >= definitions.size()) {
                break;
            }

            ShaderDefinition definition = definitions.get(index);
            int y = listTop + row * ROW_HEIGHT;
            boolean selected = definition.getId().equals(original.shader());

            graphics.fill(listX, y, listX + listWidth, y + 20, 0x70202020);
            drawClipped(graphics, definition.getName().getString(), listX + 4, y + 6, listWidth - 78,
                    selected ? 0x80FF80 : 0xFFFFFF);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(null);
        }
    }
}
