#version 150

uniform sampler2D Processed;
uniform sampler2D SceneDepth;
uniform mat4 InvViewProj;
uniform int ZoneCount;
uniform vec3 ZoneMin[16];
uniform vec3 ZoneMax[16];

in vec2 texCoord;
out vec4 fragColor;

// Adapted from VortyLib's experimental zone_test shader.
// Positions are camera-relative to avoid precision loss far from the origin.
vec3 unproject(vec2 uv, float ndcZ) {
    vec4 p = InvViewProj * vec4(uv * 2.0 - 1.0, ndcZ, 1.0);
    return p.xyz / p.w;
}

bool intersectBox(vec3 ro, vec3 rd, vec3 bmin, vec3 bmax, out float tNear, out float tFar) {
    vec3 safeDirection = rd;
    for (int axis = 0; axis < 3; axis++) {
        if (abs(safeDirection[axis]) < 0.000001) {
            if (ro[axis] < bmin[axis] || ro[axis] > bmax[axis]) return false;
            safeDirection[axis] = 0.000001;
        }
    }

    vec3 t0 = (bmin - ro) / safeDirection;
    vec3 t1 = (bmax - ro) / safeDirection;
    vec3 tmin = min(t0, t1);
    vec3 tmax = max(t0, t1);
    tNear = max(max(tmin.x, tmin.y), tmin.z);
    tFar = min(min(tmax.x, tmax.y), tmax.z);
    return tFar > max(tNear, 0.0);
}

void main() {
    float depth = texture(SceneDepth, texCoord).r;
    vec3 ro = unproject(texCoord, -1.0);
    vec3 rd = normalize(unproject(texCoord, 1.0) - ro);

    float sceneT = 1e9;
    if (depth < 0.99999) {
        sceneT = dot(unproject(texCoord, depth * 2.0 - 1.0) - ro, rd);
    }

    float bias = 0.009 + 0.0001 * min(sceneT, 1000.0);

    for (int i = 0; i < ZoneCount; i++) {
        float tNear, tFar;
        if (intersectBox(ro, rd, ZoneMin[i], ZoneMax[i], tNear, tFar)
                && max(tNear, 0.0) <= sceneT + bias) {
            fragColor = texture(Processed, texCoord);
            return;
        }
    }

    discard;
}
