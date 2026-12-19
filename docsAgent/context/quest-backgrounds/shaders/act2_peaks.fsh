#version 330
// Dragonfall quest book background: Act 2 option D, snow peaks above a green valley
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

vec3 mountain(vec2 s, float y, float h, float x, vec3 rock, float snowline) {
    float slope = peaks(x + 0.02, 5.0) - peaks(x - 0.02, 5.0);
    float lit = 0.75 + 0.9 * clamp(slope * 4.0, -0.3, 0.3);
    float depth = y - h;
    float streak = vnoise(vec2(x * 30.0 + depth * 12.0, depth * 26.0));
    float snow = smoothstep(snowline, snowline - 0.10, y + streak * 0.10) * smoothstep(0.35, 0.60, streak + (snowline - y) * 2.0);
    vec3 c = rock * lit * (0.85 + 0.3 * streak);
    return mix(c, vec3(0.93, 0.96, 1.0) * (0.75 + 0.35 * lit), snow);
}
void main() {
    vec2 s = spos();
    float y = texCoord0.y;
    float asp = size.x / max(size.y, 1.0);
    vec3 col = mix(vec3(0.16, 0.40, 0.78), vec3(0.62, 0.80, 0.95), smoothstep(0.0, 0.55, y));
    float cl = cloudLayer(s, 0.9, 0.005, 0.0002);
    float cl2 = cloudLayer(s + 3.0, 1.7, 0.009, 0.0003);
    col = mix(col, vec3(1.0, 1.0, 0.98), cl * 0.9 * smoothstep(0.60, 0.10, y));
    col = mix(col, vec3(0.85, 0.90, 0.97), cl2 * 0.5 * smoothstep(0.55, 0.20, y));
    // far range
    float x1 = (s.x + scrollOffset.x * 0.0003) * 1.1;
    float h1 = 0.52 - peaks(x1 + 7.0, 5.0) * 0.20;
    col = mix(col, mountain(s, y, h1, x1 + 7.0, vec3(0.50, 0.60, 0.78), 0.46) , below(y, h1) * 0.85);
    // main massif, tallest near the middle
    float x2 = (s.x + scrollOffset.x * 0.0006) * 0.85;
    float mid = exp(-pow((s.x - asp * 0.45) * 1.5, 2.0));
    float h2 = 0.60 - peaks(x2, 5.0) * (0.20 + 0.26 * mid) - mid * 0.08;
    col = mix(col, mountain(s, y, h2, x2, vec3(0.36, 0.42, 0.58), 0.42), below(y, h2));
    col = mix(col, vec3(0.75, 0.86, 0.95), smoothstep(0.50, 0.66, y) * (1.0 - below(y, 0.66)) * 0.35);
    // valley floor and river glint
    float h3 = 0.66 - hills(x2 * 2.4, 3.0) * 0.04;
    vec3 valley = mix(vec3(0.38, 0.58, 0.30), vec3(0.55, 0.70, 0.30), vnoise(s * vec2(14.0, 40.0)));
    col = mix(col, valley, below(y, h3));
    float rv = abs(s.x - asp * 0.52 - sin(y * 22.0) * 0.06 - (y - 0.70) * 0.5);
    float rw = 0.012 + max(y - 0.70, 0.0) * 0.25;
    float river = smoothstep(rw, rw * 0.6, rv) * step(0.69, y);
    col = mix(col, vec3(0.70, 0.86, 0.95) * (0.85 + 0.15 * sin(y * 200.0 - time * 2.0)), river * 0.8);
    // dark pines on the right, grass in front
    float tx = (s.x + scrollOffset.x * 0.0012) * 40.0;
    float pine = 0.80 - abs(fract(tx) - 0.5) * 0.10 * step(0.3, h21(vec2(floor(tx), 2.0))) - smoothstep(asp * 0.55, asp, s.x) * 0.22 + 0.10;
    col = mix(col, vec3(0.10, 0.22, 0.16), below(y, pine) * smoothstep(asp * 0.60, asp * 0.75, s.x));
    float g = grassEdge(s, 0.95, 0.04, 70.0, 0.002);
    col = mix(col, vec3(0.14, 0.30, 0.12), below(y, g));
    // birds
    col = mix(col, vec3(0.95), motes(s, 9.0, vec2(0.25, 0.02), 4.0, 0.93) * 0.6 * smoothstep(0.5, 0.2, y));
    col *= 0.62 + 0.38 * vignette();
    fragColor = vec4(col * 0.80, 1.0);
}
