#version 330
// Dragonfall quest book background: Building line, blueprint grid and gears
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

float gear(vec2 q, float r, float teeth, float ang) {
    float d = length(q);
    float a = atan(q.y, q.x) + ang;
    float tooth = smoothstep(-0.25, 0.25, sin(a * teeth));
    float outer = r * (0.86 + 0.14 * tooth);
    float line = smoothstep(0.012, 0.0, abs(d - outer));
    line = max(line, smoothstep(0.010, 0.0, abs(d - r * 0.55)));
    line = max(line, smoothstep(0.010, 0.0, abs(d - r * 0.16)));
    float spoke = smoothstep(0.02, 0.0, abs(sin(a * 3.0)) * d) * step(r * 0.16, d) * step(d, r * 0.55);
    return max(line, spoke * 0.8);
}
void main() {
    vec2 p = wpos(1.0);
    float n = fbm(p * 1.1);
    vec3 col = mix(vec3(0.05, 0.14, 0.30), vec3(0.08, 0.22, 0.42), n);
    col *= 0.94 + 0.06 * vnoise(p * 70.0);
    vec3 ink = vec3(0.78, 0.88, 1.0);
    vec2 g1 = abs(fract(p * 4.0) - 0.5);
    vec2 g2 = abs(fract(p * 0.8) - 0.5);
    col = mix(col, ink, smoothstep(0.03, 0.0, min(g1.x, g1.y)) * 0.07);
    col = mix(col, ink, smoothstep(0.006, 0.0, min(g2.x, g2.y)) * 0.22);
    // gears on a coarse lattice, neighbours turn opposite ways
    vec2 gp = p * 0.55;
    vec2 c = floor(gp);
    vec2 f = fract(gp) - 0.5;
    float pick = h21(c + 11.0);
    float dir = mod(c.x + c.y, 2.0) * 2.0 - 1.0;
    float r = 0.26 + 0.12 * h21(c + 2.0);
    float teeth = floor(8.0 + 8.0 * h21(c + 5.0));
    float gm = gear(f - (h22(c) - 0.5) * 0.15, r, teeth, dir * time * 0.25) * step(0.45, pick);
    col = mix(col, ink, gm * 0.55);
    // dimension line with ticks
    float dl = smoothstep(0.006, 0.0, abs(fract(p.y * 0.4 + 0.25) - 0.5) * 2.5);
    float tick = step(0.9, fract(p.x * 4.0)) * smoothstep(0.05, 0.0, abs(fract(p.y * 0.4 + 0.25) - 0.5) * 2.5);
    col = mix(col, ink, (dl * 0.25 + tick * 0.25));
    col *= 0.55 + 0.45 * vignette();
    fragColor = vec4(col, 1.0);
}
