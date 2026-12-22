#version 150

uniform sampler2D DiffuseSampler;
uniform float PixelSize;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 size = vec2(textureSize(DiffuseSampler, 0));
    float block = max(PixelSize, 1.0);
    vec2 sampleUV = (floor(texCoord * size / block) * block + block * 0.5) / size;
    fragColor = texture(DiffuseSampler, clamp(sampleUV, vec2(0.0), vec2(1.0)));
}
