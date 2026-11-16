package newhorizon.util.graphic;

import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.Gl;
import arc.graphics.Mesh;
import arc.graphics.VertexAttribute;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.graphics.gl.Shader;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.Vars;
import newhorizon.NHSetting;
import newhorizon.content.NHShaders;

public class NHTrailPolyRenderer {
    public static final int MAX_POINTS = 128;

    private static final int FLOATS_PER_VERTEX = 4;
    private static final float[] buffer = new float[MAX_POINTS * 2 * FLOATS_PER_VERTEX];
    private static final float[] posX = new float[MAX_POINTS];
    private static final float[] posY = new float[MAX_POINTS];
    private static final float[] width = new float[MAX_POINTS];
    private static final float[] normX = new float[MAX_POINTS];
    private static final float[] normY = new float[MAX_POINTS];
    private static final float[] miter = new float[MAX_POINTS];
    private static final float[] uArr = new float[MAX_POINTS];
    private static final Color tmpColor = new Color();

    private static Mesh mesh;
    public static boolean useShader = true;

    public static void draw(NHTrail trail) {
        if (trail == null) return;
        draw(trail, 1f, trail.style == null ? 0f : trail.style.dissolve);
    }

    public static void draw(NHTrail trail, float alpha, float dissolve) {
        if (trail == null || trail.size() < 1) return;

        TrailStyle style = trail.style;
        if (style == null) return;

        Color color = trail.color == null ? Color.white : trail.color;

        if (useShader && style.shader && !Vars.headless && NHShaders.trailPoly != null && NHSetting.enableDetails()) {
            drawShader(trail, style, color, alpha, dissolve);
        } else {
            drawFallback(trail, style, color, alpha);
        }
    }

    private static int fill(NHTrail trail, TrailStyle style) {
        int size = trail.size();
        int raw = Math.min(size, MAX_POINTS - 1);

        for (int i = 0; i < raw; i++) {
            int index = raw == size ? i : Math.round(i * (size - 1f) / Math.max(1f, raw - 1f));
            posX[i] = trail.x(index);
            posY[i] = trail.y(index);
            width[i] = trail.width(index);
        }

        posX[raw] = trail.headX();
        posY[raw] = trail.headY();
        width[raw] = trail.headWidth();

        int n = raw + 1;
        if (n < 2) return 0;

        computeNormals(n);

        float total = 0f;
        for (int i = 1; i < n; i++) {
            total += Mathf.len(posX[i] - posX[i - 1], posY[i] - posY[i - 1]);
        }
        if (total < 0.001f) return 0;

        float cum = 0f;
        uArr[0] = 0f;
        for (int i = 1; i < n; i++) {
            cum += Mathf.len(posX[i] - posX[i - 1], posY[i] - posY[i - 1]);
            uArr[i] = cum / total;
        }

        float maxSpread = Math.max(1f, style.tailSpread);
        float geomScale = style.widthScale * maxSpread;

        for (int i = 0; i < n; i++) {
            float half = width[i] * 0.5f * geomScale * miter[i];
            float nx = normX[i] * half;
            float ny = normY[i] * half;
            int offset = i * FLOATS_PER_VERTEX * 2;

            buffer[offset] = posX[i] + nx;
            buffer[offset + 1] = posY[i] + ny;
            buffer[offset + 2] = uArr[i];
            buffer[offset + 3] = -1f;

            buffer[offset + 4] = posX[i] - nx;
            buffer[offset + 5] = posY[i] - ny;
            buffer[offset + 6] = uArr[i];
            buffer[offset + 7] = 1f;
        }

        return n;
    }

    private static void drawShader(NHTrail trail, TrailStyle style, Color color, float alpha, float dissolve) {
        int n = fill(trail, style);
        if (n < 2) return;

        Shader shader = NHShaders.trailPoly;
        ensureMesh();

        tmpColor.set(style.tailColor == null ? color : style.tailColor);
        if (style.tailColor == null) tmpColor.lerp(Color.gray, 0.5f);

        Draw.flush();
        shader.bind();
        shader.setUniformMatrix4("u_proj", Draw.proj());
        shader.setUniformf("u_time", Time.time / 60f);
        shader.setUniformf("u_seed", trail.seedX, trail.seedY);
        shader.setUniformf("u_color", color.r, color.g, color.b);
        shader.setUniformf("u_headColor", style.coreColor.r, style.coreColor.g, style.coreColor.b);
        shader.setUniformf("u_tailColor", tmpColor.r, tmpColor.g, tmpColor.b);
        shader.setUniformf("u_alpha", alpha);
        shader.setUniformf("u_alphaPow", style.alphaPow);
        shader.setUniformf("u_spread", Math.max(0f, style.tailSpread - 1f));
        shader.setUniformf("u_spreadPow", style.widthPow);
        shader.setUniformf("u_maxSpread", Math.max(1f, style.tailSpread));
        shader.setUniformf("u_dissolve", dissolve);
        shader.setUniformf("u_flow", style.flowSpeed);
        shader.setUniformf("u_turbulence", style.turbulence);
        shader.setUniformf("u_strandStrength", style.strandStrength);
        shader.setUniformf("u_noiseWorldScale", style.noiseWorldScale);
        shader.setUniformf("u_strandWorldScale", style.strandWorldScale);
        shader.setUniformf("u_edgeWorldScale", style.edgeWorldScale);

        boolean cull = Gl.isEnabled(Gl.cullFace);
        if (cull) Gl.disable(Gl.cullFace);

        Blending.normal.apply();
        mesh.setVertices(buffer, 0, n * 2 * FLOATS_PER_VERTEX);
        mesh.render(shader, Gl.triangleStrip);

        if (cull) Gl.enable(Gl.cullFace);
        Draw.blend();
    }

    private static void computeNormals(int n) {
        float lastTx = 1f;
        float lastTy = 0f;

        for (int i = 0; i < n; i++) {
            float tx;
            float ty;

            if (i == 0) {
                tx = posX[1] - posX[0];
                ty = posY[1] - posY[0];
            } else if (i == n - 1) {
                tx = posX[i] - posX[i - 1];
                ty = posY[i] - posY[i - 1];
            } else {
                tx = posX[i + 1] - posX[i - 1];
                ty = posY[i + 1] - posY[i - 1];
            }

            float len = Mathf.len(tx, ty);
            if (len < 0.0001f) {
                tx = lastTx;
                ty = lastTy;
                len = Mathf.len(tx, ty);
            } else {
                lastTx = tx;
                lastTy = ty;
            }

            if (len < 0.0001f) {
                normX[i] = 0f;
                normY[i] = 1f;
            } else {
                normX[i] = -ty / len;
                normY[i] = tx / len;
            }
            miter[i] = 1f;
        }

        for (int i = 1; i < n - 1; i++) {
            float dot = normX[i - 1] * normX[i] + normY[i - 1] * normY[i];
            miter[i] = 1f / Mathf.clamp(dot, 0.45f, 0.999f);
        }
    }

    private static void drawFallback(NHTrail trail, TrailStyle style, Color color, float alpha) {
        int n = trail.size();
        if (n < 1) return;

        Blending.normal.apply();
        Draw.color(color);

        for (int i = 0; i < n - 1; i++) {
            Lines.stroke(trail.width(i) * 0.8f);
            Draw.alpha(alpha * Mathf.clamp(i / (n - 1f)));
            Lines.line(trail.x(i), trail.y(i), trail.x(i + 1), trail.y(i + 1), false);
        }

        Lines.stroke(1f);
        Draw.blend();
    }

    private static void ensureMesh() {
        if (mesh == null) {
            mesh = new Mesh(false, MAX_POINTS * 2, 0, VertexAttribute.position, VertexAttribute.texCoords);
        }
    }
}
