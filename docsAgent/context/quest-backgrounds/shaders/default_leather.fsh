#version 330
// Dragonfall quest book background: Other chapters, dark tooled leather with a claw seal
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

float seal(vec2 q) {
    float r = length(q);
    float m = smoothstep(0.012, 0.0, abs(r - 0.34));
    m = max(m, smoothstep(0.008, 0.0, abs(r - 0.30)));
    // three claw slashes
    for (int i = -1; i <= 1; i++) {
        float fi = float(i);
        vec2 s = q - vec2(fi * 0.10, 0.0);
        float curve = s.x - (s.y * s.y) * 0.9 - fi * 0.03;
        float len = smoothstep(0.22, 0.16, abs(s.y + fi * 0.02));
        float w = 0.022 * (1.0 - smoothstep(-0.2, 0.22, s.y) * 0.7);
        m = max(m, smoothstep(w, w * 0.4, abs(curve)) * len);
    }
    return m;
}
void main() {
    vec2 p = wpos(1.0);
    float grain = fbm(p * 5.0) * 0.6 + vnoise(p * 45.0) * 0.4;
    float blot = fbm(p * 0.7 + 3.0);
    vec3 col = mix(vec3(0.085, 0.045, 0.030), vec3(0.17, 0.09, 0.055), blot);
    col *= 0.78 + 0.30 * grain;
    // tooled diamond lattice
    vec2 d = vec2(p.x + p.y, p.x - p.y) * 1.2;
    vec2 g = abs(fract(d) - 0.5);
    float groove = smoothstep(0.035, 0.0, min(g.x, g.y));
    col *= 1.0 - groove * 0.35;
    col += vec3(0.30, 0.20, 0.08) * smoothstep(0.06, 0.035, min(g.x, g.y)) * (1.0 - groove) * 0.10;
    // studs at lattice crossings
    float stud = smoothstep(0.07, 0.04, length(g));
    col = mix(col, vec3(0.55, 0.40, 0.16), stud * 0.6);
    // embossed claw seal every few cells, with a slow gold sheen
    vec2 sp = p * 0.42;
    vec2 sf = fract(sp) - 0.5;
    float sl = seal(sf * 1.25);
    float sheen = 0.55 + 0.45 * sin(time * 0.5 + p.x * 0.8 + p.y * 0.5);
    col = mix(col, vec3(0.62, 0.45, 0.17) * (0.6 + 0.5 * sheen), sl * 0.55);
    col *= 0.50 + 0.50 * vignette();
    fragColor = vec4(col, 1.0);
}
