#version 150

out vec2 texCoord;

void main() {
    // A fullscreen triangle without a vertex buffer.
    vec2 position = vec2(float((gl_VertexID << 1) & 2), float(gl_VertexID & 2));
    texCoord = position;
    gl_Position = vec4(position * 2.0 - 1.0, 0.0, 1.0);
}
