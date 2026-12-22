package xox.labvorty.ultra_secret_settings.data.shader;

import net.minecraft.network.chat.Component;
import org.joml.*;
import xox.labvorty.vortylib.data.post.PostProcessingEffect;

import java.lang.Math;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

public final class ShaderParameter {
    private final String uniform;
    private final Component name;
    private final Type type;
    private final double minimum;
    private final double maximum;
    private final double[] defaultValue;

    private ShaderParameter(String uniform, Component name, Type type, double minimum, double maximum, double... defaultValue) {
        this.uniform = Objects.requireNonNull(uniform);
        this.name = Objects.requireNonNull(name);
        this.type = Objects.requireNonNull(type);
        this.minimum = minimum;
        this.maximum = maximum;

        if (uniform.isBlank() || !Double.isFinite(minimum) || !Double.isFinite(maximum) || minimum > maximum) {
            throw new IllegalArgumentException("Invalid uniform or bounds");
        }

        this.defaultValue = validate(defaultValue);
    }

    public static ShaderParameter floating(String uniform, Component name, float value, float minimum, float maximum) {
        return new ShaderParameter(uniform, name, Type.FLOAT, minimum, maximum, value);
    }

    public static ShaderParameter integer(String uniform, Component name, int value, int minimum, int maximum) {
        return new ShaderParameter(uniform, name, Type.INT, minimum, maximum, value);
    }

    public static ShaderParameter bool(String uniform, Component name, boolean value) {
        return new ShaderParameter(uniform, name, Type.BOOLEAN, 0, 1, value ? 1 : 0);
    }

    public static ShaderParameter vector2f(String uniform, Component name, Vector2f value, float minimum, float maximum) {
        return new ShaderParameter(uniform, name, Type.VECTOR2F, minimum, maximum, value.x, value.y);
    }

    public static ShaderParameter vector3f(String uniform, Component name, Vector3f value, float minimum, float maximum) {
        return new ShaderParameter(uniform, name, Type.VECTOR3F, minimum, maximum, value.x, value.y, value.z);
    }

    public static ShaderParameter vector4f(String uniform, Component name, Vector4f value, float minimum, float maximum) {
        return new ShaderParameter(uniform, name, Type.VECTOR4F, minimum, maximum, value.x, value.y, value.z, value.w);
    }

    public static ShaderParameter matrix3f(String uniform, Component name, Matrix3f value) {
        return new ShaderParameter(uniform, name, Type.MATRIX3F, -Float.MAX_VALUE, Float.MAX_VALUE, toDoubles(value.get(new float[9])));
    }

    public static ShaderParameter matrix4f(String uniform, Component name, Matrix4f value) {
        return new ShaderParameter(uniform, name, Type.MATRIX4F, -Float.MAX_VALUE, Float.MAX_VALUE, toDoubles(value.get(new float[16])));
    }

    public String getUniform() {
        return uniform;
    }

    public Component getName() {
        return name;
    }

    public Type getType() {
        return type;
    }

    public double getMinimum() {
        return minimum;
    }

    public double getMaximum() {
        return maximum;
    }

    public double[] getDefaultValue() {
        return defaultValue.clone();
    }

    public double[] validate(double[] value) {
        if (value.length != type.components) {
            throw new IllegalArgumentException("Expected " + type.components + " values");
        }

        double[] normalized = value.clone();

        for (int index = 0; index < normalized.length; index++) {
            double component = normalized[index];

            if (type != Type.INT && type != Type.BOOLEAN) {
                component = (float) component;
                normalized[index] = component;
            }
            if (!Double.isFinite(component) || component < minimum || component > maximum
                    || ((type == Type.INT || type == Type.BOOLEAN) && component != Math.rint(component))) {
                throw new IllegalArgumentException("Value outside the allowed range or type");
            }
        }

        return normalized;
    }

    public double[] parse(String text) {
        String[] parts = text.trim().split("[,\\s]+");
        double[] values = new double[parts.length];

        for (int index = 0; index < parts.length; index++) {
            values[index] = Double.parseDouble(parts[index]);
        }

        return validate(values);
    }

    public String format(double[] value) {
        if (type == Type.INT || type == Type.BOOLEAN) {
            return Integer.toString((int) value[0]);
        }

        return Arrays.stream(value)
                .mapToObj(component -> Float.toString((float) component))
                .collect(Collectors.joining(", "));
    }

    public void apply(PostProcessingEffect effect, double[] value) {
        double[] valid = validate(value);
        float[] floats = new float[valid.length];

        for (int index = 0; index < valid.length; index++) {
            floats[index] = (float) valid[index];
        }

        switch (type) {
            case FLOAT -> effect.setFloat(uniform, floats[0]);
            case INT -> effect.setInt(uniform, (int) valid[0]);
            case BOOLEAN -> effect.setBoolean(uniform, valid[0] != 0);
            case VECTOR2F -> effect.setVector2f(uniform, new Vector2f(floats[0], floats[1]));
            case VECTOR3F -> effect.setVector3f(uniform, new Vector3f(floats[0], floats[1], floats[2]));
            case VECTOR4F -> effect.setVector4f(uniform, new Vector4f(floats[0], floats[1], floats[2], floats[3]));
            case MATRIX3F -> effect.setMatrix3f(uniform, new Matrix3f().set(floats));
            case MATRIX4F -> effect.setMatrix4f(uniform, new Matrix4f().set(floats));
        }
    }

    private static double[] toDoubles(float[] values) {
        double[] result = new double[values.length];

        for (int index = 0; index < values.length; index++) {
            result[index] = values[index];
        }

        return result;
    }

    public enum Type {
        FLOAT(1),
        INT(1),
        BOOLEAN(1),
        VECTOR2F(2),
        VECTOR3F(3),
        VECTOR4F(4),
        MATRIX3F(9),
        MATRIX4F(16);

        private final int components;

        Type(int components) {
            this.components = components;
        }

        public int getComponents() {
            return components;
        }
    }
}
