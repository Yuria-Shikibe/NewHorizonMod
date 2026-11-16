#define HIGHP

varying vec4 v_color;
varying vec2 v_uv;

uniform float u_time;
uniform vec3 u_coreColor;
uniform vec3 u_glowColor;
uniform float u_coreWidth;
uniform float u_glowWidth;
uniform float u_coreAlpha;
uniform float u_glowAlpha;
uniform float u_dissolve;
uniform float u_noiseScale;
uniform float u_flow;
uniform float u_headGlow;
uniform float u_wideAlpha;
uniform float u_turbulence;
uniform float u_edgeNoise;

uniform int u_wispCount;
uniform vec3 u_wispColor;
uniform float u_wispWidth;
uniform float u_wispAmp;
uniform float u_wispFreq;
uniform float u_wispSpeed;
uniform float u_wispAlpha;
uniform float u_wispPow;

float hash(float n){
    return fract(sin(n) * 43758.5453123);
}

float noise1D(float p){
    float i = floor(p);
    float f = fract(p);
    return mix(hash(i), hash(i + 1.0), f);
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
    float v = clamp(v_uv.y, 0.0, 1.0) * 2.0 - 1.0;
    float d = abs(v);

    float core = exp(-pow(d / max(u_coreWidth, 0.001), 2.0));
    float glow = exp(-pow(d * 2.2 / max(u_glowWidth, 0.001), 2.0));

    float n = noise1D(u * u_noiseScale + u_time * u_flow);
    float erode = smoothstep(0.0, 0.2, u - n * u_dissolve);
    float turb = nhNoise2(vec2(u * u_edgeNoise, v * 3.0 + u_time * 0.03));
    float sideMask = mix(1.0, turb * 1.7, u_turbulence);
    float erodeSide = smoothstep(0.0, 0.55, sideMask * 0.55 + (1.0 - d) * 0.7 - 0.12);
    float edge = 1.0 - smoothstep(0.85, 1.0, d);
    float head = pow(smoothstep(0.72, 1.0, u), 3.0) * u_headGlow;
    float wide = pow(max(0.0, 1.0 - d), 2.0) * u_wideAlpha;
    float flare = exp(-pow((1.0 - u) * 5.0, 2.0)) * exp(-pow(d * 2.0, 2.0)) * u_headGlow;

    float wisp = 0.0;
    if(u_wispCount > 0){
        float amp = u_wispAmp * (0.15 + pow(u, u_wispPow));
        float phaseStep = 6.2831853 / float(u_wispCount);

        for(int k = 0; k < 4; k++){
            float mask = step(float(k), float(u_wispCount) - 0.5);
            float offset = sin(u * u_wispFreq * 6.2831853 + u_time * u_wispSpeed + float(k) * phaseStep) * amp;
            float w = (v - offset) / max(u_wispWidth, 0.001);
            wisp += exp(-w * w) * mask;
        }

        wisp *= u_wispAlpha * smoothstep(0.0, 0.25, u) * (1.0 - smoothstep(0.88, 1.0, u));
    }

    vec3 rgb = mix(u_glowColor, u_coreColor, core);
    rgb = mix(rgb, u_coreColor, pow(u, 4.0) * 0.6);
    rgb = mix(rgb, u_coreColor, clamp(flare, 0.0, 1.0) * 0.8);
    rgb = mix(rgb, u_wispColor, clamp(wisp, 0.0, 1.0));

    float a = (glow * u_glowAlpha + wide + core * u_coreAlpha + head + flare + wisp) * erode * erodeSide * edge * v_color.a;
    if(a < 0.004) discard;

    gl_FragColor = vec4(rgb, a);
}
