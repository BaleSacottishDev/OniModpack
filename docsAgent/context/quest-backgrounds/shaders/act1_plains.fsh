#version 330
// Dragonfall quest book background: Act 1 option B, green plains under a lone spire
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

float cloudLayer(vec2 s, float scale, float speed, float par) {
    vec2 q = vec2((s.x + scrollOffset.x * par) * scale + time * speed, s.y * scale * 2.2);
    float n = fbm(q) * 0.6 + fbm(q * 2.3 + 4.0) * 0.4;
    return smoothstep(0.42, 0.60, n);
}
float peaks(float x, float seedv) {
    float a = 1.0 - abs(vnoise(vec2(x, seedv)) * 2.0 - 1.0);
    float b = 1.0 - abs(vnoise(vec2(x * 2.9, seedv + 3.0)) * 2.0 - 1.0);
    float c = vnoise(vec2(x * 9.0, seedv + 7.0));
    return a * 0.60 + b * 0.28 + c * 0.12;
}
float hills(float x, float seedv) {
    return vnoise(vec2(x, seedv)) * 0.7 + vnoise(vec2(x * 3.1, seedv + 2.0)) * 0.3;
}
float grassEdge(vec2 s, float base, float amp, float freq, float par) {
    float gx = (s.x + scrollOffset.x * par) * freq;
    float wind = sin(time * 1.2 + s.x * 4.0) * 0.5;
    return base - vnoise(vec2(gx + wind, 3.0)) * amp - vnoise(vec2(gx * 0.15, 8.0)) * amp;
}
float below(float y, float h) {
    return smoothstep(h - 0.003, h + 0.003, y);
}
float seg(vec2 p, vec2 a, vec2 b) {
    vec2 pa = p - a;
    vec2 ba = b - a;
    float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);
    return length(pa - ba * h);
}
float motes(vec2 s, float sc, vec2 vel, float seedv, float thresh) {
    vec2 q = s * sc + vel * time;
    vec2 c = floor(q);
    vec2 f = fract(q) - 0.5;
    return smoothstep(0.06, 0.0, length(f - (h22(c + seedv) - 0.5) * 0.7)) * step(thresh, h21(c + seedv + 3.0));
}

void main() {
    vec2 s = spos();
    float y = texCoord0.y;
    float asp = size.x / max(size.y, 1.0);
    vec3 col = mix(vec3(0.28, 0.58, 0.70), vec3(0.72, 0.90, 0.88), smoothstep(0.0, 0.6, y));
    float cl = cloudLayer(s, 1.1, 0.006, 0.0002);
    col = mix(col, vec3(0.97, 0.98, 0.96), cl * 0.85 * smoothstep(0.62, 0.15, y));
    float px = s.x + scrollOffset.x * 0.0003;
    float h1 = 0.57 - peaks(px * 1.3, 1.0) * 0.10;
    col = mix(col, vec3(0.62, 0.80, 0.80), below(y, h1) * 0.9);
    // the spire
    float dx = s.x + scrollOffset.x * 0.0006 - asp * 0.58;
    float sp = exp(-abs(dx) * 10.0) * 0.30 + exp(-abs(dx) * 2.4) * 0.17 + exp(-abs(dx - 0.20) * 16.0) * 0.10 + exp(-abs(dx + 0.12) * 22.0) * 0.07;
    sp += (vnoise(vec2(dx * 45.0, 2.0)) - 0.5) * 0.035 * exp(-abs(dx) * 3.0);
    float h2 = 0.63 - sp;
    float alt = clamp((0.63 - y) / 0.5, 0.0, 1.0);
    vec3 rock = mix(vec3(0.44, 0.64, 0.30), vec3(0.27, 0.37, 0.38), smoothstep(0.12, 0.40, alt));
    rock *= 0.85 + 0.30 * vnoise(vec2(dx * 30.0, y * 40.0));
    rock *= 1.0 - 0.22 * smoothstep(-0.02, 0.04, dx);
    col = mix(col, rock, below(y, h2));
    col = mix(col, vec3(0.82, 0.93, 0.86), smoothstep(0.48, 0.64, y) * (1.0 - below(y, 0.66)) * 0.30);
    // rolling meadows
    float h3 = 0.67 - hills(px * 2.0 + 3.0, 4.0) * 0.06;
    col = mix(col, vec3(0.50, 0.72, 0.30), below(y, h3));
    float h4 = 0.77 - hills((s.x + scrollOffset.x * 0.001) * 1.6, 9.0) * 0.08;
    vec3 g4 = mix(vec3(0.64, 0.80, 0.26), vec3(0.42, 0.66, 0.20), vnoise(s * vec2(30.0, 60.0)));
    col = mix(col, g4, below(y, h4));
    // pale footpath
    float pathx = asp * 0.47 + sin(y * 13.0) * 0.35 * (y - 0.62);
    float pw = max(y - 0.72, 0.0) * 0.28;
    col = mix(col, vec3(0.88, 0.89, 0.74), smoothstep(pw, pw * 0.5, abs(s.x - pathx)) * step(0.775, y) * 0.55);
    // grey stones
    vec2 rc = floor(s * vec2(5.0, 9.0));
    vec2 rf = fract(s * vec2(5.0, 9.0)) - 0.5;
    float stone = smoothstep(0.20, 0.17, length((rf - (h22(rc) - 0.5) * 0.5) * vec2(1.0, 1.7))) * step(0.72, h21(rc + 5.0)) * step(0.80, y);
    col = mix(col, vec3(0.62, 0.64, 0.60) * (0.8 + 0.3 * rf.y), stone);
    // foreground grass, swaying
    float g = grassEdge(s, 0.95, 0.045, 80.0, 0.002);
    col = mix(col, vec3(0.22, 0.42, 0.12), below(y, g));
    col *= 0.62 + 0.38 * vignette();
    fragColor = vec4(col * 0.80, 1.0);
}
