#version 330
// Dragonfall quest book background: Act 4 option B, volcanic crags in golden haze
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

float crag(float x, float seedv) {
    float a = 1.0 - abs(vnoise(vec2(x, seedv)) * 2.0 - 1.0);
    float b = 1.0 - abs(vnoise(vec2(x * 3.7, seedv + 2.0)) * 2.0 - 1.0);
    return pow(a, 1.6) * 0.7 + pow(b, 2.0) * 0.3;
}
void main() {
    vec2 s = spos();
    float y = texCoord0.y;
    float asp = size.x / max(size.y, 1.0);
    // glowing sky with rolling smoke
    vec3 col = mix(vec3(0.62, 0.30, 0.16), vec3(1.0, 0.86, 0.52), smoothstep(0.0, 0.75, y));
    float sm = fbm(vec2((s.x + scrollOffset.x * 0.0002) * 1.3 + time * 0.012, y * 2.4 - time * 0.006));
    col = mix(col, vec3(0.55, 0.26, 0.14), smoothstep(0.45, 0.75, sm) * 0.55);
    col = mix(col, vec3(1.0, 0.90, 0.62), smoothstep(0.55, 0.25, sm) * 0.25);
    // pillar of light
    float bx = abs(s.x - asp * 0.46);
    float beam = exp(-bx * bx * 55.0) * smoothstep(0.80, 0.0, y) * (0.75 + 0.25 * vnoise(vec2(s.x * 60.0, time * 0.4)));
    col += vec3(1.0, 0.93, 0.70) * beam * 0.55;
    // four ranks of crags, nearer ones darker
    for (int i = 0; i < 4; i++) {
        float fi = float(i);
        float x = (s.x + scrollOffset.x * (0.0003 + fi * 0.0004)) * (1.2 + fi * 0.5) + fi * 13.0;
        float edge = 1.0 - exp(-pow((s.x - asp * 0.46) * (1.8 - fi * 0.3), 2.0)) * (0.75 - fi * 0.15);
        float h = 0.78 + fi * 0.05 - crag(x, fi * 4.0) * (0.50 - fi * 0.06) * edge;
        float m = below(y, h);
        vec3 rock = mix(vec3(0.80, 0.50, 0.30), vec3(0.20, 0.07, 0.06), fi / 3.0);
        float face = vnoise(vec2(x * 14.0 + (y - h) * 9.0, (y - h) * 22.0));
        rock *= 0.80 + 0.35 * face;
        // lava seams on the two nearest ranks
        float seam = smoothstep(0.035, 0.0, abs(fbm(vec2(x * 5.0, (y - h) * 6.0 + fi)) - 0.5)) * step(1.5, fi) * smoothstep(0.0, 0.12, y - h);
        float pulse = 0.7 + 0.3 * sin(time * 0.8 + x * 3.0);
        rock += vec3(1.0, 0.38, 0.05) * seam * pulse * 0.9;
        col = mix(col, rock, m);
        // haze between ranks
        col = mix(col, vec3(1.0, 0.80, 0.50), m * smoothstep(0.0, 0.30, y - h) * (0.30 - fi * 0.07));
    }
    // foreground slab and embers
    float fg = 0.93 - hills((s.x + scrollOffset.x * 0.002) * 2.5, 5.0) * 0.05;
    col = mix(col, vec3(0.12, 0.04, 0.04), below(y, fg));
    col += vec3(1.0, 0.70, 0.20) * motes(s, 11.0, vec2(0.35, 0.25), 3.0, 0.84) * 0.8;
    col *= 0.60 + 0.40 * vignette();
    fragColor = vec4(col * 0.78, 1.0);
}
