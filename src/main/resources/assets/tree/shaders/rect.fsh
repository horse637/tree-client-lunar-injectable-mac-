#version 120

uniform vec2 u_size;
uniform vec4 u_radius;
uniform float u_stroke;
uniform float u_soft;

// radius order: top left, top right, bottom right, bottom left
float box(vec2 p, vec2 b, vec4 r) {
    float k = p.x < 0.0 ? (p.y < 0.0 ? r.x : r.w) : (p.y < 0.0 ? r.y : r.z);
    vec2 q = abs(p) - b + k;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - k;
}

void main() {
    vec2 hs = u_size * 0.5;
    float d = box(gl_TexCoord[0].xy - hs, hs, u_radius);
    if (u_stroke > 0.0) {
        d = abs(d + u_stroke * 0.5) - u_stroke * 0.5;
    }
    float a;
    if (u_soft > 0.0) {
        a = 1.0 - smoothstep(-u_soft, u_soft, d);
    } else {
        a = clamp(0.5 - d / max(fwidth(d), 0.0001), 0.0, 1.0);
    }
    gl_FragColor = vec4(gl_Color.rgb, gl_Color.a * a);
}
