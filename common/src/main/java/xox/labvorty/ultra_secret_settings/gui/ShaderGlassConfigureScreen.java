package xox.labvorty.ultra_secret_settings.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import xox.labvorty.ultra_secret_settings.client.glass.ShaderGlassClient;
import xox.labvorty.ultra_secret_settings.data.glass.ShaderGlassData;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderDefinition;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderParameter;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ShaderGlassConfigureScreen extends ShaderMenuScreen {
    private static final int PARAMETER_HEIGHT = 36;
    private final BlockPos pos;
    private final ShaderDefinition definition;
    private final Map<String, List<Double>> values = new LinkedHashMap<>();
    private final List<ShaderParameter> parameters;

    public ShaderGlassConfigureScreen(Screen parent, BlockPos pos, ShaderDefinition definition, ShaderGlassData original) {
        super(Component.literal("Shader Glass: " + definition.getName().getString()), parent);
        this.pos = pos.immutable();
        this.definition = definition;
        this.parameters = definition.getParameters();

        for (ShaderParameter parameter : parameters) {
            List<Double> value = original.values().get(parameter.getUniform());

            try {
                setValue(parameter, value == null ? parameter.getDefaultValue() : value.stream().mapToDouble(Double::doubleValue).toArray());
            } catch (IllegalArgumentException exception) {
                setValue(parameter, parameter.getDefaultValue());
            }
        }
    }

    @Override
    protected void init() {
        layout(42, PARAMETER_HEIGHT);
        clampPage(parameters.size());

        for (int row = 0; row < rows; row++) {
            int index = page * rows + row;

            if (index >= parameters.size()) {
                break;
            }

            ShaderParameter parameter = parameters.get(index);
            int y = listTop + row * PARAMETER_HEIGHT + 12;
            int valueWidth = listWidth - 49;

            if (parameter.getType() == ShaderParameter.Type.BOOLEAN) {
                button(getValue(parameter)[0] == 0 ? "False" : "True", listX, y, valueWidth, () -> {
                    setValue(parameter, new double[]{getValue(parameter)[0] == 0 ? 1 : 0});
                    refresh();
                });
            } else {
                EditBox field = new EditBox(font, listX, y, valueWidth, 20, parameter.getName());
                field.setMaxLength(512);
                field.setValue(parameter.format(getValue(parameter)));
                field.setTooltip(Tooltip.create(Component.literal(
                        "Range: " + parameter.getMinimum() + " to " + parameter.getMaximum()
                                + " (" + parameter.getType().getComponents() + " values)")));
                field.setResponder(value -> {
                    try {
                        setValue(parameter, parameter.parse(value));
                        field.setTextColor(0xFFFFFF);
                    } catch (IllegalArgumentException exception) {
                        field.setTextColor(0xFF6666);
                    }
                });
                addRenderableWidget(field);
            }

            button("Reset", listX + valueWidth + 4, y, 45, () -> {
                setValue(parameter, parameter.getDefaultValue());
                refresh();
            });
        }

        if (!parameters.isEmpty()) {
            pager(parameters.size(), next -> {
                page = next;
                refresh();
            });
        }

        button("Apply", width / 2 - 104, footerY + 4, 100,
                () -> ShaderGlassClient.apply(pos, new ShaderGlassData(definition.getId(), values)));
        button("Back", width / 2 + 4, footerY + 4, 100, this::onClose);
    }

    private void setValue(ShaderParameter parameter, double[] value) {
        values.put(parameter.getUniform(), Arrays.stream(parameter.validate(value)).boxed().toList());
    }

    private double[] getValue(ShaderParameter parameter) {
        return values.get(parameter.getUniform()).stream().mapToDouble(Double::doubleValue).toArray();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        drawFrame(graphics, mouseX, mouseY, partialTick);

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

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }
}
