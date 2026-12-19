#version 330
// Dragonfall quest book background: Act 5 option D, dragon above a castle at sunset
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

float wingTop(float ax, float flap) {
    float u = clamp(ax / 0.86, 0.0, 1.0);
    return -0.02 - (0.30 + flap) * sin(u * 2.3) * (1.0 - u * 0.25);
}
void main() {
    vec2 s = spos();
    float y = texCoord0.y;
    float asp = size.x / max(size.y, 1.0);
    // sunset sky
    vec3 col = mix(vec3(0.30, 0.26, 0.42), vec3(1.0, 0.62, 0.30), smoothstep(0.0, 0.70, y));
    float cl = cloudLayer(s, 1.0, 0.006, 0.0002);
    col = mix(col, mix(vec3(0.55, 0.36, 0.44), vec3(1.0, 0.76, 0.48), smoothstep(0.1, 0.6, y)), cl * 0.75);
    float sun = length(s - vec2(asp * 0.50, 0.62));
    col += vec3(1.0, 0.70, 0.30) * smoothstep(0.75, 0.0, sun) * 0.40;
    float px = s.x + scrollOffset.x * 0.0003;
    float h1 = 0.72 - peaks(px * 1.2 + 3.0, 2.0) * 0.16;
    col = mix(col, vec3(0.52, 0.30, 0.34), below(y, h1) * 0.85);
    // dragon, centred, wings beating slowly
    vec2 e = s - vec2(asp * 0.50 - scrollOffset.x * 0.0005, 0.36);
    float flap = sin(time * 0.7) * 0.035;
    float ax = abs(e.x);
    float top = wingTop(ax, flap);
    float u = clamp(ax / 0.86, 0.0, 1.0);
    float chord = 0.40 * pow(1.0 - u, 0.55) + 0.02;
    float scallop = abs(sin(u * 3.14159 * 3.5)) * 0.075 * (1.0 - u * 0.5);
    float bot = top + chord - scallop;
    float wing = smoothstep(top - 0.004, top + 0.004, e.y) * smoothstep(bot + 0.004, bot - 0.004, e.y) * step(0.05, ax) * step(ax, 0.86);
    // wing fingers radiate from the wrist
    vec2 wrist = vec2(0.46, wingTop(0.46, flap));
    vec2 ew = vec2(ax, e.y) - wrist;
    float fa = atan(ew.y, ew.x);
    float finger = smoothstep(0.035, 0.0, abs(sin(fa * 3.2 + 0.4))) * step(0.0, ew.y) ;
    float arm = smoothstep(0.022, 0.012, seg(vec2(ax, e.y), vec2(0.05, 0.02), wrist));
    arm = max(arm, smoothstep(0.016, 0.008, e.y - top) * step(top, e.y) * step(0.05, ax) * step(ax, 0.86));
    vec3 membrane = mix(vec3(0.62, 0.16, 0.10), vec3(0.95, 0.42, 0.18), smoothstep(0.5, 0.0, sun) * 0.6);
    membrane *= 1.0 - finger * 0.45;
    col = mix(col, membrane, wing * 0.92);
    col = mix(col, vec3(0.20, 0.05, 0.05), arm * step(ax, 0.86));
    // body, neck, head, horns, tail
    float body = smoothstep(0.005, -0.005, length((e - vec2(0.0, 0.10)) / vec2(0.105, 0.19)) - 1.0);
    float neck = smoothstep(0.048, 0.040, seg(e, vec2(0.0, -0.02), vec2(0.07, -0.17)));
    float head = smoothstep(0.005, -0.005, length((e - vec2(0.115, -0.185)) / vec2(0.070, 0.036)) - 1.0);
    float horn = smoothstep(0.012, 0.006, seg(e, vec2(0.07, -0.20), vec2(0.00, -0.28))) + smoothstep(0.010, 0.005, seg(e, vec2(0.09, -0.21), vec2(0.04, -0.30)));
    float tailY = 0.26 + sin(e.x * 7.0) * 0.05 + e.x * 0.25;
    float tail = smoothstep(0.03 * (1.0 - smoothstep(0.0, 0.55, e.x)) + 0.004, 0.0, abs(e.y - tailY)) * step(0.0, e.x) * step(e.x, 0.55);
    float dragon = clamp(body + neck + head + horn + tail, 0.0, 1.0);
    vec3 hide = vec3(0.30, 0.07, 0.06) + vec3(0.35, 0.12, 0.06) * smoothstep(0.0, -0.10, e.x) * 0.6;
    hide *= 0.8 + 0.4 * vnoise(e * 60.0);
    col = mix(col, hide, dragon);
    col += vec3(1.0, 0.8, 0.3) * smoothstep(0.008, 0.003, length(e - vec2(0.135, -0.192)));
    // castle
    vec2 k = s - vec2(asp * 0.50 - scrollOffset.x * 0.0007, 0.0);
    float tcell = floor(k.x * 14.0);
    float tf = fract(k.x * 14.0) - 0.5;
    float th = h21(vec2(tcell, 3.0));
    float env = smoothstep(0.40, 0.20, abs(k.x));
    float wallTop = 0.80 - 0.10 * env;
    float crenel = step(0.0, sin(k.x * 240.0)) * 0.010;
    float towerTop = wallTop - (0.05 + th * 0.16) * env - max(0.22 - abs(tf), 0.0) * 0.45 * step(0.5, th);
    float tw = step(abs(tf), 0.24) * step(0.35, th);
    float castle = max(below(y, wallTop - crenel) , tw * below(y, towerTop)) * step(abs(k.x), 0.42);
    vec3 stone = mix(vec3(0.42, 0.26, 0.22), vec3(0.85, 0.55, 0.32), smoothstep(-0.3, 0.3, k.x) * 0.5);
    float lit = step(0.975, h21(floor(vec2(k.x * 90.0, y * 60.0)))) * step(wallTop + 0.01, y);
    col = mix(col, stone * (0.8 + 0.25 * vnoise(s * 80.0)), castle);
    col += vec3(1.0, 0.75, 0.3) * lit * castle * 0.5;
    // dark foreground
    float fg = 0.90 - hills((s.x + scrollOffset.x * 0.002) * 2.0, 5.0) * 0.07;
    col = mix(col, vec3(0.10, 0.05, 0.06), below(y, fg));
    col += vec3(1.0, 0.6, 0.2) * motes(s, 12.0, vec2(0.15, 0.20), 3.0, 0.88) * 0.5;
    col *= 0.60 + 0.40 * vignette();
    fragColor = vec4(col * 0.80, 1.0);
}
