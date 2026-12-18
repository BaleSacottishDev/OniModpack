#version 330
// Dragonfall quest book background: Building line option B, ruined aqueduct on a green hill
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
    vec3 col = mix(vec3(0.18, 0.42, 0.80), vec3(0.62, 0.80, 0.95), smoothstep(0.0, 0.6, y));
    float cl = cloudLayer(s, 0.9, 0.005, 0.0002);
    col = mix(col, vec3(1.0, 1.0, 0.98), cl * 0.9 * smoothstep(0.62, 0.10, y));
    float px = s.x + scrollOffset.x * 0.0003;
    float h1 = 0.60 - peaks(px * 1.1 + 2.0, 3.0) * 0.18;
    col = mix(col, vec3(0.50, 0.64, 0.78), below(y, h1) * 0.85);
    float h2 = 0.64 - hills(px * 1.7, 6.0) * 0.10;
    col = mix(col, vec3(0.40, 0.60, 0.40), below(y, h2));
    // aqueduct with simple perspective: smaller toward the left
    float ox = scrollOffset.x * 0.0007;
    float x0 = asp * 0.30 - ox;
    float x1 = asp * 0.74 - ox;
    float ux = (s.x - x0) / (x1 - x0);
    float sc = mix(0.45, 1.0, clamp(ux, 0.0, 1.0));
    float gy = 0.68;
    float yy = (gy - y) / sc;
    float ax = (ux * ux * 0.5 + ux * 0.5) * 9.0;
    float cell = floor(ax);
    float fx = fract(ax) - 0.5;
    float r = h21(vec2(cell, 7.0));
    float deckTop = 0.26 - vnoise(vec2(ax * 3.0, 1.0)) * 0.03 - step(r, 0.25) * 0.12 * smoothstep(0.5, 0.2, abs(fx));
    float hole = step(abs(fx), 0.30) * step(yy, 0.15 + sqrt(max(0.09 - fx * fx, 0.0)) * 0.25);
    float bridge = step(0.0, ux) * step(ux, 1.0) * step(0.0, yy) * step(yy, deckTop) * (1.0 - hole);
    vec3 stone = mix(vec3(0.80, 0.74, 0.62), vec3(0.55, 0.50, 0.44), smoothstep(0.0, 0.3, abs(fx)) * 0.6 + vnoise(s * 60.0) * 0.3);
    stone = mix(stone, vec3(0.36, 0.52, 0.24), smoothstep(0.55, 0.75, fbm(s * 9.0)) * 0.7);
    col = mix(col, stone, bridge);
    // tall ruined tower on the right
    vec2 e = s - vec2(asp * 0.80 - scrollOffset.x * 0.0009, 0.0);
    float tier = step(0.46, y) * 0.018 + step(0.58, y) * 0.022;
    float tw = 0.050 + tier;
    float towerTop = 0.20 + step(0.0, e.x) * 0.02;
    float tower = step(abs(e.x), tw) * step(towerTop, y) * step(y, 0.74);
    float dome = smoothstep(0.005, -0.005, length((e - vec2(0.0, 0.20)) / vec2(0.040, 0.060)) - 1.0) * step(y, 0.20);
    float spike = step(abs(e.x), 0.004) * step(0.10, y) * step(y, 0.16);
    float archw = step(abs(e.x), 0.018) * (step(abs(y - 0.30), 0.035) + step(abs(y - 0.52), 0.04));
    vec3 tstone = mix(vec3(0.86, 0.78, 0.62), vec3(0.50, 0.46, 0.42), smoothstep(-tw, tw, e.x));
    tstone *= 0.85 + 0.3 * vnoise(s * vec2(70.0, 40.0));
    tstone = mix(tstone, vec3(0.34, 0.50, 0.22), smoothstep(0.50, 0.70, fbm(s * 8.0 + 4.0)) * 0.75);
    tstone = mix(tstone, vec3(0.20, 0.20, 0.24), min(archw, 1.0));
    col = mix(col, tstone, tower);
    col = mix(col, vec3(0.34, 0.46, 0.38), max(dome, spike));
    // meadow
    float h3 = 0.69 - hills((s.x + scrollOffset.x * 0.001) * 1.4, 9.0) * 0.07 + s.x / asp * 0.05;
    vec3 grass = mix(vec3(0.44, 0.66, 0.22), vec3(0.62, 0.78, 0.28), vnoise(s * vec2(24.0, 60.0)));
    grass = mix(grass, vec3(0.80, 0.86, 0.40), smoothstep(0.5, 0.8, vnoise(vec2(s.x * 3.0 + y * 3.0, y * 8.0))) * 0.4);
    col = mix(col, grass, below(y, h3));
    // fallen blocks
    vec2 rc = floor(s * vec2(4.0, 8.0));
    vec2 rf = fract(s * vec2(4.0, 8.0)) - 0.5;
    vec2 ro = (h22(rc) - 0.5) * 0.5;
    float blockm = step(abs(rf.x - ro.x), 0.16) * step(abs(rf.y - ro.y), 0.14) * step(0.70, h21(rc + 5.0)) * step(0.76, y);
    col = mix(col, vec3(0.62, 0.60, 0.56) * (0.75 + 0.5 * (0.5 - rf.y)), blockm);
    // front grass and small white flowers
    float g = grassEdge(s, 0.95, 0.045, 80.0, 0.002);
    col = mix(col, vec3(0.16, 0.34, 0.10), below(y, g));
    col = mix(col, vec3(0.98, 0.96, 1.0), motes(s + vec2(scrollOffset.x * 0.00002, 0.0), 26.0, vec2(0.0, 0.0), 2.0, 0.82) * step(0.88, y));
    col *= 0.62 + 0.38 * vignette();
    fragColor = vec4(col * 0.80, 1.0);
}
