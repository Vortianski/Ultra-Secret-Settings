package xox.labvorty.ultra_secret_settings.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderDefinition;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderLayer;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderRegistry;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderStack;

import java.util.List;

public final class ShaderSelectionScreen extends ShaderMenuScreen {
    private final ShaderSettingsScreen settings;
    private List<ShaderDefinition> definitions = List.of();

    public ShaderSelectionScreen(ShaderSettingsScreen parent) {
        super(Component.literal("Add Effect"), parent);
        this.settings = parent;
    }

    @Override
    protected void init() {
        layout(42, ROW_HEIGHT);
        definitions = ShaderRegistry.getShaders();
        clampPage(definitions.size());

        for (int row = 0; row < rows; row++) {
            int index = page * rows + row;

            if (index >= definitions.size()) {
                break;
            }

            ShaderDefinition definition = definitions.get(index);
            int y = listTop + row * ROW_HEIGHT;
            Button add = button("Add", listX + listWidth - 56, y, 56, () -> {
                ShaderLayer layer = ShaderStack.add(definition);
                settings.reveal(layer);
                onClose();
            });
            setTooltip(add, definition.getName().getString() + "\n" + definition.getId());
        }

        pager(definitions.size(), next -> {
            page = next;
            refresh();
        });

        button("Back", width / 2 - 50, footerY + 4, 100, this::onClose);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawFrame(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(font, "Available effects", listX, listTop - 12, 0xFFFFFF, true);

        for (int row = 0; row < rows; row++) {
            int index = page * rows + row;

            if (index >= definitions.size()) {
                break;
            }

            ShaderDefinition definition = definitions.get(index);
            int y = listTop + row * ROW_HEIGHT;

            graphics.fill(listX, y, listX + listWidth, y + 20, 0x70202020);
            drawClipped(graphics, definition.getName().getString(), listX + 4, y + 6, listWidth - 66, 0xFFFFFF);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
