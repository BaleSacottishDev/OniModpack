#version 330
// Dragonfall quest book background: Act 3 option B, windmill on an autumn hill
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

float sail(vec2 q) {
    // one sail along +x, lattice frame
    float inside = step(0.03, q.x) * step(q.x, 0.27) * step(0.0, q.y) * step(q.y, 0.055);
    float spar = smoothstep(0.006, 0.003, abs(q.y)) * step(0.0, q.x) * step(q.x, 0.28);
    vec2 g = abs(fract(vec2(q.x * 26.0, q.y * 54.0)) - 0.5);
    float lattice = smoothstep(0.34, 0.42, max(g.x, g.y));
    return max(spar, inside * (0.45 + 0.55 * lattice));
}
void main() {
    vec2 s = spos();
    float y = texCoord0.y;
    float asp = size.x / max(size.y, 1.0);
    vec3 col = mix(vec3(0.55, 0.66, 0.74), vec3(0.98, 0.88, 0.70), smoothstep(0.0, 0.65, y));
    float cl = cloudLayer(s, 0.8, 0.006, 0.0002);
    vec3 cc = mix(vec3(1.0, 0.95, 0.82), vec3(0.93, 0.74, 0.55), smoothstep(0.1, 0.6, y));
    col = mix(col, cc, cl * 0.9 * smoothstep(0.66, 0.15, y));
    float px = s.x + scrollOffset.x * 0.0004;
    // distant orange woods
    float h1 = 0.62 - hills(px * 2.2, 2.0) * 0.07 - vnoise(vec2(px * 30.0, 4.0)) * 0.02;
    col = mix(col, vec3(0.86, 0.56, 0.30), below(y, h1) * 0.85);
    // the hill with the mill
    float hx = s.x + scrollOffset.x * 0.0008;
    float cxm = asp * 0.40;
    float hill = 0.72 - exp(-pow((hx - cxm) * 2.2, 2.0)) * 0.16 - hills(hx * 1.5, 6.0) * 0.04;
    // mill: tower, cap, sails
    vec2 c = vec2(cxm - scrollOffset.x * 0.0008, 0.36);
    vec2 e = s - c;
    float hw = 0.040 + max(e.y, 0.0) * 0.16;
    float tower = step(abs(e.x), hw) * step(-0.01, e.y) * step(e.y, 0.30);
    vec3 tcol = mix(vec3(0.96, 0.92, 0.84), vec3(0.72, 0.62, 0.56), smoothstep(-hw, hw, e.x));
    float win = step(abs(e.x), 0.008) * step(abs(e.y - 0.09), 0.018) + step(abs(e.x), 0.008) * step(abs(e.y - 0.19), 0.018);
    tcol = mix(tcol, vec3(0.30, 0.20, 0.18), min(win, 1.0));
    float cap = smoothstep(0.052, 0.048, length(e * vec2(1.0, 1.5) - vec2(0.0, -0.005))) * step(e.y, 0.012);
    col = mix(col, tcol, tower * (1.0 - below(y, hill)));
    col = mix(col, vec3(0.34, 0.22, 0.20), cap);
    float ang = time * 0.25;
    float sl = 0.0;
    for (int i = 0; i < 4; i++) {
        float a = ang + float(i) * 1.5708;
        vec2 q = vec2(cos(a) * e.x + sin(a) * e.y, -sin(a) * e.x + cos(a) * e.y);
        sl = max(sl, sail(q));
    }
    col = mix(col, vec3(0.50, 0.33, 0.24), sl * 0.92);
    col = mix(col, vec3(0.25, 0.16, 0.14), smoothstep(0.014, 0.010, length(e)));
    // hill and fields
    vec3 field = mix(vec3(0.95, 0.74, 0.36), vec3(0.88, 0.52, 0.22), vnoise(vec2(hx * 6.0, y * 30.0)));
    field = mix(field, vec3(1.0, 0.93, 0.70), smoothstep(0.55, 0.8, vnoise(vec2(hx * 3.0 + y * 4.0, y * 9.0))) * 0.5);
    col = mix(col, field, below(y, hill));
    // autumn trees
    float tx = hx * 7.0;
    vec2 tc = vec2(floor(tx), 0.0);
    float tr = h21(tc + 9.0);
    vec2 tq = vec2(fract(tx) - 0.5, (y - (0.66 + tr * 0.06)) * 7.0);
    float crown = smoothstep(0.42, 0.36, length(tq * vec2(1.0, 1.3)) + vnoise(vec2(tx * 9.0, y * 60.0)) * 0.12) * step(0.55, tr) * (1.0 - smoothstep(cxm - 0.25, cxm - 0.15, hx) * smoothstep(cxm + 0.25, cxm + 0.15, hx));
    col = mix(col, mix(vec3(0.90, 0.42, 0.14), vec3(0.98, 0.66, 0.24), vnoise(s * 50.0)), crown);
    // foreground: darker orange grass and poppies
    float g = grassEdge(s, 0.93, 0.05, 70.0, 0.002);
    col = mix(col, vec3(0.50, 0.26, 0.12), below(y, g));
    col = mix(col, vec3(0.92, 0.25, 0.10), motes(s + vec2(scrollOffset.x * 0.00002, 0.0), 22.0, vec2(0.0, 0.0), 2.0, 0.80) * step(0.86, y));
    // leaves on the wind
    col = mix(col, vec3(0.90, 0.40, 0.12), motes(s, 13.0, vec2(0.55, 0.12), 6.0, 0.86) * 0.8);
    col *= 0.62 + 0.38 * vignette();
    fragColor = vec4(col * 0.78, 1.0);
}
