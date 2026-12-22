package xox.labvorty.ultra_secret_settings.client;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import xox.labvorty.ultra_secret_settings.UltraSecretSettingsMod;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderDefinition;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderParameter;
import xox.labvorty.ultra_secret_settings.data.shader.ShaderRegistry;

public final class BuiltinShaders {
    public static void register() {
        register("3d", "Minecraft 3D",
                floating("Resolution", "Color Resolution", 4, 1, 64),
                floating("MosaicSize", "Mosaic Size", 1, 1, 32));
        register("8bit", "8-bit",
                floating("Resolution", "Color Resolution", 4, 1, 64),
                floating("MosaicSize", "Mosaic Size", 8, 1, 32));
        register("antialias", "Anti-aliasing");
        register("art", "Art",
                floating("BlobRadius", "Blob Radius", 7, 1, 16),
                floating("Radius", "Blur Radius", 20, 1, 32));
        register("ascii", "ASCII",
                vector3("Scale", "Scale", 1, 1, 1, 0.1F, 16),
                vector2("Levels", "Levels", 2, 2, 1, 16),
                vector4("Thresholds", "Thresholds", 0.2F, 0.4F, 0.6F, 0.8F, 0, 1));
        register("blobs", "Blobs");
        register("blobs2", "Blobs 2", floating("BlobRadius", "Radius", 7, 1, 16));
        register("blur", "Blur", floating("Radius", "Radius", 20, 1, 32));
        register("bumpy", "Bumpy");
        register("crystal", "Crystal",
                floating("Scale", "Scale", 20, 1, 128),
                vector2("Offset", "Offset", 1, 1, -8, 8),
                vector3("Angle", "Angle", 20, 20, 0, -180, 180),
                floating("Seed", "Seed", 1, -10000, 10000),
                floating("UVMix", "UV Mix", 1, 0, 1),
                integer("NthClosest", "Nth Closest", 1, 1, 9),
                floating("luminance_alpha_smooth", "Strength", 1, 0, 1));
        register("deconverge", "Deconverge",
                vector3("ConvergeX", "Horizontal Convergence", -4, 0, 2, -64, 64),
                vector3("ConvergeY", "Vertical Convergence", 0, -4, 2, -64, 64),
                vector3("RadialConvergeX", "Radial X", 1, 1, 1, -8, 8),
                vector3("RadialConvergeY", "Radial Y", 1, 1, 1, -8, 8));
        register("desaturate", "Desaturate", floating("Saturation", "Saturation", 0.2F, 0, 3));
        registerColorVision("deuteranopia", "Deuteranopia",
                new Vector3f(0.625F, 0.375F, 0), new Vector3f(0.7F, 0.3F, 0), new Vector3f(0, 0.3F, 0.7F));
        register("flip", "Flip");
        register("fxaa", "FXAA",
                floating("SpanMax", "Maximum Span", 8, 1, 32),
                floating("SubPixelShift", "Subpixel Shift", 0.25F, 0, 1),
                floating("ReduceMul", "Reduction", 0.125F, 0, 1));
        register("harsh_dither", "Harsh Dither",
                integer("Steps", "Steps", 4, 1, 64),
                floating("Mix", "Mix", 0.5F, 0, 1),
                floating("luminance_alpha_smooth", "Strength", 1, 0, 1));
        register("kaleidoscope", "Kaleidoscope",
                vector2("Mirrors", "Mirrors (Count, Rotation)", 8, 0, 0, 64),
                vector2("Position", "Position", 0, 0, -2, 2),
                floating("Wrapping", "Wrapping", 0, 0, 1));
        register("notch", "Notch");
        register("pencil", "Pencil",
                floating("LumaRamp", "Luminance Ramp", 16, 1, 64),
                floating("LumaLevel", "Luminance Level", 4, 2, 64));
        register("phosphor", "Phosphor",
                vector3("Phosphor", "Persistence (RGB)", 0.95F, 0.95F, 0.95F, 0, 1));
        registerColorVision("protanopia", "Protanopia",
                new Vector3f(0.567F, 0.433F, 0), new Vector3f(0.558F, 0.442F, 0), new Vector3f(0, 0.242F, 0.758F));
        register("saturate", "Saturate", floating("Saturation", "Saturation", 1.4F, 0, 3));
        register("scan_pincushion", "CRT / Scan Pincushion");
        register("sobel", "Sobel");
        register("split_tone", "Split Tone",
                vector3("ScaleA", "Scale A", 1, 1, 1, -4, 4),
                vector3("OffsetA", "Offset A", 0.5F, 0.5F, 0.5F, -4, 4),
                vector3("ScaleB", "Scale B", 0.5F, 0.5F, 0.5F, -4, 4),
                vector3("OffsetB", "Offset B", 0.5F, 0.5F, 0.5F, -4, 4),
                floating("Normalise", "Normalisation", 1, 0, 1),
                vector3("ToneColor", "Color Modulation", 1, 1, 1, 0, 2));
        register("terminal", "Terminal");
        registerColorVision("tritanopia", "Tritanopia",
                new Vector3f(0.95F, 0.05F, 0), new Vector3f(0, 0.433F, 0.567F), new Vector3f(0, 0.475F, 0.525F));
        register("vhs", "VHS",
                vector3("EdgeColor", "Edge Color", 0, 0.5F, 1, 0, 1),
                floating("GlowIntensity", "Glow Intensity", 1.5F, 0, 4),
                floating("FishEye", "Fisheye", 0.1F, -1, 1));
        register("wobble", "Wobble",
                vector2("Frequency", "Frequency", 512, 288, 0, 2048),
                vector2("WobbleAmount", "Amount", 0.002F, 0.002F, 0, 0.1F));
    }

    private static void register(String path, String name, ShaderParameter... parameters) {
        ShaderDefinition.Builder builder = ShaderDefinition.builder(
                ResourceLocation.fromNamespaceAndPath(UltraSecretSettingsMod.MOD_ID, path),
                ResourceLocation.fromNamespaceAndPath(UltraSecretSettingsMod.MOD_ID, "shaders/post/" + path + ".json")
        ).name(Component.literal(name));

        for (ShaderParameter parameter : parameters) {
            builder.parameter(parameter);
        }

        ShaderRegistry.register(builder.build());
    }

    private static void registerColorVision(String path, String name, Vector3f red, Vector3f green, Vector3f blue) {
        register(path, name,
                ShaderParameter.vector3f("RedMatrix", Component.literal("Red Matrix"), red, -2, 2),
                ShaderParameter.vector3f("GreenMatrix", Component.literal("Green Matrix"), green, -2, 2),
                ShaderParameter.vector3f("BlueMatrix", Component.literal("Blue Matrix"), blue, -2, 2),
                vector3("ColorScale", "Color Scale", 1, 1, 1, 0, 2),
                floating("Saturation", "Saturation", 1.8F, 0, 3));
    }

    private static ShaderParameter floating(String uniform, String name, float value, float min, float max) {
        return ShaderParameter.floating(uniform, Component.literal(name), value, min, max);
    }

    private static ShaderParameter integer(String uniform, String name, int value, int min, int max) {
        return ShaderParameter.integer(uniform, Component.literal(name), value, min, max);
    }

    private static ShaderParameter vector2(String uniform, String name, float x, float y, float min, float max) {
        return ShaderParameter.vector2f(uniform, Component.literal(name), new Vector2f(x, y), min, max);
    }

    private static ShaderParameter vector3(String uniform, String name, float x, float y, float z, float min, float max) {
        return ShaderParameter.vector3f(uniform, Component.literal(name), new Vector3f(x, y, z), min, max);
    }

    private static ShaderParameter vector4(String uniform, String name, float x, float y, float z, float w, float min, float max) {
        return ShaderParameter.vector4f(uniform, Component.literal(name), new Vector4f(x, y, z, w), min, max);
    }
}
