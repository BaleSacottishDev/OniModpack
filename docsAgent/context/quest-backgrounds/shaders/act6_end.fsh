#version 330
// Dragonfall quest book background: Act 6, End sky with a glowing rift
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

float stars(vec2 p, float seedv) {
    vec2 c = floor(p);
    vec2 f = fract(p) - 0.5;
    vec2 o = (h22(c + seedv) - 0.5) * 0.8;
    float r = h21(c + seedv + 4.0);
    float tw = 0.6 + 0.4 * sin(time * (0.8 + r * 2.0) + r * 50.0);
    return smoothstep(0.05 + r * 0.04, 0.0, length(f - o)) * step(0.55, r) * tw;
}
void main() {
    vec2 p = wpos(1.0);
    vec2 pf = wpos(0.35);
    float neb = fbm(pf * 0.6 + vec2(time * 0.01, 0.0));
    float neb2 = fbm(pf * 1.3 + 9.0);
    vec3 col = mix(vec3(0.015, 0.005, 0.035), vec3(0.16, 0.05, 0.24), smoothstep(0.35, 0.8, neb));
    col += vec3(0.05, 0.10, 0.12) * smoothstep(0.55, 0.9, neb2) * 0.6;
    col += vec3(0.85, 0.80, 1.0) * stars(pf * 7.0, 0.0) * 0.8;
    col += vec3(0.70, 0.60, 0.95) * stars(wpos(0.6) * 12.0, 30.0) * 0.5;
    // rift: a jagged diagonal tear
    float along = p.x * 0.8 + p.y * 0.6;
    float across = -p.x * 0.6 + p.y * 0.8;
    float jag = (fbm(vec2(along * 1.4, 3.0)) - 0.5) * 1.2 + (vnoise(vec2(along * 7.0, 1.0)) - 0.5) * 0.12;
    float d = abs(across - jag);
    float width = 0.03 + 0.03 * vnoise(vec2(along * 2.0, time * 0.3));
    float core = smoothstep(width, 0.0, d);
    float halo = exp(-d * 5.0);
    float flick = 0.8 + 0.2 * sin(time * 1.7 + along * 3.0);
    col += vec3(0.55, 0.20, 0.85) * halo * 0.45 * flick;
    col += vec3(0.95, 0.80, 1.0) * core * flick;
    // void motes drawn toward the rift
    vec2 q = p * 4.0 + vec2(time * 0.08, -time * 0.06);
    vec2 c = floor(q);
    vec2 f = fract(q) - 0.5;
    float m = smoothstep(0.05, 0.0, length(f - (h22(c) - 0.5) * 0.7)) * step(0.7, h21(c + 6.0));
    col += vec3(0.75, 0.45, 1.0) * m * halo * 1.5;
    col *= 0.50 + 0.50 * vignette();
    fragColor = vec4(col, 1.0);
}
