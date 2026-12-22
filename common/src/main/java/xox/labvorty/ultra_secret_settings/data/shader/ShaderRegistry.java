package xox.labvorty.ultra_secret_settings.data.shader;

import net.minecraft.resources.ResourceLocation;

import java.util.*;

public final class ShaderRegistry {
    private static final Map<ResourceLocation, ShaderDefinition> SHADERS = new LinkedHashMap<>();

    public static synchronized void register(ShaderDefinition definition) {
        Objects.requireNonNull(definition);

        if (SHADERS.putIfAbsent(definition.getId(), definition) != null) {
            throw new IllegalArgumentException("Duplicate shader definition: " + definition.getId());
        }
    }

    public static synchronized Optional<ShaderDefinition> get(ResourceLocation id) {
        return Optional.ofNullable(SHADERS.get(id));
    }

    public static synchronized List<ShaderDefinition> getShaders() {
        return List.copyOf(SHADERS.values());
    }
}
