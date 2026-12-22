#version 150

uniform sampler2D DiffuseSampler;
uniform vec3 Tint;
uniform float Strength;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 color = texture(DiffuseSampler, texCoord);
    fragColor = vec4(mix(color.rgb, Tint, clamp(Strength, 0.0, 1.0)), color.a);
}
