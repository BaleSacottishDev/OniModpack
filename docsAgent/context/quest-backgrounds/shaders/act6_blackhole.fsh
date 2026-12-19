#version 330
// Dragonfall quest book background: Act 6 option B, black hole with an accretion disk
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

float starsB(vec2 p, float seedv) {
    vec2 c = floor(p);
    vec2 f = fract(p) - 0.5;
    float r = h21(c + seedv);
    return smoothstep(0.05, 0.0, length(f - (h22(c + seedv + 2.0) - 0.5) * 0.8)) * step(0.62, r) * (0.6 + 0.4 * sin(time * (0.5 + r) + r * 50.0));
}
void main() {
    vec2 s = spos();
    float asp = size.x / max(size.y, 1.0);
    vec2 pf = wpos(0.3);
    vec2 e = s - vec2(asp * 0.5, 0.48) + scrollOffset * 0.00006;
    float tilt = -0.22;
    e = mat2(cos(tilt), -sin(tilt), sin(tilt), cos(tilt)) * e;
    float r = length(e);
    float R = 0.115;
    // space: stars bent a little around the hole, plus a dusty band
    vec2 bend = e * (R * R) / max(r * r, 0.002);
    vec2 sp = pf + bend * 2.0;
    vec3 col = vec3(0.012, 0.010, 0.016);
    col += vec3(0.9, 0.9, 1.0) * (starsB(sp * 9.0, 0.0) + starsB(sp * 17.0, 9.0) * 0.6);
    float band = exp(-pow((pf.x * 0.6 + pf.y * 0.8) * 1.3, 2.0));
    col += vec3(0.22, 0.14, 0.10) * band * fbm(pf * 3.0) * 0.8;
    // accretion disk seen almost edge on
    vec2 d = vec2(e.x, e.y * 5.2);
    float dr = length(d);
    float da = atan(d.y, d.x);
    float streak = 0.55 + 0.45 * vnoise(vec2(dr * 26.0, da * 2.0 + time * 0.25 - dr * 3.0));
    float streak2 = 0.6 + 0.4 * vnoise(vec2(dr * 70.0, da * 1.0 + time * 0.4));
    float diskMask = smoothstep(R * 1.25, R * 1.9, dr) * smoothstep(0.82, 0.30, dr);
    vec3 hot = mix(vec3(1.0, 0.93, 0.80), vec3(0.95, 0.45, 0.12), smoothstep(R * 1.4, 0.62, dr));
    float doppler = 0.70 + 0.45 * clamp(-e.x / 0.5, -1.0, 1.0);
    vec3 disk = hot * diskMask * streak * streak2 * doppler * 1.25;
    // lensed image of the far side: a ring arching over and under the shadow
    float ring = exp(-pow((r - R * 1.62) / (R * 0.20), 2.0));
    float arch = smoothstep(0.02, 0.10, abs(e.y) + 0.03);
    vec3 lens = hot * ring * arch * (0.65 + 0.35 * vnoise(vec2(atan(e.y, e.x) * 5.0 + time * 0.2, 1.0))) * 0.95;
    float photon = exp(-pow((r - R * 1.06) / (R * 0.05), 2.0));
    // compose: far half of the disk, shadow, rings, near half of the disk in front
    float farSide = step(e.y, 0.0);
    col += disk * farSide;
    float shadow = smoothstep(R * 1.03, R * 0.97, r);
    col *= 1.0 - shadow;
    col += lens + vec3(1.0, 0.85, 0.65) * photon * 0.6;
    col += disk * (1.0 - farSide);
    // soft overall glow
    col += vec3(0.55, 0.28, 0.08) * exp(-length(vec2(e.x * 0.9, e.y * 2.6)) * 4.5) * 0.30 * (1.0 - shadow);
    col *= 0.50 + 0.50 * vignette();
    fragColor = vec4(col, 1.0);
}
