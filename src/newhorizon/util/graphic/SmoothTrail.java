package newhorizon.util.graphic;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Angles;
import arc.math.Mathf;
import mindustry.graphics.Trail;
import newhorizon.util.struct.Vec2Seq;

public class SmoothTrail extends Trail {
    private final float[] distances;

    public SmoothTrail(int length) {
        super(length);
        distances = new float[length + 2];
    }

    @Override
    public void draw(Color color, float width) {
        int count = size();
        if (count < 2 || count >= distances.length) return;

        float[] items = points.items;
        int n = points.size;

        float total = 0f;
        distances[0] = 0f;
        for (int i = 1; i < count; i++) {
            total += Mathf.dst(items[(i - 1) * 3], items[(i - 1) * 3 + 1], items[i * 3], items[i * 3 + 1]);
            distances[i] = total;
        }
        if (lastX != -1f) {
            total += Mathf.dst(items[(count - 1) * 3], items[(count - 1) * 3 + 1], lastX, lastY);
        }
        distances[count] = total;
        if (total <= 0.001f) return;

        Draw.color(color);
        float previousAngle = lastAngle;

        for (int i = 0; i < n; i += 3) {
            int index = i / 3;
            float x1 = items[i], y1 = items[i + 1], w1 = items[i + 2];
            float x2, y2, w2;
            float d1 = distances[index], d2;

            if (i < n - 3) {
                x2 = items[i + 3];
                y2 = items[i + 4];
                w2 = items[i + 5];
                d2 = distances[index + 1];

                if (i == 0 && n >= (length - 1) * 3) {
                    x1 = Mathf.lerp(x1, x2, counter);
                    y1 = Mathf.lerp(y1, y2, counter);
                    w1 = Mathf.lerp(w1, w2, counter);
                    d1 = Mathf.lerp(d1, d2, counter);
                }
            } else {
                x2 = lastX;
                y2 = lastY;
                w2 = lastW;
                d2 = distances[count];
            }

            if (w1 <= 0.001f || w2 <= 0.001f) continue;

            float z2 = -Angles.angleRad(x1, y1, x2, y2);
            float z1 = i == 0 ? z2 : previousAngle;
            float f1 = d1 / total;
            float f2 = d2 / total;

            float cx = Mathf.sin(z1) * f1 * width * w1;
            float cy = Mathf.cos(z1) * f1 * width * w1;
            float nx = Mathf.sin(z2) * f2 * width * w2;
            float ny = Mathf.cos(z2) * f2 * width * w2;

            Fill.quad(
                    x1 - cx, y1 - cy,
                    x1 + cx, y1 + cy,
                    x2 + nx, y2 + ny,
                    x2 - nx, y2 - ny
            );

            previousAngle = z2;
        }

        Draw.reset();
    }

    public Vec2Seq toSeq() {
        Vec2Seq seq = new Vec2Seq(size() + 1);
        float[] items = points.items;
        for (int i = 0; i < points.size; i += 3) {
            seq.add(items[i], items[i + 1]);
        }
        if (lastX != -1f) seq.add(lastX, lastY);
        return seq;
    }
}
