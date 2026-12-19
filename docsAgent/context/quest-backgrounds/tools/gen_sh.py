import os,json
OUT=os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','shaders')
HEAD='''#version 330
// Dragonfall quest book background: %(title)s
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
'''
S={}
S['act1_map']=('Act 1, old parchment map','''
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
''')
S['act2_wilds']=('Act 2, savanna grass and a faint blizzard','''
float snow(vec2 s, float layer) {
    float sc = 9.0 + layer * 7.0;
    vec2 q = s * sc + vec2(time * (0.25 + 0.1 * layer), -time * (0.5 + 0.2 * layer));
    q.x += scrollOffset.x * 0.0004 * (1.0 + layer);
    vec2 c = floor(q);
    vec2 f = fract(q) - 0.5;
    vec2 o = h22(c + layer * 31.0) - 0.5;
    float d = length(f - o * 0.6);
    return smoothstep(0.07, 0.0, d) * step(0.80, h21(c + 7.0 + layer));
}
float grass(vec2 s, float base, float par, float seed) {
    float x = s.x * 60.0 + scrollOffset.x * par + seed * 40.0;
    float wind = sin(time * 0.9 + x * 0.15) * 0.35;
    float blade = vnoise(vec2(x + wind * (1.0 - s.y) * 6.0, seed)) * 0.6 + vnoise(vec2(x * 3.0 + wind * 3.0, seed + 5.0)) * 0.4;
    float hill = sin(s.x * 1.7 + seed * 3.0 + scrollOffset.x * par * 0.03) * 0.03;
    float top = base + hill - blade * 0.07;
    return smoothstep(top - 0.004, top + 0.004, s.y);
}
void main() {
    vec2 s = spos();
    vec2 p = wpos(0.3);
    float y = texCoord0.y;
    vec3 sky = mix(vec3(0.34, 0.42, 0.50), vec3(0.62, 0.42, 0.20), smoothstep(0.05, 0.85, y));
    sky += (fbm(p * 0.8 + vec2(time * 0.02, 0.0)) - 0.5) * 0.10;
    // low sun
    float asp = size.x / max(size.y, 1.0);
    float sun = length(s - vec2(asp * 0.72, 0.62));
    sky += vec3(0.50, 0.28, 0.08) * smoothstep(0.45, 0.0, sun) * 0.6;
    vec3 col = sky;
    col = mix(col, vec3(0.30, 0.30, 0.14), grass(s, 0.80, 0.004, 1.0));
    col = mix(col, vec3(0.20, 0.22, 0.09), grass(s, 0.88, 0.008, 2.0));
    col = mix(col, vec3(0.10, 0.12, 0.05), grass(s, 0.96, 0.014, 3.0));
    // blizzard creeping in from the top
    float cold = smoothstep(0.75, 0.0, y);
    float flakes = snow(s, 0.0) + snow(s, 1.0) * 0.7 + snow(s, 2.0) * 0.5;
    col = mix(col, vec3(0.80, 0.86, 0.92), cold * 0.22);
    col += vec3(0.85, 0.90, 0.95) * flakes * (0.05 + 0.75 * cold);
    col *= 0.62 + 0.38 * vignette();
    fragColor = vec4(col * 0.85, 1.0);
}
''')
S['act3_deep']=('Act 3, dark cave with glowing crystals and sculk veins','''
vec3 crystals(vec2 p, float seedv) {
    vec2 c = floor(p);
    vec2 f = fract(p);
    float best = 9.0;
    float id = 0.0;
    for (int j = -1; j <= 1; j++) {
        for (int i = -1; i <= 1; i++) {
            vec2 o = vec2(float(i), float(j));
            vec2 r = o + h22(c + o + seedv) - f;
            // stretched distance gives shard shapes
            float a = h21(c + o + seedv + 3.0) * 6.283;
            vec2 rr = vec2(cos(a) * r.x - sin(a) * r.y, sin(a) * r.x + cos(a) * r.y);
            float d = abs(rr.x) * 3.2 + abs(rr.y) * 0.9;
            if (d < best) { best = d; id = h21(c + o + seedv + 9.0); }
        }
    }
    float on = step(0.72, id);
    float pulse = 0.55 + 0.45 * sin(time * (0.6 + id) + id * 40.0);
    float body = smoothstep(0.22, 0.10, best) * on;
    float glow = smoothstep(0.75, 0.10, best) * on * pulse;
    vec3 tint = mix(vec3(0.15, 0.75, 0.80), vec3(0.45, 0.35, 0.95), fract(id * 7.0));
    return tint * (body * 0.55 + glow * 0.30);
}
void main() {
    vec2 p = wpos(1.0);
    vec2 pb = wpos(0.5);
    float rock = fbm(pb * 1.3);
    float ridge = 1.0 - abs(fbm(pb * 0.7 + 8.0) * 2.0 - 1.0);
    vec3 col = mix(vec3(0.015, 0.025, 0.05), vec3(0.06, 0.09, 0.14), rock);
    col += vec3(0.02, 0.03, 0.05) * pow(ridge, 4.0);
    // sculk veins: thin ridged lines that pulse outward
    float v = abs(fbm(p * 0.9 + vec2(2.0, 5.0)) - 0.5);
    float vein = smoothstep(0.018, 0.0, v);
    float wave = 0.5 + 0.5 * sin(length(p) * 2.0 - time * 1.2);
    col += vec3(0.02, 0.30, 0.34) * vein * (0.25 + 0.75 * pow(wave, 3.0));
    col += vec3(0.01, 0.10, 0.12) * smoothstep(0.08, 0.0, v) * 0.5;
    col += crystals(p * 1.4, 0.0);
    col += crystals(pb * 2.3 + 20.0, 50.0) * 0.5;
    // drifting spores
    vec2 q = p * 5.0 + vec2(0.0, time * 0.12);
    vec2 c = floor(q);
    vec2 f = fract(q) - 0.5;
    float sp = smoothstep(0.06, 0.0, length(f - (h22(c) - 0.5) * 0.7)) * step(0.7, h21(c + 1.0));
    col += vec3(0.20, 0.70, 0.75) * sp * (0.4 + 0.4 * sin(time + h21(c) * 30.0));
    col *= 0.45 + 0.55 * vignette();
    fragColor = vec4(col, 1.0);
}
''')
S['act4_fire_sky']=('Act 4, Aether clouds above and Nether lava below','''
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
''')
S['act5_dragon']=('Act 5, dragon scales in fire, ice and lightning','''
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
''')
S['act6_end']=('Act 6, End sky with a glowing rift','''
float stars(vec2 p, float seedv) {
    vec2 c = floor(p);
    vec2 f = fract(p) - 0.5;
    vec2 o = (h22(c + seedv) - 0.5) * 0.8;
    float r = h21(c + seedv + 4.0);
    float tw = 0.6 + 0.4 * sin(time * (0.8 + r * 2.0) + r * 50.0);
    return smoothstep(0.05 + r * 0.04, 0.0, length(f - o)) * step(0.55, r) * tw;
}
void main() {
    vec2 p = wpos(1.0);
    vec2 pf = wpos(0.35);
    float neb = fbm(pf * 0.6 + vec2(time * 0.01, 0.0));
    float neb2 = fbm(pf * 1.3 + 9.0);
    vec3 col = mix(vec3(0.015, 0.005, 0.035), vec3(0.16, 0.05, 0.24), smoothstep(0.35, 0.8, neb));
    col += vec3(0.05, 0.10, 0.12) * smoothstep(0.55, 0.9, neb2) * 0.6;
    col += vec3(0.85, 0.80, 1.0) * stars(pf * 7.0, 0.0) * 0.8;
    col += vec3(0.70, 0.60, 0.95) * stars(wpos(0.6) * 12.0, 30.0) * 0.5;
    // rift: a jagged diagonal tear
    float along = p.x * 0.8 + p.y * 0.6;
    float across = -p.x * 0.6 + p.y * 0.8;
    float jag = (fbm(vec2(along * 1.4, 3.0)) - 0.5) * 1.2 + (vnoise(vec2(along * 7.0, 1.0)) - 0.5) * 0.12;
    float d = abs(across - jag);
    float width = 0.03 + 0.03 * vnoise(vec2(along * 2.0, time * 0.3));
    float core = smoothstep(width, 0.0, d);
    float halo = exp(-d * 5.0);
    float flick = 0.8 + 0.2 * sin(time * 1.7 + along * 3.0);
    col += vec3(0.55, 0.20, 0.85) * halo * 0.45 * flick;
    col += vec3(0.95, 0.80, 1.0) * core * flick;
    // void motes drawn toward the rift
    vec2 q = p * 4.0 + vec2(time * 0.08, -time * 0.06);
    vec2 c = floor(q);
    vec2 f = fract(q) - 0.5;
    float m = smoothstep(0.05, 0.0, length(f - (h22(c) - 0.5) * 0.7)) * step(0.7, h21(c + 6.0));
    col += vec3(0.75, 0.45, 1.0) * m * halo * 1.5;
    col *= 0.50 + 0.50 * vignette();
    fragColor = vec4(col, 1.0);
}
''')
S['build_blueprint']=('Building line, blueprint grid and gears','''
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
''')
S['default_leather']=('Other chapters, dark tooled leather with a claw seal','''
float seal(vec2 q) {
    float r = length(q);
    float m = smoothstep(0.012, 0.0, abs(r - 0.34));
    m = max(m, smoothstep(0.008, 0.0, abs(r - 0.30)));
    // three claw slashes
    for (int i = -1; i <= 1; i++) {
        float fi = float(i);
        vec2 s = q - vec2(fi * 0.10, 0.0);
        float curve = s.x - (s.y * s.y) * 0.9 - fi * 0.03;
        float len = smoothstep(0.22, 0.16, abs(s.y + fi * 0.02));
        float w = 0.022 * (1.0 - smoothstep(-0.2, 0.22, s.y) * 0.7);
        m = max(m, smoothstep(w, w * 0.4, abs(curve)) * len);
    }
    return m;
}
void main() {
    vec2 p = wpos(1.0);
    float grain = fbm(p * 5.0) * 0.6 + vnoise(p * 45.0) * 0.4;
    float blot = fbm(p * 0.7 + 3.0);
    vec3 col = mix(vec3(0.085, 0.045, 0.030), vec3(0.17, 0.09, 0.055), blot);
    col *= 0.78 + 0.30 * grain;
    // tooled diamond lattice
    vec2 d = vec2(p.x + p.y, p.x - p.y) * 1.2;
    vec2 g = abs(fract(d) - 0.5);
    float groove = smoothstep(0.035, 0.0, min(g.x, g.y));
    col *= 1.0 - groove * 0.35;
    col += vec3(0.30, 0.20, 0.08) * smoothstep(0.06, 0.035, min(g.x, g.y)) * (1.0 - groove) * 0.10;
    // studs at lattice crossings
    float stud = smoothstep(0.07, 0.04, length(g));
    col = mix(col, vec3(0.55, 0.40, 0.16), stud * 0.6);
    // embossed claw seal every few cells, with a slow gold sheen
    vec2 sp = p * 0.42;
    vec2 sf = fract(sp) - 0.5;
    float sl = seal(sf * 1.25);
    float sheen = 0.55 + 0.45 * sin(time * 0.5 + p.x * 0.8 + p.y * 0.5);
    col = mix(col, vec3(0.62, 0.45, 0.17) * (0.6 + 0.5 * sheen), sl * 0.55);
    col *= 0.50 + 0.50 * vignette();
    fragColor = vec4(col, 1.0);
}
''')

S['act2_wilds_b']=('Act 2 option B, golden savanna with acacia trees','''
float tree(vec2 q, float seedv) {
    // q: x across, y up from the ground. flat-topped acacia
    float trunk = smoothstep(0.012, 0.004, abs(q.x - q.y * 0.08 * (seedv - 0.5))) * step(0.0, q.y) * step(q.y, 0.20);
    float br = smoothstep(0.008, 0.002, abs(abs(q.x) - (q.y - 0.10) * 0.9)) * step(0.10, q.y) * step(q.y, 0.21);
    vec2 c = (q - vec2(0.0, 0.23)) * vec2(1.0, 3.6);
    float crown = smoothstep(0.20, 0.17, length(c) + (vnoise(q * 40.0 + seedv * 9.0) - 0.5) * 0.06);
    vec2 c2 = (q - vec2(0.13, 0.20)) * vec2(1.0, 3.6);
    crown = max(crown, smoothstep(0.12, 0.10, length(c2)));
    return max(max(trunk, br), crown);
}
float treeRow(vec2 s, float ground, float sc, float par, float seedv) {
    float x = (s.x + scrollOffset.x * par) * sc;
    float cell = floor(x);
    float fx = fract(x) - 0.5;
    float r = h21(vec2(cell, seedv));
    if (r < 0.45) return 0.0;
    vec2 q = vec2(fx + (r - 0.7) * 0.3, (ground - s.y) * sc) / (0.8 + r * 0.5);
    return tree(q, r);
}
void main() {
    vec2 s = spos();
    float y = texCoord0.y;
    float asp = size.x / max(size.y, 1.0);
    vec3 col = mix(vec3(0.20, 0.13, 0.16), vec3(0.72, 0.36, 0.10), smoothstep(0.0, 0.72, y));
    col = mix(col, vec3(0.90, 0.62, 0.22), smoothstep(0.50, 0.74, y) * 0.7);
    vec2 sunp = s - vec2(asp * 0.5, 0.66);
    float sd = length(sunp);
    col = mix(col, vec3(1.0, 0.86, 0.55), smoothstep(0.16, 0.15, sd) * 0.9);
    col += vec3(0.6, 0.3, 0.05) * smoothstep(0.6, 0.15, sd) * 0.35;
    // thin cloud streaks
    float cl = fbm(vec2(s.x * 1.2 + time * 0.01 + scrollOffset.x * 0.0002, y * 9.0));
    col = mix(col, vec3(0.35, 0.16, 0.14), smoothstep(0.55, 0.75, cl) * smoothstep(0.7, 0.2, y) * 0.5);
    // far hills, trees, ground
    float hill = 0.74 + sin(s.x * 2.1 + 1.0 + scrollOffset.x * 0.0006) * 0.015 + vnoise(vec2(s.x * 6.0 + scrollOffset.x * 0.002, 1.0)) * 0.02;
    col = mix(col, vec3(0.30, 0.15, 0.08), smoothstep(hill - 0.003, hill + 0.003, y));
    col = mix(col, vec3(0.20, 0.10, 0.06), treeRow(s, 0.77, 3.0, 0.0006, 3.0));
    col = mix(col, vec3(0.16, 0.085, 0.05), smoothstep(0.800, 0.806, y));
    col = mix(col, vec3(0.08, 0.04, 0.03), treeRow(s, 0.86, 1.7, 0.0014, 8.0));
    // swaying grass edge in front
    float gx = s.x * 90.0 + scrollOffset.x * 0.3;
    float wind = sin(time * 1.1 + s.x * 5.0) * 0.6;
    float g = 0.90 - vnoise(vec2(gx + wind, 2.0)) * 0.06 - vnoise(vec2(gx * 0.2, 5.0)) * 0.03;
    col = mix(col, vec3(0.045, 0.025, 0.02), smoothstep(g - 0.003, g + 0.003, y));
    // drifting dust motes in the light
    vec2 q = s * 16.0 + vec2(time * 0.15, sin(time * 0.2) * 0.3);
    vec2 c = floor(q);
    vec2 f = fract(q) - 0.5;
    float m = smoothstep(0.05, 0.0, length(f - (h22(c) - 0.5) * 0.7)) * step(0.8, h21(c + 3.0));
    col += vec3(1.0, 0.8, 0.4) * m * 0.25;
    col *= 0.60 + 0.40 * vignette();
    fragColor = vec4(col * 0.78, 1.0);
}
''')
S['act2_wilds_c']=('Act 2 option C, frozen peaks under an aurora','''
float ridgeLine(float x, float seedv) {
    return vnoise(vec2(x, seedv)) * 0.6 + vnoise(vec2(x * 2.7, seedv + 3.0)) * 0.3 + vnoise(vec2(x * 7.0, seedv + 7.0)) * 0.1;
}
void main() {
    vec2 s = spos();
    float y = texCoord0.y;
    vec3 col = mix(vec3(0.02, 0.04, 0.10), vec3(0.08, 0.16, 0.26), smoothstep(0.0, 0.8, y));
    // stars
    vec2 q = (s + scrollOffset * 0.00005) * 40.0;
    vec2 c = floor(q);
    vec2 f = fract(q) - 0.5;
    float r = h21(c);
    col += vec3(0.8, 0.9, 1.0) * smoothstep(0.06, 0.0, length(f - (h22(c + 2.0) - 0.5) * 0.7)) * step(0.82, r) * (0.5 + 0.5 * sin(time * (1.0 + r) + r * 40.0)) * smoothstep(0.7, 0.2, y);
    // aurora curtains
    for (int i = 0; i < 3; i++) {
        float fi = float(i);
        float x = s.x * (1.3 + fi * 0.5) + fi * 3.0 + scrollOffset.x * 0.0003;
        float wave = sin(x * 2.0 + time * (0.15 + fi * 0.05)) * 0.06 + vnoise(vec2(x * 1.5, time * 0.1 + fi)) * 0.12;
        float band = y - (0.16 + fi * 0.09 + wave);
        float curtain = smoothstep(0.0, 0.03, band) * smoothstep(0.30, 0.0, band);
        float rays = 0.55 + 0.45 * vnoise(vec2(x * 22.0, time * 0.3 + fi * 5.0));
        vec3 tint = mix(vec3(0.10, 0.85, 0.55), vec3(0.35, 0.40, 0.90), fi * 0.45);
        col += tint * curtain * rays * 0.32;
    }
    // three mountain ranges
    for (int i = 0; i < 3; i++) {
        float fi = float(i);
        float x = s.x * (1.6 + fi * 0.9) + fi * 11.0 + scrollOffset.x * (0.0004 + fi * 0.0005);
        float h = 0.86 - (0.36 - fi * 0.10) * ridgeLine(x, fi * 5.0) + fi * 0.03;
        float m = smoothstep(h - 0.003, h + 0.003, y);
        vec3 rock = mix(vec3(0.16, 0.22, 0.32), vec3(0.03, 0.05, 0.09), fi * 0.5);
        float snowcap = smoothstep(0.10, 0.0, y - h) * (0.6 - fi * 0.2);
        col = mix(col, rock + vec3(0.55, 0.65, 0.75) * snowcap, m);
    }
    // wind-driven snow
    for (int i = 0; i < 2; i++) {
        float fi = float(i);
        vec2 sq = s * (12.0 + fi * 9.0) + vec2(time * (0.9 + fi * 0.4), -time * (0.35 + fi * 0.2));
        vec2 sc = floor(sq);
        vec2 sf = fract(sq) - 0.5;
        float fl = smoothstep(0.06, 0.0, length((sf - (h22(sc + fi * 9.0) - 0.5) * 0.7) * vec2(0.5, 1.0))) * step(0.78, h21(sc + fi + 4.0));
        col += vec3(0.8, 0.88, 0.95) * fl * 0.35;
    }
    col *= 0.55 + 0.45 * vignette();
    fragColor = vec4(col, 1.0);
}
''')
S['act5_dragon_b']=('Act 5 option B, a dragon eye that shifts between fire, ice and lightning','''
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
''')
S['act5_dragon_c']=('Act 5 option C, three breaths: fire, frost and lightning','''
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
''')

S['default_nebula']=('Other chapters option B, dust nebula with a glowing rim','''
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
''')
S['act6_blackhole']=('Act 6 option B, black hole with an accretion disk','''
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
''')
S['act1_plains']=('Act 1 option B, green plains under a lone spire','\nfloat cloudLayer(vec2 s, float scale, float speed, float par) {\n    vec2 q = vec2((s.x + scrollOffset.x * par) * scale + time * speed, s.y * scale * 2.2);\n    float n = fbm(q) * 0.6 + fbm(q * 2.3 + 4.0) * 0.4;\n    return smoothstep(0.42, 0.60, n);\n}\nfloat peaks(float x, float seedv) {\n    float a = 1.0 - abs(vnoise(vec2(x, seedv)) * 2.0 - 1.0);\n    float b = 1.0 - abs(vnoise(vec2(x * 2.9, seedv + 3.0)) * 2.0 - 1.0);\n    float c = vnoise(vec2(x * 9.0, seedv + 7.0));\n    return a * 0.60 + b * 0.28 + c * 0.12;\n}\nfloat hills(float x, float seedv) {\n    return vnoise(vec2(x, seedv)) * 0.7 + vnoise(vec2(x * 3.1, seedv + 2.0)) * 0.3;\n}\nfloat grassEdge(vec2 s, float base, float amp, float freq, float par) {\n    float gx = (s.x + scrollOffset.x * par) * freq;\n    float wind = sin(time * 1.2 + s.x * 4.0) * 0.5;\n    return base - vnoise(vec2(gx + wind, 3.0)) * amp - vnoise(vec2(gx * 0.15, 8.0)) * amp;\n}\nfloat below(float y, float h) {\n    return smoothstep(h - 0.003, h + 0.003, y);\n}\nfloat seg(vec2 p, vec2 a, vec2 b) {\n    vec2 pa = p - a;\n    vec2 ba = b - a;\n    float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);\n    return length(pa - ba * h);\n}\nfloat motes(vec2 s, float sc, vec2 vel, float seedv, float thresh) {\n    vec2 q = s * sc + vel * time;\n    vec2 c = floor(q);\n    vec2 f = fract(q) - 0.5;\n    return smoothstep(0.06, 0.0, length(f - (h22(c + seedv) - 0.5) * 0.7)) * step(thresh, h21(c + seedv + 3.0));\n}\n\nvoid main() {\n    vec2 s = spos();\n    float y = texCoord0.y;\n    float asp = size.x / max(size.y, 1.0);\n    vec3 col = mix(vec3(0.28, 0.58, 0.70), vec3(0.72, 0.90, 0.88), smoothstep(0.0, 0.6, y));\n    float cl = cloudLayer(s, 1.1, 0.006, 0.0002);\n    col = mix(col, vec3(0.97, 0.98, 0.96), cl * 0.85 * smoothstep(0.62, 0.15, y));\n    float px = s.x + scrollOffset.x * 0.0003;\n    float h1 = 0.57 - peaks(px * 1.3, 1.0) * 0.10;\n    col = mix(col, vec3(0.62, 0.80, 0.80), below(y, h1) * 0.9);\n    // the spire\n    float dx = s.x + scrollOffset.x * 0.0006 - asp * 0.58;\n    float sp = exp(-abs(dx) * 10.0) * 0.30 + exp(-abs(dx) * 2.4) * 0.17 + exp(-abs(dx - 0.20) * 16.0) * 0.10 + exp(-abs(dx + 0.12) * 22.0) * 0.07;\n    sp += (vnoise(vec2(dx * 45.0, 2.0)) - 0.5) * 0.035 * exp(-abs(dx) * 3.0);\n    float h2 = 0.63 - sp;\n    float alt = clamp((0.63 - y) / 0.5, 0.0, 1.0);\n    vec3 rock = mix(vec3(0.44, 0.64, 0.30), vec3(0.27, 0.37, 0.38), smoothstep(0.12, 0.40, alt));\n    rock *= 0.85 + 0.30 * vnoise(vec2(dx * 30.0, y * 40.0));\n    rock *= 1.0 - 0.22 * smoothstep(-0.02, 0.04, dx);\n    col = mix(col, rock, below(y, h2));\n    col = mix(col, vec3(0.82, 0.93, 0.86), smoothstep(0.48, 0.64, y) * (1.0 - below(y, 0.66)) * 0.30);\n    // rolling meadows\n    float h3 = 0.67 - hills(px * 2.0 + 3.0, 4.0) * 0.06;\n    col = mix(col, vec3(0.50, 0.72, 0.30), below(y, h3));\n    float h4 = 0.77 - hills((s.x + scrollOffset.x * 0.001) * 1.6, 9.0) * 0.08;\n    vec3 g4 = mix(vec3(0.64, 0.80, 0.26), vec3(0.42, 0.66, 0.20), vnoise(s * vec2(30.0, 60.0)));\n    col = mix(col, g4, below(y, h4));\n    // pale footpath\n    float pathx = asp * 0.47 + sin(y * 13.0) * 0.35 * (y - 0.62);\n    float pw = max(y - 0.72, 0.0) * 0.28;\n    col = mix(col, vec3(0.88, 0.89, 0.74), smoothstep(pw, pw * 0.5, abs(s.x - pathx)) * step(0.775, y) * 0.55);\n    // grey stones\n    vec2 rc = floor(s * vec2(5.0, 9.0));\n    vec2 rf = fract(s * vec2(5.0, 9.0)) - 0.5;\n    float stone = smoothstep(0.20, 0.17, length((rf - (h22(rc) - 0.5) * 0.5) * vec2(1.0, 1.7))) * step(0.72, h21(rc + 5.0)) * step(0.80, y);\n    col = mix(col, vec3(0.62, 0.64, 0.60) * (0.8 + 0.3 * rf.y), stone);\n    // foreground grass, swaying\n    float g = grassEdge(s, 0.95, 0.045, 80.0, 0.002);\n    col = mix(col, vec3(0.22, 0.42, 0.12), below(y, g));\n    col *= 0.62 + 0.38 * vignette();\n    fragColor = vec4(col * 0.80, 1.0);\n}\n')
S['act2_peaks']=('Act 2 option D, snow peaks above a green valley','\nfloat cloudLayer(vec2 s, float scale, float speed, float par) {\n    vec2 q = vec2((s.x + scrollOffset.x * par) * scale + time * speed, s.y * scale * 2.2);\n    float n = fbm(q) * 0.6 + fbm(q * 2.3 + 4.0) * 0.4;\n    return smoothstep(0.42, 0.60, n);\n}\nfloat peaks(float x, float seedv) {\n    float a = 1.0 - abs(vnoise(vec2(x, seedv)) * 2.0 - 1.0);\n    float b = 1.0 - abs(vnoise(vec2(x * 2.9, seedv + 3.0)) * 2.0 - 1.0);\n    float c = vnoise(vec2(x * 9.0, seedv + 7.0));\n    return a * 0.60 + b * 0.28 + c * 0.12;\n}\nfloat hills(float x, float seedv) {\n    return vnoise(vec2(x, seedv)) * 0.7 + vnoise(vec2(x * 3.1, seedv + 2.0)) * 0.3;\n}\nfloat grassEdge(vec2 s, float base, float amp, float freq, float par) {\n    float gx = (s.x + scrollOffset.x * par) * freq;\n    float wind = sin(time * 1.2 + s.x * 4.0) * 0.5;\n    return base - vnoise(vec2(gx + wind, 3.0)) * amp - vnoise(vec2(gx * 0.15, 8.0)) * amp;\n}\nfloat below(float y, float h) {\n    return smoothstep(h - 0.003, h + 0.003, y);\n}\nfloat seg(vec2 p, vec2 a, vec2 b) {\n    vec2 pa = p - a;\n    vec2 ba = b - a;\n    float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);\n    return length(pa - ba * h);\n}\nfloat motes(vec2 s, float sc, vec2 vel, float seedv, float thresh) {\n    vec2 q = s * sc + vel * time;\n    vec2 c = floor(q);\n    vec2 f = fract(q) - 0.5;\n    return smoothstep(0.06, 0.0, length(f - (h22(c + seedv) - 0.5) * 0.7)) * step(thresh, h21(c + seedv + 3.0));\n}\n\nvec3 mountain(vec2 s, float y, float h, float x, vec3 rock, float snowline) {\n    float slope = peaks(x + 0.02, 5.0) - peaks(x - 0.02, 5.0);\n    float lit = 0.75 + 0.9 * clamp(slope * 4.0, -0.3, 0.3);\n    float depth = y - h;\n    float streak = vnoise(vec2(x * 30.0 + depth * 12.0, depth * 26.0));\n    float snow = smoothstep(snowline, snowline - 0.10, y + streak * 0.10) * smoothstep(0.35, 0.60, streak + (snowline - y) * 2.0);\n    vec3 c = rock * lit * (0.85 + 0.3 * streak);\n    return mix(c, vec3(0.93, 0.96, 1.0) * (0.75 + 0.35 * lit), snow);\n}\nvoid main() {\n    vec2 s = spos();\n    float y = texCoord0.y;\n    float asp = size.x / max(size.y, 1.0);\n    vec3 col = mix(vec3(0.16, 0.40, 0.78), vec3(0.62, 0.80, 0.95), smoothstep(0.0, 0.55, y));\n    float cl = cloudLayer(s, 0.9, 0.005, 0.0002);\n    float cl2 = cloudLayer(s + 3.0, 1.7, 0.009, 0.0003);\n    col = mix(col, vec3(1.0, 1.0, 0.98), cl * 0.9 * smoothstep(0.60, 0.10, y));\n    col = mix(col, vec3(0.85, 0.90, 0.97), cl2 * 0.5 * smoothstep(0.55, 0.20, y));\n    // far range\n    float x1 = (s.x + scrollOffset.x * 0.0003) * 1.1;\n    float h1 = 0.52 - peaks(x1 + 7.0, 5.0) * 0.20;\n    col = mix(col, mountain(s, y, h1, x1 + 7.0, vec3(0.50, 0.60, 0.78), 0.46) , below(y, h1) * 0.85);\n    // main massif, tallest near the middle\n    float x2 = (s.x + scrollOffset.x * 0.0006) * 0.85;\n    float mid = exp(-pow((s.x - asp * 0.45) * 1.5, 2.0));\n    float h2 = 0.60 - peaks(x2, 5.0) * (0.20 + 0.26 * mid) - mid * 0.08;\n    col = mix(col, mountain(s, y, h2, x2, vec3(0.36, 0.42, 0.58), 0.42), below(y, h2));\n    col = mix(col, vec3(0.75, 0.86, 0.95), smoothstep(0.50, 0.66, y) * (1.0 - below(y, 0.66)) * 0.35);\n    // valley floor and river glint\n    float h3 = 0.66 - hills(x2 * 2.4, 3.0) * 0.04;\n    vec3 valley = mix(vec3(0.38, 0.58, 0.30), vec3(0.55, 0.70, 0.30), vnoise(s * vec2(14.0, 40.0)));\n    col = mix(col, valley, below(y, h3));\n    float rv = abs(s.x - asp * 0.52 - sin(y * 22.0) * 0.06 - (y - 0.70) * 0.5);\n    float rw = 0.012 + max(y - 0.70, 0.0) * 0.25;\n    float river = smoothstep(rw, rw * 0.6, rv) * step(0.69, y);\n    col = mix(col, vec3(0.70, 0.86, 0.95) * (0.85 + 0.15 * sin(y * 200.0 - time * 2.0)), river * 0.8);\n    // dark pines on the right, grass in front\n    float tx = (s.x + scrollOffset.x * 0.0012) * 40.0;\n    float pine = 0.80 - abs(fract(tx) - 0.5) * 0.10 * step(0.3, h21(vec2(floor(tx), 2.0))) - smoothstep(asp * 0.55, asp, s.x) * 0.22 + 0.10;\n    col = mix(col, vec3(0.10, 0.22, 0.16), below(y, pine) * smoothstep(asp * 0.60, asp * 0.75, s.x));\n    float g = grassEdge(s, 0.95, 0.04, 70.0, 0.002);\n    col = mix(col, vec3(0.14, 0.30, 0.12), below(y, g));\n    // birds\n    col = mix(col, vec3(0.95), motes(s, 9.0, vec2(0.25, 0.02), 4.0, 0.93) * 0.6 * smoothstep(0.5, 0.2, y));\n    col *= 0.62 + 0.38 * vignette();\n    fragColor = vec4(col * 0.80, 1.0);\n}\n')
S['act3_windmill']=('Act 3 option B, windmill on an autumn hill','\nfloat cloudLayer(vec2 s, float scale, float speed, float par) {\n    vec2 q = vec2((s.x + scrollOffset.x * par) * scale + time * speed, s.y * scale * 2.2);\n    float n = fbm(q) * 0.6 + fbm(q * 2.3 + 4.0) * 0.4;\n    return smoothstep(0.42, 0.60, n);\n}\nfloat peaks(float x, float seedv) {\n    float a = 1.0 - abs(vnoise(vec2(x, seedv)) * 2.0 - 1.0);\n    float b = 1.0 - abs(vnoise(vec2(x * 2.9, seedv + 3.0)) * 2.0 - 1.0);\n    float c = vnoise(vec2(x * 9.0, seedv + 7.0));\n    return a * 0.60 + b * 0.28 + c * 0.12;\n}\nfloat hills(float x, float seedv) {\n    return vnoise(vec2(x, seedv)) * 0.7 + vnoise(vec2(x * 3.1, seedv + 2.0)) * 0.3;\n}\nfloat grassEdge(vec2 s, float base, float amp, float freq, float par) {\n    float gx = (s.x + scrollOffset.x * par) * freq;\n    float wind = sin(time * 1.2 + s.x * 4.0) * 0.5;\n    return base - vnoise(vec2(gx + wind, 3.0)) * amp - vnoise(vec2(gx * 0.15, 8.0)) * amp;\n}\nfloat below(float y, float h) {\n    return smoothstep(h - 0.003, h + 0.003, y);\n}\nfloat seg(vec2 p, vec2 a, vec2 b) {\n    vec2 pa = p - a;\n    vec2 ba = b - a;\n    float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);\n    return length(pa - ba * h);\n}\nfloat motes(vec2 s, float sc, vec2 vel, float seedv, float thresh) {\n    vec2 q = s * sc + vel * time;\n    vec2 c = floor(q);\n    vec2 f = fract(q) - 0.5;\n    return smoothstep(0.06, 0.0, length(f - (h22(c + seedv) - 0.5) * 0.7)) * step(thresh, h21(c + seedv + 3.0));\n}\n\nfloat sail(vec2 q) {\n    // one sail along +x, lattice frame\n    float inside = step(0.03, q.x) * step(q.x, 0.27) * step(0.0, q.y) * step(q.y, 0.055);\n    float spar = smoothstep(0.006, 0.003, abs(q.y)) * step(0.0, q.x) * step(q.x, 0.28);\n    vec2 g = abs(fract(vec2(q.x * 26.0, q.y * 54.0)) - 0.5);\n    float lattice = smoothstep(0.34, 0.42, max(g.x, g.y));\n    return max(spar, inside * (0.45 + 0.55 * lattice));\n}\nvoid main() {\n    vec2 s = spos();\n    float y = texCoord0.y;\n    float asp = size.x / max(size.y, 1.0);\n    vec3 col = mix(vec3(0.55, 0.66, 0.74), vec3(0.98, 0.88, 0.70), smoothstep(0.0, 0.65, y));\n    float cl = cloudLayer(s, 0.8, 0.006, 0.0002);\n    vec3 cc = mix(vec3(1.0, 0.95, 0.82), vec3(0.93, 0.74, 0.55), smoothstep(0.1, 0.6, y));\n    col = mix(col, cc, cl * 0.9 * smoothstep(0.66, 0.15, y));\n    float px = s.x + scrollOffset.x * 0.0004;\n    // distant orange woods\n    float h1 = 0.62 - hills(px * 2.2, 2.0) * 0.07 - vnoise(vec2(px * 30.0, 4.0)) * 0.02;\n    col = mix(col, vec3(0.86, 0.56, 0.30), below(y, h1) * 0.85);\n    // the hill with the mill\n    float hx = s.x + scrollOffset.x * 0.0008;\n    float cxm = asp * 0.40;\n    float hill = 0.72 - exp(-pow((hx - cxm) * 2.2, 2.0)) * 0.16 - hills(hx * 1.5, 6.0) * 0.04;\n    // mill: tower, cap, sails\n    vec2 c = vec2(cxm - scrollOffset.x * 0.0008, 0.36);\n    vec2 e = s - c;\n    float hw = 0.040 + max(e.y, 0.0) * 0.16;\n    float tower = step(abs(e.x), hw) * step(-0.01, e.y) * step(e.y, 0.30);\n    vec3 tcol = mix(vec3(0.96, 0.92, 0.84), vec3(0.72, 0.62, 0.56), smoothstep(-hw, hw, e.x));\n    float win = step(abs(e.x), 0.008) * step(abs(e.y - 0.09), 0.018) + step(abs(e.x), 0.008) * step(abs(e.y - 0.19), 0.018);\n    tcol = mix(tcol, vec3(0.30, 0.20, 0.18), min(win, 1.0));\n    float cap = smoothstep(0.052, 0.048, length(e * vec2(1.0, 1.5) - vec2(0.0, -0.005))) * step(e.y, 0.012);\n    col = mix(col, tcol, tower * (1.0 - below(y, hill)));\n    col = mix(col, vec3(0.34, 0.22, 0.20), cap);\n    float ang = time * 0.25;\n    float sl = 0.0;\n    for (int i = 0; i < 4; i++) {\n        float a = ang + float(i) * 1.5708;\n        vec2 q = vec2(cos(a) * e.x + sin(a) * e.y, -sin(a) * e.x + cos(a) * e.y);\n        sl = max(sl, sail(q));\n    }\n    col = mix(col, vec3(0.50, 0.33, 0.24), sl * 0.92);\n    col = mix(col, vec3(0.25, 0.16, 0.14), smoothstep(0.014, 0.010, length(e)));\n    // hill and fields\n    vec3 field = mix(vec3(0.95, 0.74, 0.36), vec3(0.88, 0.52, 0.22), vnoise(vec2(hx * 6.0, y * 30.0)));\n    field = mix(field, vec3(1.0, 0.93, 0.70), smoothstep(0.55, 0.8, vnoise(vec2(hx * 3.0 + y * 4.0, y * 9.0))) * 0.5);\n    col = mix(col, field, below(y, hill));\n    // autumn trees\n    float tx = hx * 7.0;\n    vec2 tc = vec2(floor(tx), 0.0);\n    float tr = h21(tc + 9.0);\n    vec2 tq = vec2(fract(tx) - 0.5, (y - (0.66 + tr * 0.06)) * 7.0);\n    float crown = smoothstep(0.42, 0.36, length(tq * vec2(1.0, 1.3)) + vnoise(vec2(tx * 9.0, y * 60.0)) * 0.12) * step(0.55, tr) * (1.0 - smoothstep(cxm - 0.25, cxm - 0.15, hx) * smoothstep(cxm + 0.25, cxm + 0.15, hx));\n    col = mix(col, mix(vec3(0.90, 0.42, 0.14), vec3(0.98, 0.66, 0.24), vnoise(s * 50.0)), crown);\n    // foreground: darker orange grass and poppies\n    float g = grassEdge(s, 0.93, 0.05, 70.0, 0.002);\n    col = mix(col, vec3(0.50, 0.26, 0.12), below(y, g));\n    col = mix(col, vec3(0.92, 0.25, 0.10), motes(s + vec2(scrollOffset.x * 0.00002, 0.0), 22.0, vec2(0.0, 0.0), 2.0, 0.80) * step(0.86, y));\n    // leaves on the wind\n    col = mix(col, vec3(0.90, 0.40, 0.12), motes(s, 13.0, vec2(0.55, 0.12), 6.0, 0.86) * 0.8);\n    col *= 0.62 + 0.38 * vignette();\n    fragColor = vec4(col * 0.78, 1.0);\n}\n')
S['act4_crags']=('Act 4 option B, volcanic crags in golden haze','\nfloat cloudLayer(vec2 s, float scale, float speed, float par) {\n    vec2 q = vec2((s.x + scrollOffset.x * par) * scale + time * speed, s.y * scale * 2.2);\n    float n = fbm(q) * 0.6 + fbm(q * 2.3 + 4.0) * 0.4;\n    return smoothstep(0.42, 0.60, n);\n}\nfloat peaks(float x, float seedv) {\n    float a = 1.0 - abs(vnoise(vec2(x, seedv)) * 2.0 - 1.0);\n    float b = 1.0 - abs(vnoise(vec2(x * 2.9, seedv + 3.0)) * 2.0 - 1.0);\n    float c = vnoise(vec2(x * 9.0, seedv + 7.0));\n    return a * 0.60 + b * 0.28 + c * 0.12;\n}\nfloat hills(float x, float seedv) {\n    return vnoise(vec2(x, seedv)) * 0.7 + vnoise(vec2(x * 3.1, seedv + 2.0)) * 0.3;\n}\nfloat grassEdge(vec2 s, float base, float amp, float freq, float par) {\n    float gx = (s.x + scrollOffset.x * par) * freq;\n    float wind = sin(time * 1.2 + s.x * 4.0) * 0.5;\n    return base - vnoise(vec2(gx + wind, 3.0)) * amp - vnoise(vec2(gx * 0.15, 8.0)) * amp;\n}\nfloat below(float y, float h) {\n    return smoothstep(h - 0.003, h + 0.003, y);\n}\nfloat seg(vec2 p, vec2 a, vec2 b) {\n    vec2 pa = p - a;\n    vec2 ba = b - a;\n    float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);\n    return length(pa - ba * h);\n}\nfloat motes(vec2 s, float sc, vec2 vel, float seedv, float thresh) {\n    vec2 q = s * sc + vel * time;\n    vec2 c = floor(q);\n    vec2 f = fract(q) - 0.5;\n    return smoothstep(0.06, 0.0, length(f - (h22(c + seedv) - 0.5) * 0.7)) * step(thresh, h21(c + seedv + 3.0));\n}\n\nfloat crag(float x, float seedv) {\n    float a = 1.0 - abs(vnoise(vec2(x, seedv)) * 2.0 - 1.0);\n    float b = 1.0 - abs(vnoise(vec2(x * 3.7, seedv + 2.0)) * 2.0 - 1.0);\n    return pow(a, 1.6) * 0.7 + pow(b, 2.0) * 0.3;\n}\nvoid main() {\n    vec2 s = spos();\n    float y = texCoord0.y;\n    float asp = size.x / max(size.y, 1.0);\n    // glowing sky with rolling smoke\n    vec3 col = mix(vec3(0.62, 0.30, 0.16), vec3(1.0, 0.86, 0.52), smoothstep(0.0, 0.75, y));\n    float sm = fbm(vec2((s.x + scrollOffset.x * 0.0002) * 1.3 + time * 0.012, y * 2.4 - time * 0.006));\n    col = mix(col, vec3(0.55, 0.26, 0.14), smoothstep(0.45, 0.75, sm) * 0.55);\n    col = mix(col, vec3(1.0, 0.90, 0.62), smoothstep(0.55, 0.25, sm) * 0.25);\n    // pillar of light\n    float bx = abs(s.x - asp * 0.46);\n    float beam = exp(-bx * bx * 55.0) * smoothstep(0.80, 0.0, y) * (0.75 + 0.25 * vnoise(vec2(s.x * 60.0, time * 0.4)));\n    col += vec3(1.0, 0.93, 0.70) * beam * 0.55;\n    // four ranks of crags, nearer ones darker\n    for (int i = 0; i < 4; i++) {\n        float fi = float(i);\n        float x = (s.x + scrollOffset.x * (0.0003 + fi * 0.0004)) * (1.2 + fi * 0.5) + fi * 13.0;\n        float edge = 1.0 - exp(-pow((s.x - asp * 0.46) * (1.8 - fi * 0.3), 2.0)) * (0.75 - fi * 0.15);\n        float h = 0.78 + fi * 0.05 - crag(x, fi * 4.0) * (0.50 - fi * 0.06) * edge;\n        float m = below(y, h);\n        vec3 rock = mix(vec3(0.80, 0.50, 0.30), vec3(0.20, 0.07, 0.06), fi / 3.0);\n        float face = vnoise(vec2(x * 14.0 + (y - h) * 9.0, (y - h) * 22.0));\n        rock *= 0.80 + 0.35 * face;\n        // lava seams on the two nearest ranks\n        float seam = smoothstep(0.035, 0.0, abs(fbm(vec2(x * 5.0, (y - h) * 6.0 + fi)) - 0.5)) * step(1.5, fi) * smoothstep(0.0, 0.12, y - h);\n        float pulse = 0.7 + 0.3 * sin(time * 0.8 + x * 3.0);\n        rock += vec3(1.0, 0.38, 0.05) * seam * pulse * 0.9;\n        col = mix(col, rock, m);\n        // haze between ranks\n        col = mix(col, vec3(1.0, 0.80, 0.50), m * smoothstep(0.0, 0.30, y - h) * (0.30 - fi * 0.07));\n    }\n    // foreground slab and embers\n    float fg = 0.93 - hills((s.x + scrollOffset.x * 0.002) * 2.5, 5.0) * 0.05;\n    col = mix(col, vec3(0.12, 0.04, 0.04), below(y, fg));\n    col += vec3(1.0, 0.70, 0.20) * motes(s, 11.0, vec2(0.35, 0.25), 3.0, 0.84) * 0.8;\n    col *= 0.60 + 0.40 * vignette();\n    fragColor = vec4(col * 0.78, 1.0);\n}\n')
S['act5_dragon_d']=('Act 5 option D, dragon above a castle at sunset','\nfloat cloudLayer(vec2 s, float scale, float speed, float par) {\n    vec2 q = vec2((s.x + scrollOffset.x * par) * scale + time * speed, s.y * scale * 2.2);\n    float n = fbm(q) * 0.6 + fbm(q * 2.3 + 4.0) * 0.4;\n    return smoothstep(0.42, 0.60, n);\n}\nfloat peaks(float x, float seedv) {\n    float a = 1.0 - abs(vnoise(vec2(x, seedv)) * 2.0 - 1.0);\n    float b = 1.0 - abs(vnoise(vec2(x * 2.9, seedv + 3.0)) * 2.0 - 1.0);\n    float c = vnoise(vec2(x * 9.0, seedv + 7.0));\n    return a * 0.60 + b * 0.28 + c * 0.12;\n}\nfloat hills(float x, float seedv) {\n    return vnoise(vec2(x, seedv)) * 0.7 + vnoise(vec2(x * 3.1, seedv + 2.0)) * 0.3;\n}\nfloat grassEdge(vec2 s, float base, float amp, float freq, float par) {\n    float gx = (s.x + scrollOffset.x * par) * freq;\n    float wind = sin(time * 1.2 + s.x * 4.0) * 0.5;\n    return base - vnoise(vec2(gx + wind, 3.0)) * amp - vnoise(vec2(gx * 0.15, 8.0)) * amp;\n}\nfloat below(float y, float h) {\n    return smoothstep(h - 0.003, h + 0.003, y);\n}\nfloat seg(vec2 p, vec2 a, vec2 b) {\n    vec2 pa = p - a;\n    vec2 ba = b - a;\n    float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);\n    return length(pa - ba * h);\n}\nfloat motes(vec2 s, float sc, vec2 vel, float seedv, float thresh) {\n    vec2 q = s * sc + vel * time;\n    vec2 c = floor(q);\n    vec2 f = fract(q) - 0.5;\n    return smoothstep(0.06, 0.0, length(f - (h22(c + seedv) - 0.5) * 0.7)) * step(thresh, h21(c + seedv + 3.0));\n}\n\nfloat wingTop(float ax, float flap) {\n    float u = clamp(ax / 0.86, 0.0, 1.0);\n    return -0.02 - (0.30 + flap) * sin(u * 2.3) * (1.0 - u * 0.25);\n}\nvoid main() {\n    vec2 s = spos();\n    float y = texCoord0.y;\n    float asp = size.x / max(size.y, 1.0);\n    // sunset sky\n    vec3 col = mix(vec3(0.30, 0.26, 0.42), vec3(1.0, 0.62, 0.30), smoothstep(0.0, 0.70, y));\n    float cl = cloudLayer(s, 1.0, 0.006, 0.0002);\n    col = mix(col, mix(vec3(0.55, 0.36, 0.44), vec3(1.0, 0.76, 0.48), smoothstep(0.1, 0.6, y)), cl * 0.75);\n    float sun = length(s - vec2(asp * 0.50, 0.62));\n    col += vec3(1.0, 0.70, 0.30) * smoothstep(0.75, 0.0, sun) * 0.40;\n    float px = s.x + scrollOffset.x * 0.0003;\n    float h1 = 0.72 - peaks(px * 1.2 + 3.0, 2.0) * 0.16;\n    col = mix(col, vec3(0.52, 0.30, 0.34), below(y, h1) * 0.85);\n    // dragon, centred, wings beating slowly\n    vec2 e = s - vec2(asp * 0.50 - scrollOffset.x * 0.0005, 0.36);\n    float flap = sin(time * 0.7) * 0.035;\n    float ax = abs(e.x);\n    float top = wingTop(ax, flap);\n    float u = clamp(ax / 0.86, 0.0, 1.0);\n    float chord = 0.40 * pow(1.0 - u, 0.55) + 0.02;\n    float scallop = abs(sin(u * 3.14159 * 3.5)) * 0.075 * (1.0 - u * 0.5);\n    float bot = top + chord - scallop;\n    float wing = smoothstep(top - 0.004, top + 0.004, e.y) * smoothstep(bot + 0.004, bot - 0.004, e.y) * step(0.05, ax) * step(ax, 0.86);\n    // wing fingers radiate from the wrist\n    vec2 wrist = vec2(0.46, wingTop(0.46, flap));\n    vec2 ew = vec2(ax, e.y) - wrist;\n    float fa = atan(ew.y, ew.x);\n    float finger = smoothstep(0.035, 0.0, abs(sin(fa * 3.2 + 0.4))) * step(0.0, ew.y) ;\n    float arm = smoothstep(0.022, 0.012, seg(vec2(ax, e.y), vec2(0.05, 0.02), wrist));\n    arm = max(arm, smoothstep(0.016, 0.008, e.y - top) * step(top, e.y) * step(0.05, ax) * step(ax, 0.86));\n    vec3 membrane = mix(vec3(0.62, 0.16, 0.10), vec3(0.95, 0.42, 0.18), smoothstep(0.5, 0.0, sun) * 0.6);\n    membrane *= 1.0 - finger * 0.45;\n    col = mix(col, membrane, wing * 0.92);\n    col = mix(col, vec3(0.20, 0.05, 0.05), arm * step(ax, 0.86));\n    // body, neck, head, horns, tail\n    float body = smoothstep(0.005, -0.005, length((e - vec2(0.0, 0.10)) / vec2(0.105, 0.19)) - 1.0);\n    float neck = smoothstep(0.048, 0.040, seg(e, vec2(0.0, -0.02), vec2(0.07, -0.17)));\n    float head = smoothstep(0.005, -0.005, length((e - vec2(0.115, -0.185)) / vec2(0.070, 0.036)) - 1.0);\n    float horn = smoothstep(0.012, 0.006, seg(e, vec2(0.07, -0.20), vec2(0.00, -0.28))) + smoothstep(0.010, 0.005, seg(e, vec2(0.09, -0.21), vec2(0.04, -0.30)));\n    float tailY = 0.26 + sin(e.x * 7.0) * 0.05 + e.x * 0.25;\n    float tail = smoothstep(0.03 * (1.0 - smoothstep(0.0, 0.55, e.x)) + 0.004, 0.0, abs(e.y - tailY)) * step(0.0, e.x) * step(e.x, 0.55);\n    float dragon = clamp(body + neck + head + horn + tail, 0.0, 1.0);\n    vec3 hide = vec3(0.30, 0.07, 0.06) + vec3(0.35, 0.12, 0.06) * smoothstep(0.0, -0.10, e.x) * 0.6;\n    hide *= 0.8 + 0.4 * vnoise(e * 60.0);\n    col = mix(col, hide, dragon);\n    col += vec3(1.0, 0.8, 0.3) * smoothstep(0.008, 0.003, length(e - vec2(0.135, -0.192)));\n    // castle\n    vec2 k = s - vec2(asp * 0.50 - scrollOffset.x * 0.0007, 0.0);\n    float tcell = floor(k.x * 14.0);\n    float tf = fract(k.x * 14.0) - 0.5;\n    float th = h21(vec2(tcell, 3.0));\n    float env = smoothstep(0.40, 0.20, abs(k.x));\n    float wallTop = 0.80 - 0.10 * env;\n    float crenel = step(0.0, sin(k.x * 240.0)) * 0.010;\n    float towerTop = wallTop - (0.05 + th * 0.16) * env - max(0.22 - abs(tf), 0.0) * 0.45 * step(0.5, th);\n    float tw = step(abs(tf), 0.24) * step(0.35, th);\n    float castle = max(below(y, wallTop - crenel) , tw * below(y, towerTop)) * step(abs(k.x), 0.42);\n    vec3 stone = mix(vec3(0.42, 0.26, 0.22), vec3(0.85, 0.55, 0.32), smoothstep(-0.3, 0.3, k.x) * 0.5);\n    float lit = step(0.975, h21(floor(vec2(k.x * 90.0, y * 60.0)))) * step(wallTop + 0.01, y);\n    col = mix(col, stone * (0.8 + 0.25 * vnoise(s * 80.0)), castle);\n    col += vec3(1.0, 0.75, 0.3) * lit * castle * 0.5;\n    // dark foreground\n    float fg = 0.90 - hills((s.x + scrollOffset.x * 0.002) * 2.0, 5.0) * 0.07;\n    col = mix(col, vec3(0.10, 0.05, 0.06), below(y, fg));\n    col += vec3(1.0, 0.6, 0.2) * motes(s, 12.0, vec2(0.15, 0.20), 3.0, 0.88) * 0.5;\n    col *= 0.60 + 0.40 * vignette();\n    fragColor = vec4(col * 0.80, 1.0);\n}\n')
S['build_ruins']=('Building line option B, ruined aqueduct on a green hill','\nfloat cloudLayer(vec2 s, float scale, float speed, float par) {\n    vec2 q = vec2((s.x + scrollOffset.x * par) * scale + time * speed, s.y * scale * 2.2);\n    float n = fbm(q) * 0.6 + fbm(q * 2.3 + 4.0) * 0.4;\n    return smoothstep(0.42, 0.60, n);\n}\nfloat peaks(float x, float seedv) {\n    float a = 1.0 - abs(vnoise(vec2(x, seedv)) * 2.0 - 1.0);\n    float b = 1.0 - abs(vnoise(vec2(x * 2.9, seedv + 3.0)) * 2.0 - 1.0);\n    float c = vnoise(vec2(x * 9.0, seedv + 7.0));\n    return a * 0.60 + b * 0.28 + c * 0.12;\n}\nfloat hills(float x, float seedv) {\n    return vnoise(vec2(x, seedv)) * 0.7 + vnoise(vec2(x * 3.1, seedv + 2.0)) * 0.3;\n}\nfloat grassEdge(vec2 s, float base, float amp, float freq, float par) {\n    float gx = (s.x + scrollOffset.x * par) * freq;\n    float wind = sin(time * 1.2 + s.x * 4.0) * 0.5;\n    return base - vnoise(vec2(gx + wind, 3.0)) * amp - vnoise(vec2(gx * 0.15, 8.0)) * amp;\n}\nfloat below(float y, float h) {\n    return smoothstep(h - 0.003, h + 0.003, y);\n}\nfloat seg(vec2 p, vec2 a, vec2 b) {\n    vec2 pa = p - a;\n    vec2 ba = b - a;\n    float h = clamp(dot(pa, ba) / dot(ba, ba), 0.0, 1.0);\n    return length(pa - ba * h);\n}\nfloat motes(vec2 s, float sc, vec2 vel, float seedv, float thresh) {\n    vec2 q = s * sc + vel * time;\n    vec2 c = floor(q);\n    vec2 f = fract(q) - 0.5;\n    return smoothstep(0.06, 0.0, length(f - (h22(c + seedv) - 0.5) * 0.7)) * step(thresh, h21(c + seedv + 3.0));\n}\n\nvoid main() {\n    vec2 s = spos();\n    float y = texCoord0.y;\n    float asp = size.x / max(size.y, 1.0);\n    vec3 col = mix(vec3(0.18, 0.42, 0.80), vec3(0.62, 0.80, 0.95), smoothstep(0.0, 0.6, y));\n    float cl = cloudLayer(s, 0.9, 0.005, 0.0002);\n    col = mix(col, vec3(1.0, 1.0, 0.98), cl * 0.9 * smoothstep(0.62, 0.10, y));\n    float px = s.x + scrollOffset.x * 0.0003;\n    float h1 = 0.60 - peaks(px * 1.1 + 2.0, 3.0) * 0.18;\n    col = mix(col, vec3(0.50, 0.64, 0.78), below(y, h1) * 0.85);\n    float h2 = 0.64 - hills(px * 1.7, 6.0) * 0.10;\n    col = mix(col, vec3(0.40, 0.60, 0.40), below(y, h2));\n    // aqueduct with simple perspective: smaller toward the left\n    float ox = scrollOffset.x * 0.0007;\n    float x0 = asp * 0.30 - ox;\n    float x1 = asp * 0.74 - ox;\n    float ux = (s.x - x0) / (x1 - x0);\n    float sc = mix(0.45, 1.0, clamp(ux, 0.0, 1.0));\n    float gy = 0.68;\n    float yy = (gy - y) / sc;\n    float ax = (ux * ux * 0.5 + ux * 0.5) * 9.0;\n    float cell = floor(ax);\n    float fx = fract(ax) - 0.5;\n    float r = h21(vec2(cell, 7.0));\n    float deckTop = 0.26 - vnoise(vec2(ax * 3.0, 1.0)) * 0.03 - step(r, 0.25) * 0.12 * smoothstep(0.5, 0.2, abs(fx));\n    float hole = step(abs(fx), 0.30) * step(yy, 0.15 + sqrt(max(0.09 - fx * fx, 0.0)) * 0.25);\n    float bridge = step(0.0, ux) * step(ux, 1.0) * step(0.0, yy) * step(yy, deckTop) * (1.0 - hole);\n    vec3 stone = mix(vec3(0.80, 0.74, 0.62), vec3(0.55, 0.50, 0.44), smoothstep(0.0, 0.3, abs(fx)) * 0.6 + vnoise(s * 60.0) * 0.3);\n    stone = mix(stone, vec3(0.36, 0.52, 0.24), smoothstep(0.55, 0.75, fbm(s * 9.0)) * 0.7);\n    col = mix(col, stone, bridge);\n    // tall ruined tower on the right\n    vec2 e = s - vec2(asp * 0.80 - scrollOffset.x * 0.0009, 0.0);\n    float tier = step(0.46, y) * 0.018 + step(0.58, y) * 0.022;\n    float tw = 0.050 + tier;\n    float towerTop = 0.20 + step(0.0, e.x) * 0.02;\n    float tower = step(abs(e.x), tw) * step(towerTop, y) * step(y, 0.74);\n    float dome = smoothstep(0.005, -0.005, length((e - vec2(0.0, 0.20)) / vec2(0.040, 0.060)) - 1.0) * step(y, 0.20);\n    float spike = step(abs(e.x), 0.004) * step(0.10, y) * step(y, 0.16);\n    float archw = step(abs(e.x), 0.018) * (step(abs(y - 0.30), 0.035) + step(abs(y - 0.52), 0.04));\n    vec3 tstone = mix(vec3(0.86, 0.78, 0.62), vec3(0.50, 0.46, 0.42), smoothstep(-tw, tw, e.x));\n    tstone *= 0.85 + 0.3 * vnoise(s * vec2(70.0, 40.0));\n    tstone = mix(tstone, vec3(0.34, 0.50, 0.22), smoothstep(0.50, 0.70, fbm(s * 8.0 + 4.0)) * 0.75);\n    tstone = mix(tstone, vec3(0.20, 0.20, 0.24), min(archw, 1.0));\n    col = mix(col, tstone, tower);\n    col = mix(col, vec3(0.34, 0.46, 0.38), max(dome, spike));\n    // meadow\n    float h3 = 0.69 - hills((s.x + scrollOffset.x * 0.001) * 1.4, 9.0) * 0.07 + s.x / asp * 0.05;\n    vec3 grass = mix(vec3(0.44, 0.66, 0.22), vec3(0.62, 0.78, 0.28), vnoise(s * vec2(24.0, 60.0)));\n    grass = mix(grass, vec3(0.80, 0.86, 0.40), smoothstep(0.5, 0.8, vnoise(vec2(s.x * 3.0 + y * 3.0, y * 8.0))) * 0.4);\n    col = mix(col, grass, below(y, h3));\n    // fallen blocks\n    vec2 rc = floor(s * vec2(4.0, 8.0));\n    vec2 rf = fract(s * vec2(4.0, 8.0)) - 0.5;\n    vec2 ro = (h22(rc) - 0.5) * 0.5;\n    float blockm = step(abs(rf.x - ro.x), 0.16) * step(abs(rf.y - ro.y), 0.14) * step(0.70, h21(rc + 5.0)) * step(0.76, y);\n    col = mix(col, vec3(0.62, 0.60, 0.56) * (0.75 + 0.5 * (0.5 - rf.y)), blockm);\n    // front grass and small white flowers\n    float g = grassEdge(s, 0.95, 0.045, 80.0, 0.002);\n    col = mix(col, vec3(0.16, 0.34, 0.10), below(y, g));\n    col = mix(col, vec3(0.98, 0.96, 1.0), motes(s + vec2(scrollOffset.x * 0.00002, 0.0), 26.0, vec2(0.0, 0.0), 2.0, 0.82) * step(0.88, y));\n    col *= 0.62 + 0.38 * vignette();\n    fragColor = vec4(col * 0.80, 1.0);\n}\n')
for k,(title,body) in S.items():
    open(f'{OUT}/{k}.fsh','w').write(HEAD%{'title':title}+body)
    j={"blend":{"func":"add","srcrgb":"one","dstrgb":"zero"},"vertex":"minecraft:position_tex","fragment":f"dragonfall:{k}","samplers":[],"attributes":["Position","UV0"],
       "uniforms":[{"name":"ModelViewMat","type":"matrix4x4","count":16,"values":[1.0,0.0,0.0,0.0,0.0,1.0,0.0,0.0,0.0,0.0,1.0,0.0,0.0,0.0,0.0,1.0]},
                   {"name":"ProjMat","type":"matrix4x4","count":16,"values":[1.0,0.0,0.0,0.0,0.0,1.0,0.0,0.0,0.0,0.0,1.0,0.0,0.0,0.0,0.0,1.0]},
                   {"name":"size","type":"float","count":2,"values":[1920.0,1080.0]},{"name":"scrollOffset","type":"float","count":2,"values":[0.0,0.0]},
                   {"name":"scrollSize","type":"float","count":2,"values":[0.0,0.0]},{"name":"time","type":"float","count":1,"values":[0.0]},{"name":"zoom","type":"float","count":1,"values":[16.0]}]}
    open(f'{OUT}/{k}.json','w').write(json.dumps(j,indent=2)+"\n")
print(sorted(os.listdir(OUT)))
