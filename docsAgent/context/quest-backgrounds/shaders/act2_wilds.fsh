#version 330
// Dragonfall quest book background: Act 2, savanna grass and a faint blizzard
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

float snow(vec2 s, float layer) {
    float sc = 9.0 + layer * 7.0;
    vec2 q = s * sc + vec2(time * (0.25 + 0.1 * layer), -time * (0.5 + 0.2 * layer));
    q.x += scrollOffset.x * 0.0004 * (1.0 + layer);
    vec2 c = floor(q);
    vec2 f = fract(q) - 0.5;
    vec2 o = h22(c + layer * 31.0) - 0.5;
    float d = length(f - o * 0.6);
    return smoothstep(0.07, 0.0, d) * step(0.80, h21(c + 7.0 + layer));
}
float grass(vec2 s, float base, float par, float seed) {
    float x = s.x * 60.0 + scrollOffset.x * par + seed * 40.0;
    float wind = sin(time * 0.9 + x * 0.15) * 0.35;
    float blade = vnoise(vec2(x + wind * (1.0 - s.y) * 6.0, seed)) * 0.6 + vnoise(vec2(x * 3.0 + wind * 3.0, seed + 5.0)) * 0.4;
    float hill = sin(s.x * 1.7 + seed * 3.0 + scrollOffset.x * par * 0.03) * 0.03;
    float top = base + hill - blade * 0.07;
    return smoothstep(top - 0.004, top + 0.004, s.y);
}
void main() {
    vec2 s = spos();
    vec2 p = wpos(0.3);
    float y = texCoord0.y;
    vec3 sky = mix(vec3(0.34, 0.42, 0.50), vec3(0.62, 0.42, 0.20), smoothstep(0.05, 0.85, y));
    sky += (fbm(p * 0.8 + vec2(time * 0.02, 0.0)) - 0.5) * 0.10;
    // low sun
    float asp = size.x / max(size.y, 1.0);
    float sun = length(s - vec2(asp * 0.72, 0.62));
    sky += vec3(0.50, 0.28, 0.08) * smoothstep(0.45, 0.0, sun) * 0.6;
    vec3 col = sky;
    col = mix(col, vec3(0.30, 0.30, 0.14), grass(s, 0.80, 0.004, 1.0));
    col = mix(col, vec3(0.20, 0.22, 0.09), grass(s, 0.88, 0.008, 2.0));
    col = mix(col, vec3(0.10, 0.12, 0.05), grass(s, 0.96, 0.014, 3.0));
    // blizzard creeping in from the top
    float cold = smoothstep(0.75, 0.0, y);
    float flakes = snow(s, 0.0) + snow(s, 1.0) * 0.7 + snow(s, 2.0) * 0.5;
    col = mix(col, vec3(0.80, 0.86, 0.92), cold * 0.22);
    col += vec3(0.85, 0.90, 0.95) * flakes * (0.05 + 0.75 * cold);
    col *= 0.62 + 0.38 * vignette();
    fragColor = vec4(col * 0.85, 1.0);
}
