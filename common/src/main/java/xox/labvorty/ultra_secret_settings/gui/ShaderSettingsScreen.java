package xox.labvorty.ultra_secret_settings.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderLayer;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderStack;
import xox.labvorty.vortylib.data.post.PostProcessingManager;

import java.util.List;

public final class ShaderSettingsScreen extends ShaderMenuScreen {
    private List<ShaderLayer> layers = List.of();
    private int actionsX;

    public ShaderSettingsScreen(Screen parent) {
        super(Component.literal("Ultra Secret Settings"), parent);
    }

    @Override
    protected void init() {
        ShaderStack.initialize();
        layout(42, ROW_HEIGHT);
        layers = ShaderStack.getLayers();
        clampPage(layers.size());
        actionsX = listX + listWidth - 199;

        for (int row = 0; row < rows; row++) {
            int index = page * rows + row;

            if (index >= layers.size()) {
                break;
            }

            ShaderLayer layer = layers.get(index);
            int y = listTop + row * ROW_HEIGHT;

            Button configure = button("Configure", actionsX, y, 64, () -> minecraft.setScreen(new ShaderConfigureScreen(this, layer)));
            setTooltip(configure, layer.getDefinition().getName().getString() + "\n" + layer.getDefinition().getId());

            button("Up", actionsX + 68, y, 30, () -> move(layer, -1)).active = index > 0;
            button("Down", actionsX + 102, y, 42, () -> move(layer, 1)).active = index < layers.size() - 1;
            button("Remove", actionsX + 148, y, 51, () -> {
                ShaderStack.remove(layer);
                refresh();
            });
        }

        pager(layers.size(), next -> {
            page = next;
            refresh();
        });

        button("Add Effect", width / 2 - 104, footerY + 4, 100, () -> minecraft.setScreen(new ShaderSelectionScreen(this)));
        button("Done", width / 2 + 4, footerY + 4, 100, this::onClose);
    }

    void reveal(ShaderLayer layer) {
        int index = ShaderStack.getLayers().indexOf(layer);

        if (index >= 0) {
            page = index / Math.max(1, rows);
        }
    }

    private void move(ShaderLayer layer, int direction) {
        if (ShaderStack.move(layer, direction)) {
            reveal(layer);
            refresh();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawFrame(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(font, "Active effects (top first)", listX, listTop - 12, 0xFFFFFF, true);

        if (layers.isEmpty()) {
            graphics.drawCenteredString(font, Component.literal("No effects added"), width / 2, listTop + 12, 0xCCCCCC);
        }

        for (int row = 0; row < rows; row++) {
            int index = page * rows + row;

            if (index >= layers.size()) {
                break;
            }

            ShaderLayer layer = layers.get(index);
            int y = listTop + row * ROW_HEIGHT;
            boolean failed = PostProcessingManager.getError(layer.getId()).isPresent();
            int color = failed ? 0xFF7777 : layer.isEnabled() ? 0xFFFFFF : 0xAAAAAA;
            String name = (index + 1) + ". " + layer.getDefinition().getName().getString() + (layer.isEnabled() ? "" : " (Off)");

            graphics.fill(listX, y, listX + listWidth, y + 20, 0x70202020);
            drawClipped(graphics, name, listX + 4, y + 6, actionsX - listX - 8, color);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
