package xox.labvorty.ultra_secret_settings.data.glass;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record ShaderGlassData(ResourceLocation shader, Map<String, List<Double>> values) {
    public static final ShaderGlassData EMPTY = new ShaderGlassData(null, Map.of());

    public ShaderGlassData {
        Map<String, List<Double>> copy = new LinkedHashMap<>();

        if (values.size() > 32) {
            throw new IllegalArgumentException("Too many shader parameters");
        }

        for (Map.Entry<String, List<Double>> entry : values.entrySet()) {
            List<Double> components = List.copyOf(entry.getValue());

            if (entry.getKey().length() > 128 || components.isEmpty() || components.size() > 16
                    || components.stream().anyMatch(value -> !Double.isFinite(value))) {
                throw new IllegalArgumentException("Invalid shader parameter");
            }

            copy.put(entry.getKey(), components);
        }

        if (shader == null && !copy.isEmpty()) {
            throw new IllegalArgumentException("No shader selected");
        }

        values = Map.copyOf(copy);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();

        if (shader == null) {
            return tag;
        }

        tag.putString("Shader", shader.toString());
        CompoundTag parameters = new CompoundTag();

        values.forEach((name, components) -> {
            ListTag list = new ListTag();
            components.forEach(value -> list.add(DoubleTag.valueOf(value)));
            parameters.put(name, list);
        });

        tag.put("Parameters", parameters);

        return tag;
    }

    public static ShaderGlassData load(CompoundTag tag) {
        if (tag == null || !tag.contains("Shader", Tag.TAG_STRING)) {
            return EMPTY;
        }

        ResourceLocation shader = ResourceLocation.tryParse(tag.getString("Shader"));

        if (shader == null || shader.toString().length() > 256) {
            throw new IllegalArgumentException("Invalid shader ID");
        }

        CompoundTag parameters = tag.getCompound("Parameters");
        Map<String, List<Double>> values = new LinkedHashMap<>();

        if (parameters.getAllKeys().size() > 32) {
            throw new IllegalArgumentException("Too many shader parameters");
        }

        for (String key : parameters.getAllKeys()) {
            ListTag list = parameters.getList(key, Tag.TAG_DOUBLE);

            if (list.isEmpty() || list.size() > 16) {
                throw new IllegalArgumentException("Invalid shader parameter length");
            }

            List<Double> components = new ArrayList<>();

            for (int index = 0; index < list.size(); index++) {
                components.add(list.getDouble(index));
            }

            values.put(key, components);
        }

        return new ShaderGlassData(shader, values);
    }
}
