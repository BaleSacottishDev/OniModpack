#version 330
// Dragonfall quest book background: Act 4, Aether clouds above and Nether lava below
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
    vec2 p = wpos(0.6);
    float y = texCoord0.y;
    // horizon wobbles a little and follows vertical panning slightly
    float hz = 0.52 + sin(p.x * 0.7 + time * 0.1) * 0.02;
    // sky half
    vec2 cp = p * vec2(0.7, 1.4) + vec2(time * 0.03, 0.0);
    float cl = fbm(cp) * 0.65 + fbm(cp * 2.1 + 5.0) * 0.35;
    cl = smoothstep(0.38, 0.72, cl);
    vec3 sky = mix(vec3(0.26, 0.44, 0.66), vec3(0.72, 0.70, 0.55), smoothstep(0.0, hz, y));
    sky = mix(sky, vec3(0.95, 0.93, 0.84), cl * 0.75);
    sky += vec3(0.9, 0.75, 0.35) * pow(cl, 3.0) * 0.12;
    // lava half: warped noise with a dark crust
    vec2 lp = p * 1.2;
    vec2 warp = vec2(fbm(lp + vec2(0.0, time * 0.05)), fbm(lp + vec2(5.2, -time * 0.04)));
    float l = fbm(lp + warp * 1.6);
    float crack = smoothstep(0.10, 0.0, abs(l - 0.5)) + 0.6 * smoothstep(0.05, 0.0, abs(l - 0.36));
    crack = min(crack, 1.0);
    vec3 lava = mix(vec3(0.07, 0.02, 0.02), vec3(0.28, 0.05, 0.02), l);
    lava = mix(lava, vec3(1.0, 0.45, 0.08), crack * 0.85);
    lava += vec3(0.35, 0.08, 0.02) * smoothstep(0.25, 0.0, abs(l - 0.5));
    lava += vec3(1.0, 0.85, 0.4) * pow(crack, 6.0) * 0.35;
    float t = smoothstep(hz - 0.05, hz + 0.05, y);
    vec3 col = mix(sky, lava, t);
    // heat haze band where the two worlds meet
    float band = exp(-pow((y - hz) * 14.0, 2.0));
    col = mix(col, vec3(0.95, 0.55, 0.25), band * 0.45);
    // embers rising in the lower half
    vec2 q = spos() * 14.0 + vec2(sin(time * 0.3) * 0.3, time * 0.35);
    vec2 c = floor(q);
    vec2 f = fract(q) - 0.5;
    float em = smoothstep(0.07, 0.0, length(f - (h22(c) - 0.5) * 0.7)) * step(0.75, h21(c + 2.0));
    col += vec3(1.0, 0.6, 0.2) * em * t * 0.7;
    col *= 0.55 + 0.45 * vignette();
    fragColor = vec4(col * 0.80, 1.0);
}
