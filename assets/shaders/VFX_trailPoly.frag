#define HIGHP

varying vec2 v_world;
varying vec2 v_uv;

uniform float u_time;
uniform vec2 u_seed;
uniform vec3 u_color;
uniform vec3 u_headColor;
uniform vec3 u_tailColor;
uniform float u_alpha;
uniform float u_alphaPow;
uniform float u_spread;
uniform float u_spreadPow;
uniform float u_maxSpread;
uniform float u_dissolve;
uniform float u_flow;
uniform float u_turbulence;
uniform float u_strandStrength;
uniform float u_noiseWorldScale;
uniform float u_strandWorldScale;
uniform float u_edgeWorldScale;

float hash(float n){
    return fract(sin(n) * 43758.5453123);
}

float nhHash2(vec2 p){
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float nhNoise2(vec2 p){
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);

    return mix(
        mix(nhHash2(i), nhHash2(i + vec2(1.0, 0.0)), f.x),
        mix(nhHash2(i + vec2(0.0, 1.0)), nhHash2(i + vec2(1.0, 1.0)), f.x),
        f.y
    );
}

void main(){
    float u = clamp(v_uv.x, 0.0, 1.0);
    float side = v_uv.y;
    float tail = 1.0 - u;
    vec2 flow = vec2(u_time * u_flow, u_time * u_flow * 0.73) + u_seed * 0.31;
    vec2 np = vec2(v_world.x * 0.8 - v_world.y * 0.6, v_world.x * 0.6 + v_world.y * 0.8) + u_seed;

    float breathe = 1.0 + 0.15 * sin(u_time * 1.3 + u * 6.2831853 + u_seed.x * 0.17 + u_seed.y * 0.11);
    float spread = 1.0 + u_spread * pow(tail, max(u_spreadPow, 0.001)) * breathe;

    float widthNoise = nhNoise2(np * u_edgeWorldScale * 0.7 + flow * 0.8);
    float widthMul = mix(1.0, 0.55 + widthNoise * 0.45, u_turbulence * tail * 0.55);
    float d = abs(side) * u_maxSpread / max(spread * widthMul, 0.001);

    float edgeNoise = nhNoise2(np * u_edgeWorldScale + flow * 0.5);
    float dEdge = d + (edgeNoise - 0.5) * 0.18 * (0.4 + tail);
    float edge = 1.0 - smoothstep(0.62, 1.0, dEdge);

    float nl = nhNoise2(np * u_noiseWorldScale * 0.35 + flow * 0.35);
    float nm = nhNoise2(np * u_noiseWorldScale * 1.3 + flow * 0.9);
    float nh = nhNoise2(np * u_noiseWorldScale * 4.1 + flow * 1.6);
    float noiseMask = nl * 0.45 + nm * 0.35 + nh * 0.2;

    float threshold = u_dissolve * tail;
    float vis = smoothstep(threshold, threshold + 0.5, noiseMask);

    float strand = nhNoise2(np * u_strandWorldScale + flow * 1.7 + vec2(0.0, 9.0));
    float strandMask = mix(1.0, smoothstep(0.25, 0.75, strand), u_strandStrength * tail);

    float erodeSide = smoothstep(0.0, 0.55, edgeNoise + (1.0 - d) * 0.8 - 0.1 - tail * 0.15);

    float body = nhNoise2(np * u_noiseWorldScale * 0.8 + flow * 0.6);
    float bodyAlpha = mix(1.0, 0.82 + body * 0.18, 0.35);

    float core = 1.0 - smoothstep(0.0, 0.55, d);
    float head = pow(smoothstep(0.85, 1.0, u), 2.0);

    vec3 rgb = mix(u_color, u_headColor, pow(u, 4.0) * 0.45);
    rgb = mix(rgb, u_headColor, core * 0.28 + head * 0.45);
    rgb = mix(u_tailColor, rgb, smoothstep(0.0, 0.65, u));

    float a = edge * erodeSide * vis * strandMask * bodyAlpha * pow(u, u_alphaPow) * u_alpha;
    if(a < 0.004) discard;

    gl_FragColor = vec4(rgb, a);
}
