#version 330
// Dragonfall quest book background: Act 2 option B, golden savanna with acacia trees
// Written for this pack. Uniforms are supplied by Certain Questing Additions.

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec2 size;
uniform vec2 scrollOffset;
uniform vec2 scrollSize;
uniform float time;
uniform float zoom;

in vec2 texCoord0;
out vec4 fragColor;

float h21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}
vec2 h22(vec2 p) {
    float n = h21(p);
    return vec2(n, h21(p + n + 17.1));
}
float vnoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = h21(i);
    float b = h21(i + vec2(1.0, 0.0));
    float c = h21(i + vec2(0.0, 1.0));
    float d = h21(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}
float fbm(vec2 p) {
    float a = 0.5;
    float s = 0.0;
    for (int i = 0; i < 4; i++) {
        s += a * vnoise(p);
        p = p * 2.03 + vec2(17.0, 9.0);
        a *= 0.5;
    }
    return s;
}
// World position in units of about 240 px, following pan and zoom. par = parallax strength.
vec2 wpos(float par) {
    vec2 frag = texCoord0 * size;
    float sc = max(zoom / 16.0, 0.05);
    return ((frag - size * 0.5) / sc + scrollOffset * par) / 240.0;
}
// Screen position, x scaled by aspect, y = 0 top .. 1 bottom.
vec2 spos() {
    return vec2(texCoord0.x * size.x / max(size.y, 1.0), texCoord0.y);
}
float vignette() {
    return smoothstep(0.95, 0.30, length(texCoord0 - 0.5));
}

float tree(vec2 q, float seedv) {
    // q: x across, y up from the ground. flat-topped acacia
    float trunk = smoothstep(0.012, 0.004, abs(q.x - q.y * 0.08 * (seedv - 0.5))) * step(0.0, q.y) * step(q.y, 0.20);
    float br = smoothstep(0.008, 0.002, abs(abs(q.x) - (q.y - 0.10) * 0.9)) * step(0.10, q.y) * step(q.y, 0.21);
    vec2 c = (q - vec2(0.0, 0.23)) * vec2(1.0, 3.6);
    float crown = smoothstep(0.20, 0.17, length(c) + (vnoise(q * 40.0 + seedv * 9.0) - 0.5) * 0.06);
    vec2 c2 = (q - vec2(0.13, 0.20)) * vec2(1.0, 3.6);
    crown = max(crown, smoothstep(0.12, 0.10, length(c2)));
    return max(max(trunk, br), crown);
}
float treeRow(vec2 s, float ground, float sc, float par, float seedv) {
    float x = (s.x + scrollOffset.x * par) * sc;
    float cell = floor(x);
    float fx = fract(x) - 0.5;
    float r = h21(vec2(cell, seedv));
    if (r < 0.45) return 0.0;
    vec2 q = vec2(fx + (r - 0.7) * 0.3, (ground - s.y) * sc) / (0.8 + r * 0.5);
    return tree(q, r);
}
void main() {
    vec2 s = spos();
    float y = texCoord0.y;
    float asp = size.x / max(size.y, 1.0);
    vec3 col = mix(vec3(0.20, 0.13, 0.16), vec3(0.72, 0.36, 0.10), smoothstep(0.0, 0.72, y));
    col = mix(col, vec3(0.90, 0.62, 0.22), smoothstep(0.50, 0.74, y) * 0.7);
    vec2 sunp = s - vec2(asp * 0.5, 0.66);
    float sd = length(sunp);
    col = mix(col, vec3(1.0, 0.86, 0.55), smoothstep(0.16, 0.15, sd) * 0.9);
    col += vec3(0.6, 0.3, 0.05) * smoothstep(0.6, 0.15, sd) * 0.35;
    // thin cloud streaks
    float cl = fbm(vec2(s.x * 1.2 + time * 0.01 + scrollOffset.x * 0.0002, y * 9.0));
    col = mix(col, vec3(0.35, 0.16, 0.14), smoothstep(0.55, 0.75, cl) * smoothstep(0.7, 0.2, y) * 0.5);
    // far hills, trees, ground
    float hill = 0.74 + sin(s.x * 2.1 + 1.0 + scrollOffset.x * 0.0006) * 0.015 + vnoise(vec2(s.x * 6.0 + scrollOffset.x * 0.002, 1.0)) * 0.02;
    col = mix(col, vec3(0.30, 0.15, 0.08), smoothstep(hill - 0.003, hill + 0.003, y));
    col = mix(col, vec3(0.20, 0.10, 0.06), treeRow(s, 0.77, 3.0, 0.0006, 3.0));
    col = mix(col, vec3(0.16, 0.085, 0.05), smoothstep(0.800, 0.806, y));
    col = mix(col, vec3(0.08, 0.04, 0.03), treeRow(s, 0.86, 1.7, 0.0014, 8.0));
    // swaying grass edge in front
    float gx = s.x * 90.0 + scrollOffset.x * 0.3;
    float wind = sin(time * 1.1 + s.x * 5.0) * 0.6;
    float g = 0.90 - vnoise(vec2(gx + wind, 2.0)) * 0.06 - vnoise(vec2(gx * 0.2, 5.0)) * 0.03;
    col = mix(col, vec3(0.045, 0.025, 0.02), smoothstep(g - 0.003, g + 0.003, y));
    // drifting dust motes in the light
    vec2 q = s * 16.0 + vec2(time * 0.15, sin(time * 0.2) * 0.3);
    vec2 c = floor(q);
    vec2 f = fract(q) - 0.5;
    float m = smoothstep(0.05, 0.0, length(f - (h22(c) - 0.5) * 0.7)) * step(0.8, h21(c + 3.0));
    col += vec3(1.0, 0.8, 0.4) * m * 0.25;
    col *= 0.60 + 0.40 * vignette();
    fragColor = vec4(col * 0.78, 1.0);
}
