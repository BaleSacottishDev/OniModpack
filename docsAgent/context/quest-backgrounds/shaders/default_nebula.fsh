#version 330
// Dragonfall quest book background: Other chapters option B, dust nebula with a glowing rim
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

float starField(vec2 p, float seedv, float thresh) {
    vec2 c = floor(p);
    vec2 f = fract(p) - 0.5;
    float r = h21(c + seedv);
    float tw = 0.65 + 0.35 * sin(time * (0.6 + r * 1.5) + r * 60.0);
    return smoothstep(0.045 + r * 0.03, 0.0, length(f - (h22(c + seedv + 2.0) - 0.5) * 0.8)) * step(thresh, r) * tw;
}
void main() {
    vec2 p = wpos(0.7);
    vec2 pf = wpos(0.3);
    float y = texCoord0.y;
    // dust body: a ragged ridge across the lower half, drifting very slowly
    vec2 q = p * 0.75 + vec2(time * 0.004, 0.0);
    vec2 warp = vec2(fbm(q * 1.3 + 3.0), fbm(q * 1.3 + 11.0)) - 0.5;
    float n = fbm(q + warp * 1.1) * 0.65 + fbm(q * 2.6 + warp * 2.0 + 7.0) * 0.35;
    float h = n + (y - 0.50) * 1.15 + (fbm(vec2(q.x * 0.6, 2.0)) - 0.5) * 0.5;
    float dust = smoothstep(0.50, 0.58, h);
    float rim = smoothstep(0.10, 0.0, abs(h - 0.52));
    float behind = smoothstep(0.52, 0.10, h) * smoothstep(-0.25, 0.45, h);
    // deep space
    vec3 col = vec3(0.012, 0.022, 0.050);
    col += vec3(0.05, 0.20, 0.42) * behind * (0.5 + 0.9 * fbm(pf * 1.8 + 5.0));
    col += vec3(0.10, 0.45, 0.70) * pow(behind, 3.0) * 0.5;
    float st = starField(pf * 9.0, 0.0, 0.60) + starField(wpos(0.5) * 16.0, 20.0, 0.70) * 0.7;
    col += vec3(0.85, 0.92, 1.0) * st * (1.0 - dust * 0.75);
    // lit edge of the dust and its dark body
    vec3 body = mix(vec3(0.030, 0.035, 0.060), vec3(0.10, 0.07, 0.06), fbm(q * 3.0 + 1.0));
    col = mix(col, body, dust * 0.92);
    col += vec3(1.00, 0.52, 0.10) * rim * (0.55 + 0.45 * fbm(q * 5.0)) * 0.85;
    col += vec3(1.00, 0.80, 0.45) * pow(rim, 5.0) * 0.5;
    col += vec3(0.45, 0.18, 0.04) * smoothstep(0.30, 0.0, abs(h - 0.60)) * dust * 0.5;
    // a few warm stars inside the dust
    col += vec3(1.0, 0.7, 0.4) * starField(p * 6.0, 40.0, 0.90) * dust * 0.6;
    col *= 0.50 + 0.50 * vignette();
    fragColor = vec4(col, 1.0);
}
