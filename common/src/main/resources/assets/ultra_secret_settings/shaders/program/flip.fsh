#version 150

uniform sampler2D DiffuseSampler;
uniform int Horizontal;
uniform int Vertical;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 uv = texCoord;
    if (Horizontal != 0) uv.x = 1.0 - uv.x;
    if (Vertical != 0) uv.y = 1.0 - uv.y;
    fragColor = texture(DiffuseSampler, uv);
}
