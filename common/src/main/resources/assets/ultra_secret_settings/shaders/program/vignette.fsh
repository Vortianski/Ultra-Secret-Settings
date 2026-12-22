#version 150

uniform sampler2D DiffuseSampler;
uniform float Strength;
uniform float Radius;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 color = texture(DiffuseSampler, texCoord);
    float distanceFromCenter = length((texCoord - 0.5) * 2.0) / sqrt(2.0);
    float mask = smoothstep(Radius, 1.0, distanceFromCenter);
    fragColor = vec4(color.rgb * (1.0 - mask * Strength), color.a);
}
