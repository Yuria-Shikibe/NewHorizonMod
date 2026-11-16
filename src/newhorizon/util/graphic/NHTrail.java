package newhorizon.util.graphic;

import arc.graphics.Color;
import arc.math.Mathf;
import arc.struct.FloatSeq;
import arc.util.Time;

public class NHTrail {
    public static final int STRIDE = 3;
    public static final int SMOKE_STRIDE = 7;

    public int maxPoints = 48;
    public float minStep = 4f;
    public float phase = Mathf.random(360f);
    public float seedX, seedY;
    public TrailStyle style;
    public Color color;

    protected final FloatSeq points = new FloatSeq(64 * STRIDE);
    protected final FloatSeq smoke = new FloatSeq(32 * SMOKE_STRIDE);
    protected float lastX, lastY, lastWidth;
    protected float sampleDistance;
    protected float smokeDistance;
    protected float headX, headY, headWidth;
    protected boolean started;

    public NHTrail() {
    }

    public NHTrail(int maxPoints) {
        this.maxPoints = maxPoints;
    }

    public int size() {
        return points.size / STRIDE;
    }

    public boolean isEmpty() {
        return points.size == 0;
    }

    public void clear() {
        points.clear();
        smoke.clear();
        started = false;
        sampleDistance = 0f;
        smokeDistance = 0f;
        phase = Mathf.random(360f);
    }

    public float x(int index) {
        return points.items[index * STRIDE];
    }

    public float y(int index) {
        return points.items[index * STRIDE + 1];
    }

    public float width(int index) {
        return points.items[index * STRIDE + 2];
    }

    public float headX() {
        return headX;
    }

    public float headY() {
        return headY;
    }

    public float headWidth() {
        return headWidth;
    }

    public void setHead(float x, float y, float width) {
        headX = x;
        headY = y;
        headWidth = width;
    }

    public void seed(int id) {
        seedX = (id * 0.6180339f % 1f) * 97f;
        seedY = (id * 0.4142135f % 1f) * 89f;
    }

    public void update(float x, float y, float width, float delta) {
        headX = x;
        headY = y;
        headWidth = width;

        if (!started) {
            addPoint(x, y, width);
            lastX = x;
            lastY = y;
            lastWidth = width;
            started = true;
            sampleDistance = 0f;
            return;
        }

        float dx = x - lastX;
        float dy = y - lastY;
        float dist = Mathf.len(dx, dy);
        if (dist < 0.0001f) {
            lastWidth = Mathf.lerp(lastWidth, width, 0.35f);
            return;
        }

        float step = Math.max(minStep, 0.001f);
        int count = Math.min((int)(dist / step), Math.max(1, maxPoints));
        if (count > 0) {
            float inv = 1f / dist;
            for (int i = 1; i <= count; i++) {
                float f = (i * step) * inv;
                addPoint(
                        Mathf.lerp(lastX, x, f),
                        Mathf.lerp(lastY, y, f),
                        Mathf.lerp(lastWidth, width, f)
                );
            }

            int last = points.size - STRIDE;
            lastX = points.items[last];
            lastY = points.items[last + 1];
            lastWidth = points.items[last + 2];
        }

        trim();

        if (style != null && style.smoke && style.smokeSpacing > 0f) {
            smokeDistance += dist;
            while (smokeDistance >= style.smokeSpacing) {
                smokeDistance -= style.smokeSpacing;
                if (smokeSize() >= style.smokeMax) continue;
                addSmoke(x, y, -dx * style.smokeDrift, -dy * style.smokeDrift);
            }
        }
    }

    protected void addPoint(float x, float y, float width) {
        points.add(x, y, Math.max(0.001f, width));
    }

    protected void addSmoke(float x, float y, float vx, float vy) {
        smoke.add(
                x + Mathf.range(style.smokeSpread),
                y + Mathf.range(style.smokeSpread),
                vx,
                vy
        );
        smoke.add(
                Time.time,
                style.smokeLife * Mathf.random(0.75f, 1.25f),
                style.smokeSize * Mathf.random(0.75f, 1.25f)
        );

        int excess = smokeSize() - style.smokeMax;
        if (excess > 0) smoke.removeRange(0, excess * SMOKE_STRIDE - 1);
    }

    public int smokeSize() {
        return smoke.size / SMOKE_STRIDE;
    }

    public float smokeX(int index) {
        return smoke.items[index * SMOKE_STRIDE];
    }

    public float smokeY(int index) {
        return smoke.items[index * SMOKE_STRIDE + 1];
    }

    public float smokeVx(int index) {
        return smoke.items[index * SMOKE_STRIDE + 2];
    }

    public float smokeVy(int index) {
        return smoke.items[index * SMOKE_STRIDE + 3];
    }

    public float smokeAge(int index) {
        return Time.time - smoke.items[index * SMOKE_STRIDE + 4];
    }

    public float smokeLife(int index) {
        return smoke.items[index * SMOKE_STRIDE + 5];
    }

    public float smokeSizeAt(int index) {
        return smoke.items[index * SMOKE_STRIDE + 6];
    }

    protected void trim() {
        int excess = size() - maxPoints;
        if (excess > 0) points.removeRange(0, excess * STRIDE - 1);
    }

    public NHTrail copy() {
        NHTrail out = new NHTrail(maxPoints);
        for (int i = 0; i < points.size; i++) out.points.add(points.items[i]);
        for (int i = 0; i < smoke.size; i++) out.smoke.add(smoke.items[i]);
        out.lastX = lastX;
        out.lastY = lastY;
        out.lastWidth = lastWidth;
        out.sampleDistance = sampleDistance;
        out.smokeDistance = smokeDistance;
        out.headX = headX;
        out.headY = headY;
        out.headWidth = headWidth;
        out.started = started;
        out.phase = phase;
        out.seedX = seedX;
        out.seedY = seedY;
        out.style = style;
        out.color = color;
        return out;
    }
}
