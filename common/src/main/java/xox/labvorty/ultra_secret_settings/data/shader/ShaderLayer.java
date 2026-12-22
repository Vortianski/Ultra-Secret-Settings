package xox.labvorty.ultra_secret_settings.data.shader;

import net.minecraft.resources.ResourceLocation;
import xox.labvorty.vortylib.data.post.PostProcessingEffect;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ShaderLayer {
    private final ShaderDefinition definition;
    private final PostProcessingEffect effect;
    private final Map<String, double[]> values = new LinkedHashMap<>();

    ShaderLayer(ResourceLocation id, ShaderDefinition definition) {
        this.definition = definition;
        this.effect = PostProcessingEffect.builder(id, definition.getShader())
                .removeOnDisconnect(false)
                .build();

        reset();
    }

    public ResourceLocation getId() {
        return effect.getId();
    }

    public ShaderDefinition getDefinition() {
        return definition;
    }

    PostProcessingEffect getEffect() {
        return effect;
    }

    public boolean isEnabled() {
        return effect.isEnabled();
    }

    public void setEnabled(boolean enabled) {
        effect.setEnabled(enabled);
    }

    public double[] getValue(ShaderParameter parameter) {
        return values.get(requireParameter(parameter).getUniform()).clone();
    }

    public void setValue(ShaderParameter parameter, double[] value) {
        ShaderParameter registered = requireParameter(parameter);
        double[] validated = registered.validate(value);

        registered.apply(effect, validated);
        values.put(registered.getUniform(), validated);
    }

    public void reset() {
        for (ShaderParameter parameter : definition.getParameters()) {
            setValue(parameter, parameter.getDefaultValue());
        }
    }

    private ShaderParameter requireParameter(ShaderParameter parameter) {
        if (!definition.getParameters().contains(parameter)) {
            throw new IllegalArgumentException("Parameter does not belong to this shader");
        }

        return parameter;
    }
}
