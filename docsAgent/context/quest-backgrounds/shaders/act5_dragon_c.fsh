#version 330
// Dragonfall quest book background: Act 5 option C, three breaths: fire, frost and lightning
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

float boltLine(vec2 p, float seedv) {
    float t = floor(time * 1.5 + seedv);
    float x = p.x - (h21(vec2(t, seedv)) - 0.5) * 6.0;
    float jag = (vnoise(vec2(p.y * 3.0, t + seedv)) - 0.5) * 0.9 + (vnoise(vec2(p.y * 11.0, t)) - 0.5) * 0.2;
    float flash = 0.30 + 0.70 * pow(1.0 - fract(time * 1.5 + seedv), 4.0) * step(0.55, h21(vec2(t, seedv + 2.0)));
    return smoothstep(0.035, 0.0, abs(x - jag)) * flash + exp(-abs(x - jag) * 4.0) * flash * 0.25;
}
void main() {
    vec2 p = wpos(0.8);
    float x = texCoord0.x;
    // weights of the three breaths across the screen, edges wander
    float e1 = 0.34 + (fbm(vec2(p.y * 0.5, time * 0.03)) - 0.5) * 0.18;
    float e2 = 0.66 + (fbm(vec2(p.y * 0.5 + 9.0, time * 0.03)) - 0.5) * 0.18;
    float wF = smoothstep(e1 + 0.07, e1 - 0.07, x);
    float wL = smoothstep(e2 - 0.07, e2 + 0.07, x);
    float wI = clamp(1.0 - wF - wL, 0.0, 1.0);
    // fire: rising warped flames
    vec2 fp = p * vec2(1.4, 0.9) + vec2(0.0, time * 0.25);
    float fl = fbm(fp + vec2(fbm(fp * 1.5 + time * 0.05), 0.0) * 0.9);
    vec3 fire = mix(vec3(0.10, 0.015, 0.01), vec3(0.75, 0.16, 0.03), smoothstep(0.30, 0.60, fl));
    fire = mix(fire, vec3(1.0, 0.65, 0.15), smoothstep(0.58, 0.78, fl));
    // frost: crystal facets
    vec2 ip = p * 1.6;
    vec2 ic = floor(ip);
    vec2 iff = fract(ip);
    float best = 9.0;
    float second = 9.0;
    for (int j = -1; j <= 1; j++) {
        for (int i = -1; i <= 1; i++) {
            vec2 o = vec2(float(i), float(j));
            vec2 r = o + h22(ic + o) - iff;
            float d = abs(r.x) + abs(r.y);
            if (d < best) { second = best; best = d; } else if (d < second) { second = d; }
        }
    }
    float edge = smoothstep(0.06, 0.0, second - best);
    float facet = vnoise(ip * 2.0 + best * 3.0);
    vec3 frost = mix(vec3(0.03, 0.09, 0.16), vec3(0.14, 0.36, 0.52), facet);
    frost += vec3(0.6, 0.85, 1.0) * edge * (0.35 + 0.25 * sin(time * 0.7 + best * 20.0));
    // lightning: dark storm with strikes
    float storm = fbm(p * 0.9 + vec2(time * 0.04, 0.0));
    vec3 lit = mix(vec3(0.03, 0.02, 0.07), vec3(0.16, 0.10, 0.28), storm);
    float b = boltLine(p, 1.0) + boltLine(p * 1.3 + 4.0, 7.0) * 0.7;
    lit += vec3(0.80, 0.70, 1.0) * b;
    lit += vec3(0.25, 0.18, 0.40) * min(b, 1.0) * 0.3;
    vec3 col = fire * wF + frost * wI + lit * wL;
    // seams glow where breaths meet
    float seam = exp(-abs(x - e1) * 30.0) + exp(-abs(x - e2) * 30.0);
    col += vec3(0.9, 0.8, 0.7) * seam * 0.10;
    col *= 0.45 + 0.55 * vignette();
    fragColor = vec4(col * 0.85, 1.0);
}
