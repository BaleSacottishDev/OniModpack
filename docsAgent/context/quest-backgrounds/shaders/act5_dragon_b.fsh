#version 330
// Dragonfall quest book background: Act 5 option B, a dragon eye that shifts between fire, ice and lightning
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
    vec2 s = spos();
    float asp = size.x / max(size.y, 1.0);
    vec2 p = wpos(1.0);
    // element cycles slowly
    float k = fract(time * 0.02) * 3.0;
    vec3 fire = vec3(0.95, 0.38, 0.06);
    vec3 ice = vec3(0.25, 0.70, 0.95);
    vec3 bolt = vec3(0.62, 0.38, 0.98);
    vec3 el = mix(fire, ice, smoothstep(0.8, 1.2, k));
    el = mix(el, bolt, smoothstep(1.8, 2.2, k));
    el = mix(el, fire, smoothstep(2.8, 3.0, k));
    // rough hide around the eye
    float hide = fbm(p * 3.0) * 0.6 + vnoise(p * 14.0) * 0.4;
    vec2 cellp = p * 5.0;
    vec2 cf = abs(fract(cellp + vec2(0.5 * mod(floor(cellp.y), 2.0), 0.0)) - 0.5);
    float plate = smoothstep(0.50, 0.40, max(cf.x, cf.y));
    vec3 col = vec3(0.045, 0.040, 0.050) * (0.5 + hide) * (0.55 + 0.45 * plate);
    col += el * 0.03 * hide;
    // the eye sits in screen space, slightly parallaxed
    vec2 e = s - vec2(asp * 0.5, 0.5) + scrollOffset * 0.00004;
    e.y *= 1.9;
    float lid = length(vec2(e.x, e.y + sign(e.y) * 0.38 * (1.0 - e.x * e.x * 1.6)));
    float open = smoothstep(0.56, 0.52, length(vec2(e.x * 0.95, abs(e.y) + 0.30)) );
    float r = length(e);
    float a = atan(e.y, e.x);
    float fibres = vnoise(vec2(a * 14.0, r * 6.0 - time * 0.05)) * 0.6 + vnoise(vec2(a * 40.0, r * 3.0)) * 0.4;
    vec3 iris = el * (0.25 + 0.75 * fibres) * smoothstep(0.75, 0.05, r);
    iris += el * 0.5 * smoothstep(0.20, 0.06, abs(e.x) + abs(e.y) * 0.15);
    float breathe = 0.035 + 0.012 * sin(time * 0.5);
    float pupil = smoothstep(breathe + 0.01, breathe, abs(e.x) * (1.0 + e.y * e.y * 5.0)) * step(abs(e.y), 0.42);
    iris *= 1.0 - pupil;
    col = mix(col, iris * 0.75, open);
    // lid shadow and glowing rim
    float rim = smoothstep(0.06, 0.0, abs(length(vec2(e.x * 0.95, abs(e.y) + 0.30)) - 0.53));
    col += el * rim * 0.18;
    col *= 0.45 + 0.55 * vignette();
    fragColor = vec4(col, 1.0);
}
