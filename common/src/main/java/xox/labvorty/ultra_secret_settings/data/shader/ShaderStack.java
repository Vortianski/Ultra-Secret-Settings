package xox.labvorty.ultra_secret_settings.data.shader;

import com.google.gson.*;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import xox.labvorty.ultra_secret_settings.UltraSecretSettingsMod;
import xox.labvorty.vortylib.data.post.PostProcessingManager;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public final class ShaderStack {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<ShaderLayer> LAYERS = new ArrayList<>();
    private static final List<JsonElement> UNAVAILABLE = new ArrayList<>();
    private static boolean initialized;
    private static boolean saveBlocked;
    private static boolean dirty;

    public static List<ShaderLayer> getLayers() {
        return List.copyOf(LAYERS);
    }

    public static ShaderLayer add(ShaderDefinition definition) {
        initialize();

        ShaderLayer layer;

        do {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                    UltraSecretSettingsMod.MOD_ID, "layer/" + UUID.randomUUID()
            );
            layer = new ShaderLayer(id, definition);
        } while (!PostProcessingManager.addEffect(layer.getEffect()));

        LAYERS.add(layer);
        markDirty();

        return layer;
    }

    public static ShaderLayer duplicate(ShaderLayer original) {
        ShaderLayer copy = add(original.getDefinition());

        for (ShaderParameter parameter : original.getDefinition().getParameters()) {
            copy.setValue(parameter, original.getValue(parameter));
        }

        copy.setEnabled(original.isEnabled());

        while (LAYERS.indexOf(copy) > LAYERS.indexOf(original) + 1) {
            if (!move(copy, -1)) {
                break;
            }
        }

        markDirty();

        return copy;
    }

    public static boolean remove(ShaderLayer layer) {
        if (!LAYERS.remove(layer)) {
            return false;
        }

        PostProcessingManager.removeEffect(layer.getId());
        markDirty();

        return true;
    }

    /**
     * Swap adjacent USS layers in the shared stack without moving unrelated effects.
     */
    public static boolean move(ShaderLayer layer, int direction) {
        int index = LAYERS.indexOf(layer);
        int target = index + direction;

        if (index < 0 || Math.abs(direction) != 1 || target < 0 || target >= LAYERS.size()) {
            return false;
        }

        ShaderLayer other = LAYERS.get(target);
        List<ResourceLocation> order = new ArrayList<>(PostProcessingManager.getOrder());
        int first = order.indexOf(layer.getId());
        int second = order.indexOf(other.getId());

        if (first < 0 || second < 0) {
            return false;
        }

        Collections.swap(order, first, second);

        if (!PostProcessingManager.setOrder(order)) {
            return false;
        }

        Collections.swap(LAYERS, index, target);
        markDirty();

        return true;
    }

    public static void markDirty() {
        dirty = true;
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        initialized = true;
        Path file = getFile();

        if (!Files.exists(file)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(file)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

            if (root.get("version").getAsInt() != 1) {
                throw new IllegalArgumentException("Unsupported shader stack format");
            }

            for (JsonElement element : root.getAsJsonArray("layers")) {
                try {
                    if (!restore(element.getAsJsonObject())) {
                        UNAVAILABLE.add(element.deepCopy());
                    }
                } catch (RuntimeException exception) {
                    UNAVAILABLE.add(element.deepCopy());
                    LOGGER.warn("Could not restore a saved shader layer; its data will be preserved", exception);
                }
            }
        } catch (IOException | RuntimeException exception) {
            saveBlocked = true;
            LOGGER.error("Cannot read Ultra Secret Settings' stack; the existing file will not be overwritten", exception);
        }
    }

    private static boolean restore(JsonObject object) {
        ResourceLocation definitionId = ResourceLocation.parse(object.get("shader").getAsString());
        ShaderDefinition definition = ShaderRegistry.get(definitionId).orElse(null);

        if (definition == null) {
            LOGGER.warn("Shader definition {} is unavailable; its layer will be preserved in the config", definitionId);

            return false;
        }

        ResourceLocation id = ResourceLocation.parse(object.get("id").getAsString());

        if (!id.getNamespace().equals(UltraSecretSettingsMod.MOD_ID) || !id.getPath().startsWith("layer/")) {
            throw new IllegalArgumentException("Invalid layer ID");
        }

        ShaderLayer layer = new ShaderLayer(id, definition);
        layer.setEnabled(object.get("enabled").getAsBoolean());
        JsonObject values = object.getAsJsonObject("values");

        for (ShaderParameter parameter : definition.getParameters()) {
            if (!values.has(parameter.getUniform())) {
                continue;
            }

            try {
                JsonArray array = values.getAsJsonArray(parameter.getUniform());
                double[] value = new double[array.size()];

                for (int index = 0; index < value.length; index++) {
                    value[index] = array.get(index).getAsDouble();
                }

                layer.setValue(parameter, value);
            } catch (RuntimeException exception) {
                LOGGER.warn("Invalid saved uniform {} for {}; using its default", parameter.getUniform(), definitionId);
            }
        }

        if (!PostProcessingManager.addEffect(layer.getEffect())) {
            throw new IllegalArgumentException("Duplicate layer ID: " + id);
        }

        LAYERS.add(layer);

        return true;
    }

    public static boolean save() {
        if (saveBlocked) {
            return false;
        }

        if (!dirty) {
            return true;
        }

        JsonObject root = new JsonObject();
        root.addProperty("version", 1);
        JsonArray layers = new JsonArray();

        for (ShaderLayer layer : LAYERS) {
            JsonObject object = new JsonObject();
            object.addProperty("id", layer.getId().toString());
            object.addProperty("shader", layer.getDefinition().getId().toString());
            object.addProperty("enabled", layer.isEnabled());
            JsonObject values = new JsonObject();

            for (ShaderParameter parameter : layer.getDefinition().getParameters()) {
                JsonArray array = new JsonArray();

                for (double value : layer.getValue(parameter)) {
                    array.add(value);
                }

                values.add(parameter.getUniform(), array);
            }

            object.add("values", values);
            layers.add(object);
        }

        UNAVAILABLE.forEach(layers::add);
        root.add("layers", layers);

        Path file = getFile();
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");

        try {
            Files.createDirectories(file.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(temporary)) {
                GSON.toJson(root, writer);
            }

            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }

            dirty = false;

            return true;
        } catch (IOException exception) {
            LOGGER.error("Cannot save Ultra Secret Settings' stack", exception);

            return false;
        }
    }

    private static Path getFile() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config/ultra_secret_settings.json");
    }
}
