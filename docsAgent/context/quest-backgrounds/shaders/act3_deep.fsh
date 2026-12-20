#version 330
// Dragonfall quest book background: Act 3, dark cave with glowing crystals and sculk veins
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

vec3 crystals(vec2 p, float seedv) {
    vec2 c = floor(p);
    vec2 f = fract(p);
    float best = 9.0;
    float id = 0.0;
    for (int j = -1; j <= 1; j++) {
        for (int i = -1; i <= 1; i++) {
            vec2 o = vec2(float(i), float(j));
            vec2 r = o + h22(c + o + seedv) - f;
            // stretched distance gives shard shapes
            float a = h21(c + o + seedv + 3.0) * 6.283;
            vec2 rr = vec2(cos(a) * r.x - sin(a) * r.y, sin(a) * r.x + cos(a) * r.y);
            float d = abs(rr.x) * 3.2 + abs(rr.y) * 0.9;
            if (d < best) { best = d; id = h21(c + o + seedv + 9.0); }
        }
    }
    float on = step(0.72, id);
    float pulse = 0.55 + 0.45 * sin(time * (0.6 + id) + id * 40.0);
    float body = smoothstep(0.22, 0.10, best) * on;
    float glow = smoothstep(0.75, 0.10, best) * on * pulse;
    vec3 tint = mix(vec3(0.15, 0.75, 0.80), vec3(0.45, 0.35, 0.95), fract(id * 7.0));
    return tint * (body * 0.55 + glow * 0.30);
}
void main() {
    vec2 p = wpos(1.0);
    vec2 pb = wpos(0.5);
    float rock = fbm(pb * 1.3);
    float ridge = 1.0 - abs(fbm(pb * 0.7 + 8.0) * 2.0 - 1.0);
    vec3 col = mix(vec3(0.015, 0.025, 0.05), vec3(0.06, 0.09, 0.14), rock);
    col += vec3(0.02, 0.03, 0.05) * pow(ridge, 4.0);
    // sculk veins: thin ridged lines that pulse outward
    float v = abs(fbm(p * 0.9 + vec2(2.0, 5.0)) - 0.5);
    float vein = smoothstep(0.018, 0.0, v);
    float wave = 0.5 + 0.5 * sin(length(p) * 2.0 - time * 1.2);
    col += vec3(0.02, 0.30, 0.34) * vein * (0.25 + 0.75 * pow(wave, 3.0));
    col += vec3(0.01, 0.10, 0.12) * smoothstep(0.08, 0.0, v) * 0.5;
    col += crystals(p * 1.4, 0.0);
    col += crystals(pb * 2.3 + 20.0, 50.0) * 0.5;
    // drifting spores
    vec2 q = p * 5.0 + vec2(0.0, time * 0.12);
    vec2 c = floor(q);
    vec2 f = fract(q) - 0.5;
    float sp = smoothstep(0.06, 0.0, length(f - (h22(c) - 0.5) * 0.7)) * step(0.7, h21(c + 1.0));
    col += vec3(0.20, 0.70, 0.75) * sp * (0.4 + 0.4 * sin(time + h21(c) * 30.0));
    col *= 0.45 + 0.55 * vignette();
    fragColor = vec4(col, 1.0);
}
