#version 150

uniform sampler2D DiffuseSampler;
uniform float Contrast;
uniform float Brightness;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 color = texture(DiffuseSampler, texCoord);
    fragColor = vec4(clamp((color.rgb - 0.5) * Contrast + 0.5 + Brightness, 0.0, 1.0), color.a);
}
