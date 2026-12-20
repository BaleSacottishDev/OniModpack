#version 330
// Dragonfall quest book background: Act 1, old parchment map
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

float compass(vec2 q) {
    float r = length(q);
    float a = atan(q.y, q.x);
    float star = cos(a * 4.0) * 0.5 + 0.5;
    float star2 = cos(a * 4.0 + 3.14159) * 0.5 + 0.5;
    float m = smoothstep(0.004, 0.0, r - (0.03 + 0.14 * pow(star, 10.0)));
    m = max(m, 0.6 * smoothstep(0.004, 0.0, r - (0.03 + 0.07 * pow(star2, 10.0))));
    m = max(m, smoothstep(0.006, 0.0, abs(r - 0.19)));
    m = max(m, 0.7 * smoothstep(0.004, 0.0, abs(r - 0.21)));
    return m;
}
void main() {
    vec2 p = wpos(1.0);
    float stain = fbm(p * 0.9);
    float grain = vnoise(p * 60.0);
    vec3 paper = mix(vec3(0.30, 0.22, 0.12), vec3(0.46, 0.36, 0.21), stain);
    paper *= 0.92 + 0.08 * grain;
    // contour lines of an imaginary land
    float land = fbm(p * 0.55 + vec2(4.0, 1.5));
    float lines = abs(fract(land * 9.0) - 0.5);
    float contour = smoothstep(0.06, 0.0, lines) * smoothstep(0.42, 0.52, land);
    float coast = smoothstep(0.012, 0.0, abs(land - 0.47));
    vec3 col = mix(paper, paper * vec3(0.80, 0.86, 0.92), smoothstep(0.47, 0.44, land) * 0.5);
    col = mix(col, vec3(0.16, 0.10, 0.05), contour * 0.35 + coast * 0.6);
    // survey grid
    vec2 g = abs(fract(p * 0.5) - 0.5);
    col = mix(col, vec3(0.18, 0.12, 0.06), smoothstep(0.008, 0.0, min(g.x, g.y)) * 0.25);
    // dotted travel route that creeps forward
    float ry = p.y - (sin(p.x * 0.8) * 0.6 + sin(p.x * 0.23 + 1.0) * 1.3);
    float dash = step(0.5, fract(p.x * 3.0 - time * 0.15));
    col = mix(col, vec3(0.45, 0.10, 0.06), smoothstep(0.03, 0.01, abs(ry)) * dash * 0.8);
    // compass rose fixed to the lower right corner of the screen
    vec2 s = spos();
    float asp = size.x / max(size.y, 1.0);
    vec2 q = s - vec2(asp - 0.30, 0.72);
    float sway = sin(time * 0.4) * 0.05;
    q = mat2(cos(sway), -sin(sway), sin(sway), cos(sway)) * q;
    col = mix(col, vec3(0.20, 0.12, 0.05), compass(q) * 0.55);
    col *= 0.70 + 0.30 * vignette();
    fragColor = vec4(col, 1.0);
}
