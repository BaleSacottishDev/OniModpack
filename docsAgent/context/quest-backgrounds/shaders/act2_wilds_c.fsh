#version 330
// Dragonfall quest book background: Act 2 option C, frozen peaks under an aurora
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

float ridgeLine(float x, float seedv) {
    return vnoise(vec2(x, seedv)) * 0.6 + vnoise(vec2(x * 2.7, seedv + 3.0)) * 0.3 + vnoise(vec2(x * 7.0, seedv + 7.0)) * 0.1;
}
void main() {
    vec2 s = spos();
    float y = texCoord0.y;
    vec3 col = mix(vec3(0.02, 0.04, 0.10), vec3(0.08, 0.16, 0.26), smoothstep(0.0, 0.8, y));
    // stars
    vec2 q = (s + scrollOffset * 0.00005) * 40.0;
    vec2 c = floor(q);
    vec2 f = fract(q) - 0.5;
    float r = h21(c);
    col += vec3(0.8, 0.9, 1.0) * smoothstep(0.06, 0.0, length(f - (h22(c + 2.0) - 0.5) * 0.7)) * step(0.82, r) * (0.5 + 0.5 * sin(time * (1.0 + r) + r * 40.0)) * smoothstep(0.7, 0.2, y);
    // aurora curtains
    for (int i = 0; i < 3; i++) {
        float fi = float(i);
        float x = s.x * (1.3 + fi * 0.5) + fi * 3.0 + scrollOffset.x * 0.0003;
        float wave = sin(x * 2.0 + time * (0.15 + fi * 0.05)) * 0.06 + vnoise(vec2(x * 1.5, time * 0.1 + fi)) * 0.12;
        float band = y - (0.16 + fi * 0.09 + wave);
        float curtain = smoothstep(0.0, 0.03, band) * smoothstep(0.30, 0.0, band);
        float rays = 0.55 + 0.45 * vnoise(vec2(x * 22.0, time * 0.3 + fi * 5.0));
        vec3 tint = mix(vec3(0.10, 0.85, 0.55), vec3(0.35, 0.40, 0.90), fi * 0.45);
        col += tint * curtain * rays * 0.32;
    }
    // three mountain ranges
    for (int i = 0; i < 3; i++) {
        float fi = float(i);
        float x = s.x * (1.6 + fi * 0.9) + fi * 11.0 + scrollOffset.x * (0.0004 + fi * 0.0005);
        float h = 0.86 - (0.36 - fi * 0.10) * ridgeLine(x, fi * 5.0) + fi * 0.03;
        float m = smoothstep(h - 0.003, h + 0.003, y);
        vec3 rock = mix(vec3(0.16, 0.22, 0.32), vec3(0.03, 0.05, 0.09), fi * 0.5);
        float snowcap = smoothstep(0.10, 0.0, y - h) * (0.6 - fi * 0.2);
        col = mix(col, rock + vec3(0.55, 0.65, 0.75) * snowcap, m);
    }
    // wind-driven snow
    for (int i = 0; i < 2; i++) {
        float fi = float(i);
        vec2 sq = s * (12.0 + fi * 9.0) + vec2(time * (0.9 + fi * 0.4), -time * (0.35 + fi * 0.2));
        vec2 sc = floor(sq);
        vec2 sf = fract(sq) - 0.5;
        float fl = smoothstep(0.06, 0.0, length((sf - (h22(sc + fi * 9.0) - 0.5) * 0.7) * vec2(0.5, 1.0))) * step(0.78, h21(sc + fi + 4.0));
        col += vec3(0.8, 0.88, 0.95) * fl * 0.35;
    }
    col *= 0.55 + 0.45 * vignette();
    fragColor = vec4(col, 1.0);
}
