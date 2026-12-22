package xox.labvorty.ultra_secret_settings.data.shader;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ShaderDefinition {
    private final ResourceLocation id;
    private final ResourceLocation shader;
    private final Component name;
    private final List<ShaderParameter> parameters;

    private ShaderDefinition(Builder builder) {
        id = builder.id;
        shader = builder.shader;
        name = builder.name;
        parameters = List.copyOf(builder.parameters.values());
    }

    public static Builder builder(ResourceLocation id, ResourceLocation shader) {
        return new Builder(id, shader);
    }

    public ResourceLocation getId() {
        return id;
    }

    public ResourceLocation getShader() {
        return shader;
    }

    public Component getName() {
        return name;
    }

    public List<ShaderParameter> getParameters() {
        return parameters;
    }

    public static final class Builder {
        private final ResourceLocation id;
        private final ResourceLocation shader;
        private Component name;
        private final Map<String, ShaderParameter> parameters = new LinkedHashMap<>();

        private Builder(ResourceLocation id, ResourceLocation shader) {
            this.id = Objects.requireNonNull(id);
            this.shader = Objects.requireNonNull(shader);
            this.name = Component.literal(id.toString());
        }

        public Builder name(Component name) {
            this.name = Objects.requireNonNull(name);

            return this;
        }

        public Builder parameter(ShaderParameter parameter) {
            Objects.requireNonNull(parameter);

            if (parameters.putIfAbsent(parameter.getUniform(), parameter) != null) {
                throw new IllegalArgumentException("Duplicate uniform: " + parameter.getUniform());
            }

            return this;
        }

        public ShaderDefinition build() {
            return new ShaderDefinition(this);
        }
    }
}
