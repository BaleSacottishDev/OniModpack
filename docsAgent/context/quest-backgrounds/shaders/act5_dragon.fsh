#version 330
// Dragonfall quest book background: Act 5, dragon scales in fire, ice and lightning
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

void main() {
    vec2 p = wpos(1.0);
    // overlapping scale rows
    vec2 q = p * vec2(3.2, 4.2);
    float row = floor(q.y);
    q.x += mod(row, 2.0) * 0.5;
    vec2 c = vec2(floor(q.x), row);
    vec2 f = fract(q) - vec2(0.5, 0.0);
    float d = length(f * vec2(1.0, 0.62));
    float rim = smoothstep(0.62, 0.57, d);
    float shade = smoothstep(0.0, 0.62, d);
    float ridge = smoothstep(0.03, 0.0, abs(f.x)) * (1.0 - f.y) * 0.25;
    // which dragon owns this region: slow drifting bands
    float region = fbm(p * 0.22 + vec2(time * 0.01, 0.0)) * 3.0 + time * 0.02;
    float k = fract(region / 3.0) * 3.0;
    vec3 fire = vec3(0.62, 0.17, 0.05);
    vec3 ice = vec3(0.16, 0.42, 0.58);
    vec3 bolt = vec3(0.36, 0.20, 0.55);
    vec3 base = mix(fire, ice, smoothstep(0.8, 1.2, k));
    base = mix(base, bolt, smoothstep(1.8, 2.2, k));
    base = mix(base, fire, smoothstep(2.8, 3.0, k));
    float var = h21(c);
    vec3 col = base * (0.35 + 0.45 * shade + 0.15 * var) * rim + base * 0.16 * (1.0 - rim);
    col += base * ridge;
    // travelling glint across the scales
    float gl = sin(p.x * 1.5 + p.y * 0.8 - time * 0.6 + var * 1.5);
    col += base * 1.6 * pow(max(gl, 0.0), 12.0) * rim * shade;
    // elemental sparks
    vec2 sq = p * 6.0 + vec2(0.0, time * 0.2);
    vec2 sc = floor(sq);
    vec2 sf = fract(sq) - 0.5;
    float spk = smoothstep(0.06, 0.0, length(sf - (h22(sc) - 0.5) * 0.7)) * step(0.8, h21(sc + 3.0));
    col += (base + 0.4) * spk * (0.5 + 0.5 * sin(time * 2.0 + h21(sc) * 20.0)) * 0.6;
    col *= 0.45 + 0.55 * vignette();
    fragColor = vec4(col, 1.0);
}
