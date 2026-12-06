package newhorizon.util.func;

import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Point2;
import arc.math.geom.Vec2;
import arc.util.Time;
import mindustry.gen.Posc;

public class MathUtil {
    public static final float PI = 3.1415927f, pi = PI, halfPi = PI / 2;
    public static final float radiansToDegrees = 180f / PI;
    public static final float degreesToRadians = PI / 180;

    private static final int asinBits = 14;
    private static final int asinMask = ~(-1 << asinBits);
    private static final int asinCount = asinMask + 1;
    private static final float[] asinTable = new float[asinCount];
    private static final float radFull = PI * 2;
    private static final float sinToIndex = asinCount / 2f;

    private static final Vec2 tmp0 = new Vec2(), tmp1 = new Vec2(), tmp2 = new Vec2();

    static {
        for (int i = 0; i < asinCount; i++)
            asinTable[i] = (float) (Math.asin((i + 0.5f) / asinCount * 2 - 1) + radFull);

        asinTable[0] = radFull - halfPi;
        asinTable[asinTable.length - 1] = radFull + halfPi;
        asinTable[index(1.5f)] = halfPi + radFull;
        asinTable[index(0.5f)] = pi + halfPi + radFull;
    }

    public static int index(float sin) {
        return (int) ((sin + 1) * sinToIndex) & asinMask;
    }

    public static float acosRad(float cos) {
        return asinTable[index((float) Math.sqrt(1 - cos * cos))];
    }

    public static float asinDeg(float sin) {
        return asinTable[index(sin)] * radiansToDegrees;
    }

    /**
     * @param min minimum value for sin vale
     * @param max maximum value for max value
     * @return sin value based on time.
     */
    public static float timeValue(float min, float max) {
        return timeValue(min, max, 1, 0);
    }

    /**
     * @param min    minimum value for sin vale
     * @param max    maximum value for max value
     * @param period time for a full circle. in seconds
     * @return sin value based on time.
     */
    public static float timeValue(float min, float max, float period) {
        return timeValue(min, max, period, 0);
    }

    /**
     * @param min    minimum value for sin vale
     * @param max    maximum value for max value
     * @param period time for a full circle. in seconds
     * @param angle  shift angle for start, 0 - 360.
     * @return sin value based on time.
     */
    public static float timeValue(float min, float max, float period, float angle) {
        float time = (Time.time / (period / 6f)) + angle;
        float sin = Mathf.sinDeg(time);
        float scale = (max - min) / 2;
        float start = (max + min) / 2;

        return sin * scale + start;
    }

    public static float dst(Posc a, Posc b) {
        return Mathf.dst(a.x(), a.y(), b.x(), b.y());
    }

    public static float dst(Point2 a, Point2 b) {
        return Mathf.dst(a.x, a.y, b.x, b.y);
    }

    public static float dst(Vec2 a, Vec2 b) {
        return Mathf.dst(a.x, a.y, b.x, b.y);
    }

    public static float angle(Posc start, Posc end) {
        return Angles.angle(start.x(), start.y(), end.x(), end.y());
    }

    public static float angle(Point2 start, Point2 end) {
        return Angles.angle(start.x, start.y, end.x, end.y);
    }

    public static float angle(Vec2 start, Vec2 end) {
        return Angles.angle(start.x, start.y, end.x, end.y);
    }

    public static float angleBisector(float a, float b) {
        a = Mathf.mod(a, 360f);
        b = Mathf.mod(b, 360f);

        float delta = Math.abs(a - b);

        return (delta > 180 ? (a + b) / 2f + 180 : (a + b) / 2f) % 360;
    }

    public static float angelDistance(float start, float end) {
        start = Mathf.mod(start, 360f);
        end = Mathf.mod(end, 360f);

        return (end + 360 - start) % 360;
    }

    /**
     * Angel move from start to end, the distance is in 180 degrees
     */
    public static float angleRot(float start, float end, float progress) {
        tmp0.trns(start, 1);
        tmp1.trns(end, 1);
        return tmp2.set(tmp0).lerp(tmp1, progress).angle();
    }
}
