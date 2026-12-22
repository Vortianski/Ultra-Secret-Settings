package xox.labvorty.ultra_secret_settings.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderLayer;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderParameter;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderStack;
import xox.labvorty.vortylib.data.post.PostProcessingManager;

import java.util.List;

public final class ShaderConfigureScreen extends ShaderMenuScreen {
    private static final int PARAMETER_HEIGHT = 36;
    private final ShaderLayer layer;
    private final List<ShaderParameter> parameters;
    private Button retry;

    public ShaderConfigureScreen(Screen parent, ShaderLayer layer) {
        super(Component.literal("Configure: " + layer.getDefinition().getName().getString()), parent);
        this.layer = layer;
        this.parameters = layer.getDefinition().getParameters();
    }

    @Override
    protected void init() {
        layout(67, PARAMETER_HEIGHT);
        clampPage(parameters.size());

        button(layer.isEnabled() ? "Disable" : "Enable", listX, 36, 76, () -> {
            layer.setEnabled(!layer.isEnabled());
            ShaderStack.markDirty();
            refresh();
        });

        button("Reset All", listX + 80, 36, 76, () -> {
            layer.reset();
            ShaderStack.markDirty();
            refresh();
        }).active = !parameters.isEmpty();

        retry = button("Retry", listX + listWidth - 52, 36, 52,
                () -> PostProcessingManager.retryEffect(layer.getId()));

        for (int row = 0; row < rows; row++) {
            int index = page * rows + row;

            if (index >= parameters.size()) {
                break;
            }

            ShaderParameter parameter = parameters.get(index);
            int y = listTop + row * PARAMETER_HEIGHT + 12;
            int valueWidth = listWidth - 49;

            if (parameter.getType() == ShaderParameter.Type.BOOLEAN) {
                button(layer.getValue(parameter)[0] == 0 ? "False" : "True", listX, y, valueWidth, () -> {
                    layer.setValue(parameter, new double[]{layer.getValue(parameter)[0] == 0 ? 1 : 0});
                    ShaderStack.markDirty();
                    refresh();
                });
            } else {
                EditBox field = new EditBox(font, listX, y, valueWidth, 20, parameter.getName());
                field.setMaxLength(512);
                field.setValue(parameter.format(layer.getValue(parameter)));
                field.setTooltip(Tooltip.create(Component.literal(
                        "Enter " + parameter.getType().getComponents() + " value(s), separated by commas. Range: "
                                + parameter.getMinimum() + " to " + parameter.getMaximum()
                )));
                field.setResponder(value -> {
                    try {
                        layer.setValue(parameter, parameter.parse(value));
                        field.setTextColor(0xFFFFFF);
                        ShaderStack.markDirty();
                    } catch (IllegalArgumentException exception) {
                        field.setTextColor(0xFF6666);
                    }
                });
                addRenderableWidget(field);
            }

            button("Reset", listX + valueWidth + 4, y, 45, () -> {
                layer.setValue(parameter, parameter.getDefaultValue());
                ShaderStack.markDirty();
                refresh();
            });
        }

        if (!parameters.isEmpty()) {
            pager(parameters.size(), next -> {
                page = next;
                refresh();
            });
        }

        button("Done", width / 2 - 50, footerY + 4, 100, this::onClose);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawFrame(graphics, mouseX, mouseY, partialTick);
        String error = PostProcessingManager.getError(layer.getId()).orElse(null);
        retry.active = error != null;

        if (error != null) {
            setTooltip(retry, error.length() > 200 ? error.substring(0, 200) + "..." : error);
            graphics.drawString(font, "Shader error (Retry)", listX, 58, 0xFF7777, true);
        } else {
            graphics.drawString(font, "Parameters", listX, 58, 0xFFFFFF, true);
        }

        if (parameters.isEmpty()) {
            graphics.drawCenteredString(font, Component.literal("No configurable parameters"), width / 2, listTop + 12, 0xCCCCCC);
        }

        for (int row = 0; row < rows; row++) {
            int index = page * rows + row;

            if (index >= parameters.size()) {
                break;
            }

            ShaderParameter parameter = parameters.get(index);
            drawClipped(graphics, parameter.getName().getString(), listX, listTop + row * PARAMETER_HEIGHT, listWidth, 0xFFFFFF);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
