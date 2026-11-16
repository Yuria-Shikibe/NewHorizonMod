package newhorizon.util.graphic;

import arc.Core;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.Gl;
import arc.graphics.Mesh;
import arc.graphics.VertexAttribute;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.gl.Shader;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.Vars;
import newhorizon.NHSetting;
import newhorizon.content.NHShaders;

public class NHTrailRenderer {
    private static final int MAX_POINTS = 96;
    private static final int FLOATS_PER_VERTEX = 5;

    private static final float[] buffer = new float[MAX_POINTS * 2 * FLOATS_PER_VERTEX];
    private static final float[] normalsX = new float[MAX_POINTS];
    private static final float[] normalsY = new float[MAX_POINTS];
    private static final float[] miter = new float[MAX_POINTS];
    private static final Color tmpColor = new Color();
    private static final Color tmpColor2 = new Color();
    private static final Color tmpSmoke = new Color();

    private static Mesh mesh;

    public static boolean useShader = true;

    public static void draw(NHTrail trail) {
        if (trail == null) return;
        draw(trail, 1f, trail.style == null ? 0f : trail.style.dissolve);
    }

    public static void draw(NHTrail trail, float alpha, float dissolve) {
        if (trail == null || trail.size() < 2) return;

        TrailStyle style = trail.style;
        if (style == null) return;

        Color color = trail.color == null ? Color.white : trail.color;

        drawSmoke(trail, style, color, alpha);

        boolean shaderPath = useShader && style.shader && !Vars.headless && NHShaders.trail != null && NHSetting.enableDetails();

        if (shaderPath) {
            drawShader(trail, style, color, alpha, dissolve);
        } else {
            drawCPU(trail, style, color, alpha, dissolve);
        }

        drawCoreLine(trail, style, alpha, dissolve);

        if (!shaderPath) {
            drawWisps(trail, style, color, alpha, dissolve);
        }
    }

    private static void drawCoreLine(NHTrail trail, TrailStyle style, float alpha, float dissolve) {
        if (style.coreLineWidth <= 0f || style.coreLineAlpha <= 0f) return;

        int n = Math.min(trail.size(), MAX_POINTS);
        if (n < 2) return;

        float inv = 1f / (n - 1);
        float start = Math.max(0f, dissolve * 0.4f);
        float range = Math.max(0.001f, 1f - start);

        Blending.normal.apply();
        Draw.color(style.coreColor);

        for (int i = 0; i < n - 1; i++) {
            float u1 = i * inv;
            float u2 = (i + 1) * inv;
            if (u2 <= start) continue;

            float fu1 = Math.max(0f, (u1 - start) / range);
            float fu2 = (u2 - start) / range;

            float w = trail.width(i) * style.coreLineWidth *
                    Mathf.lerp(style.coreLineSpread, 1f, (float)Math.pow(fu1, style.widthPow));
            float a = alpha * style.coreLineAlpha * (float)Math.pow(fu1, style.alphaPow);
            if (a <= 0.004f) continue;

            Lines.stroke(w);
            Draw.alpha(a);
            Lines.line(trail.x(i), trail.y(i), trail.x(i + 1), trail.y(i + 1), false);
        }

        Lines.stroke(1f);
        Draw.blend();
    }

    private static void drawSmoke(NHTrail trail, TrailStyle style, Color color, float alpha) {
        int count = trail.smokeSize();
        if (count == 0 || style.smokeAlpha <= 0f) return;

        tmpSmoke.set(style.smokeColor == null ? color : style.smokeColor);
        if (style.smokeColor == null) tmpSmoke.lerp(Color.black, 0.45f);

        Blending.normal.apply();

        for (int i = 0; i < count; i++) {
            float life = trail.smokeLife(i);
            if (life <= 0f) continue;

            float age = trail.smokeAge(i);
            float f = age / life;
            if (f < 0f || f > 1f) continue;

            float size = trail.smokeSizeAt(i) * (0.7f + f * 2.2f);
            float a = alpha * style.smokeAlpha * (1f - f) * (1f - f);
            if (a <= 0.004f) continue;

            float x = trail.smokeX(i) + trail.smokeVx(i) * age;
            float y = trail.smokeY(i) + trail.smokeVy(i) * age;

            Draw.color(tmpSmoke);
            Draw.alpha(a);
            Draw.rect("circle", x, y, size * 2f, size * 2f);

            Draw.color(Color.black);
            Draw.alpha(a * 0.22f);
            Draw.rect("circle", x, y, size * 1.1f, size * 1.1f);
        }

        Blending.additive.apply();
        for (int i = 0; i < count; i += 4) {
            float life = trail.smokeLife(i);
            if (life <= 0f) continue;

            float age = trail.smokeAge(i);
            float f = age / life;
            if (f < 0f || f > 1f) continue;

            float size = trail.smokeSizeAt(i);
            float a = alpha * style.smokeAlpha * (1f - f) * (1f - f);
            if (a <= 0.004f) continue;

            float x = trail.smokeX(i) + trail.smokeVx(i) * age;
            float y = trail.smokeY(i) + trail.smokeVy(i) * age;

            Draw.color(style.wispColor == null ? tmpSmoke : style.wispColor);
            Draw.alpha(a * 1.4f);
            Draw.rect("circle", x, y, size * 0.45f, size * 0.45f);
        }

        Draw.blend();
    }

    private static void drawWisps(NHTrail trail, TrailStyle style, Color color, float alpha, float dissolve) {
        if (style.wispCount <= 0 || style.wispAlpha <= 0f) return;

        int n = Math.min(trail.size(), MAX_POINTS);
        if (n < 2) return;

        computeNormals(trail, n);
        float inv = 1f / (n - 1);
        float baseTime = Time.time * style.wispSpeed;

        if (style.additive) Blending.additive.apply();

        Lines.stroke(style.wispWidth);
        Draw.color(style.wispColor == null ? color : style.wispColor);

        for (int k = 0; k < style.wispCount; k++) {
            float phase = k * Mathf.PI2 / style.wispCount;

            for (int i = 0; i < n - 1; i++) {
                float u1 = i * inv;
                float u2 = (i + 1) * inv;
                if (u2 <= dissolve * 0.5f) continue;

                float o1 = Mathf.sin(u1 * style.wispFrequency * Mathf.PI2 + baseTime + phase)
                        * style.wispAmplitude * (0.15f + (float)Math.pow(u1, style.wispPow));
                float o2 = Mathf.sin(u2 * style.wispFrequency * Mathf.PI2 + baseTime + phase)
                        * style.wispAmplitude * (0.15f + (float)Math.pow(u2, style.wispPow));

                float x1 = trail.x(i) + normalsX[i] * o1;
                float y1 = trail.y(i) + normalsY[i] * o1;
                float x2 = trail.x(i + 1) + normalsX[i + 1] * o2;
                float y2 = trail.y(i + 1) + normalsY[i + 1] * o2;

                Draw.alpha(alpha * style.wispAlpha * (float)Math.pow(u2, 0.8f));
                Lines.line(x1, y1, x2, y2, false);
            }
        }

        Lines.stroke(1f);
        Draw.blend();
    }

    private static void drawShader(NHTrail trail, TrailStyle style, Color color, float alpha, float dissolve) {
        int count = buildShaderVertices(trail, style, color, alpha);
        if (count <= 0) return;

        Shader shader = NHShaders.trail;
        ensureMesh();

        Draw.flush();
        shader.bind();
        shader.setUniformMatrix4("u_proj", Core.camera.mat);
        shader.setUniformf("u_time", Time.time / 60f);
        shader.setUniformf("u_coreColor", style.coreColor.r, style.coreColor.g, style.coreColor.b);
        shader.setUniformf("u_glowColor", color.r, color.g, color.b);
        shader.setUniformf("u_coreWidth", Math.max(0.01f, style.coreScale / style.glowScale));
        shader.setUniformf("u_glowWidth", 1f);
        shader.setUniformf("u_dissolve", dissolve);
        shader.setUniformf("u_noiseScale", style.noiseScale);
        shader.setUniformf("u_flow", style.flowSpeed);
        shader.setUniformf("u_turbulence", style.turbulence);
        shader.setUniformf("u_edgeNoise", style.edgeNoise);

        float halfWidth = Math.max(0.01f, trail.width(trail.size() - 1) * style.glowScale * 0.5f);
        Color wispColor = style.wispColor == null ? style.coreColor : style.wispColor;

        shader.setUniformi("u_wispCount", Math.min(4, style.wispCount));
        shader.setUniformf("u_wispWidth", Mathf.clamp(style.wispWidth / halfWidth, 0.02f, 0.5f));
        shader.setUniformf("u_wispAmp", Mathf.clamp(style.wispAmplitude / halfWidth, 0f, 0.95f));
        shader.setUniformf("u_wispFreq", style.wispFrequency);
        shader.setUniformf("u_wispSpeed", style.wispSpeed);
        shader.setUniformf("u_wispPow", style.wispPow);
        shader.setUniformf("u_wispColor", wispColor.r, wispColor.g, wispColor.b);

        boolean cull = Gl.isEnabled(Gl.cullFace);
        if (cull) Gl.disable(Gl.cullFace);

        mesh.setVertices(buffer, 0, count);

        shader.setUniformf("u_coreAlpha", 0f);
        shader.setUniformf("u_glowAlpha", style.glowAlpha);
        shader.setUniformf("u_wideAlpha", style.wideAlpha);
        shader.setUniformf("u_headGlow", style.headGlow * 0.6f);
        shader.setUniformf("u_wispAlpha", 0f);
        Blending.additive.apply();
        mesh.render(shader, Gl.triangleStrip);

        Blending.normal.apply();
        shader.bind();
        shader.setUniformf("u_coreAlpha", style.coreAlpha);
        shader.setUniformf("u_glowAlpha", 0f);
        shader.setUniformf("u_wideAlpha", 0f);
        shader.setUniformf("u_headGlow", style.headGlow);
        shader.setUniformf("u_wispAlpha", style.wispAlpha);
        mesh.render(shader, Gl.triangleStrip);

        if (cull) Gl.enable(Gl.cullFace);
        Draw.blend();
    }

    private static void ensureMesh() {
        if (mesh == null) {
            mesh = new Mesh(false, MAX_POINTS * 2, 0,
                    VertexAttribute.position, VertexAttribute.color, VertexAttribute.texCoords);
        }
    }

    private static int buildShaderVertices(NHTrail trail, TrailStyle style, Color color, float alpha) {
        int n = Math.min(trail.size(), MAX_POINTS);
        if (n < 2) return 0;

        computeNormals(trail, n);
        float inv = 1f / (n - 1);
        int vi = 0;

        for (int i = 0; i < n; i++) {
            float u = i * inv;
            float spread = Mathf.lerp(style.tailSpread, 1f, (float)Math.pow(u, style.widthPow));
            float wob = Mathf.sin(u * style.wobbleFreq * Mathf.PI2 + Time.time * style.wobbleSpeed + trail.phase)
                    * style.wobbleAmp * (0.2f + u * 0.8f);
            float breathe = 1f + Mathf.sin(u * style.wobbleFreq * 3f * Mathf.PI2 + Time.time * style.wobbleSpeed * 2f + trail.phase) * 0.12f;
            float w = trail.width(i) * 0.5f * style.glowScale * miter[i] * spread * breathe;
            float nx = normalsX[i] * w;
            float ny = normalsY[i] * w;
            float x = trail.x(i) + normalsX[i] * wob;
            float y = trail.y(i) + normalsY[i] * wob;
            float a = alpha * (float)Math.pow(u, style.alphaPow);
            float packed = tmpColor.set(color).a(a).toFloatBits();

            vi = put(vi, x + nx, y + ny, packed, u, 0f);
            vi = put(vi, x - nx, y - ny, packed, u, 1f);
        }

        return vi;
    }

    private static int put(int i, float x, float y, float packed, float u, float v) {
        buffer[i++] = x;
        buffer[i++] = y;
        buffer[i++] = packed;
        buffer[i++] = u;
        buffer[i++] = v;
        return i;
    }

    private static void drawCPU(NHTrail trail, TrailStyle style, Color color, float alpha, float dissolve) {
        int n = Math.min(trail.size(), MAX_POINTS);
        if (n < 2) return;

        computeNormals(trail, n);
        float start = Math.max(0f, (dissolve - 0.1f) * 0.9f);

        Blending.additive.apply();
        drawPass(trail, style, color, alpha * style.wideAlpha, style.glowScale * 1.8f, n, start);
        drawPass(trail, style, color, alpha * style.glowAlpha, style.glowScale, n, start);

        Blending.normal.apply();
        drawPass(trail, style, color, alpha * style.bodyAlpha, 1f, n, start);
        drawPass(trail, style, style.coreColor, alpha * style.coreAlpha, style.coreScale, n, start);

        Draw.blend();
    }

    private static void drawPass(NHTrail trail, TrailStyle style, Color color, float alpha, float scale, int n, float start) {
        float inv = 1f / (n - 1);
        float range = Math.max(0.0001f, 1f - start);

        for (int i = 0; i < n - 1; i++) {
            float u1 = i * inv;
            float u2 = (i + 1) * inv;
            if (u2 <= start) continue;

            float fu1 = Math.max(0f, (u1 - start) / range);
            float fu2 = (u2 - start) / range;

            float spread1 = Mathf.lerp(style.tailSpread, 1f, (float)Math.pow(fu1, style.widthPow));
            float spread2 = Mathf.lerp(style.tailSpread, 1f, (float)Math.pow(fu2, style.widthPow));

            float breathe1 = 1f + Mathf.sin(fu1 * style.wobbleFreq * 3f * Mathf.PI2 + Time.time * style.wobbleSpeed * 2f + trail.phase) * 0.12f;
            float breathe2 = 1f + Mathf.sin(fu2 * style.wobbleFreq * 3f * Mathf.PI2 + Time.time * style.wobbleSpeed * 2f + trail.phase) * 0.12f;

            float w1 = trail.width(i) * 0.5f * miter[i] * spread1 * breathe1 * scale;
            float w2 = trail.width(i + 1) * 0.5f * miter[i + 1] * spread2 * breathe2 * scale;

            float a1 = alpha * (float)Math.pow(fu1, style.alphaPow);
            float a2 = alpha * (float)Math.pow(fu2, style.alphaPow);

            if (a1 <= 0.002f && a2 <= 0.002f) continue;

            float wob1 = Mathf.sin(fu1 * style.wobbleFreq * Mathf.PI2 + Time.time * style.wobbleSpeed + trail.phase)
                    * style.wobbleAmp * (0.2f + fu1 * 0.8f);
            float wob2 = Mathf.sin(fu2 * style.wobbleFreq * Mathf.PI2 + Time.time * style.wobbleSpeed + trail.phase)
                    * style.wobbleAmp * (0.2f + fu2 * 0.8f);

            float x1 = trail.x(i) + normalsX[i] * wob1;
            float y1 = trail.y(i) + normalsY[i] * wob1;
            float x2 = trail.x(i + 1) + normalsX[i + 1] * wob2;
            float y2 = trail.y(i + 1) + normalsY[i + 1] * wob2;

            float nx1 = normalsX[i] * w1;
            float ny1 = normalsY[i] * w1;
            float nx2 = normalsX[i + 1] * w2;
            float ny2 = normalsY[i + 1] * w2;

            float c1 = tmpColor.set(color).a(a1).toFloatBits();
            float c2 = tmpColor2.set(color).a(a2).toFloatBits();

            Fill.quad(
                    x1 + nx1, y1 + ny1, c1,
                    x1 - nx1, y1 - ny1, c1,
                    x2 - nx2, y2 - ny2, c2,
                    x2 + nx2, y2 + ny2, c2
            );
        }
    }

    private static void computeNormals(NHTrail trail, int n) {
        for (int i = 0; i < n; i++) {
            float tx;
            float ty;

            if (i == 0) {
                tx = trail.x(1) - trail.x(0);
                ty = trail.y(1) - trail.y(0);
            } else if (i == n - 1) {
                tx = trail.x(i) - trail.x(i - 1);
                ty = trail.y(i) - trail.y(i - 1);
            } else {
                tx = trail.x(i + 1) - trail.x(i - 1);
                ty = trail.y(i + 1) - trail.y(i - 1);
            }

            float len = Mathf.len(tx, ty);
            if (len < 0.0001f) {
                normalsX[i] = 0f;
                normalsY[i] = 1f;
            } else {
                normalsX[i] = -ty / len;
                normalsY[i] = tx / len;
            }
            miter[i] = 1f;
        }

        for (int i = 1; i < n - 1; i++) {
            float dot = normalsX[i - 1] * normalsX[i] + normalsY[i - 1] * normalsY[i];
            miter[i] = 1f / Mathf.clamp(dot, 0.45f, 0.999f);
        }
    }
}
