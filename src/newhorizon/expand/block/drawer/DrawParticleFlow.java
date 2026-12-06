package newhorizon.expand.block.drawer;

import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.gen.Building;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.world.draw.DrawBlock;

public class DrawParticleFlow extends DrawBlock {
    public float startX, startY, endX, endY;
    public float length = 1.5f, stroke = 1.1f;
    public float range = 5f;
    public Color color = Pal.techBlue.cpy().lerp(Color.white, 0.4f);
    public float particleAlpha = 1f, particleLife = 90f;
    public int particles = 45;
    public boolean ignoreRot2_3 = false;

    @Override
    public void draw(Building build) {
        Tmp.v1.set(startX, startY).rotate(getRot(build)).add(build);
        Tmp.v2.set(endX, endY).rotate(getRot(build)).add(build);
        drawFlow(Tmp.v1.x, Tmp.v1.y, Tmp.v2.x, Tmp.v2.y, color, build.warmup(), build.id);
    }

    public void drawFlow(float sourceX, float sourceY, float targetX, float targetY, Color flowColor, float warmup, int seed) {
        warmup = Mathf.clamp(warmup) * flowColor.a;
        if (warmup <= 0.001f) return;

        float previousZ = Draw.z();
        Blending previousBlend = Draw.getBlend();
        float layer = Layer.power + 0.2f;
        float beamX = targetX - sourceX, beamY = targetY - sourceY;
        float distance = Mathf.len(beamX, beamY);
        float phase = Mathf.randomSeed(seed, Mathf.PI2);

        if (distance > 0.001f) {
            Draw.z(layer - 0.001f);
            Draw.blend(Blending.additive);
            drawHelix(sourceX, sourceY, beamX, beamY, distance, flowColor, warmup, phase, false);

            Draw.z(layer);
            Draw.blend(Blending.normal);
            drawBeam(sourceX, sourceY, beamX, beamY, distance, flowColor, warmup, phase, false);

            Draw.z(layer + 0.001f);
            Draw.blend(Blending.additive);
            drawBeam(sourceX, sourceY, beamX, beamY, distance, flowColor, warmup, phase, true);

            Draw.z(layer + 0.002f);
            drawHelix(sourceX, sourceY, beamX, beamY, distance, flowColor, warmup, phase, true);
            drawPackets(sourceX, sourceY, beamX, beamY, distance, flowColor, warmup, phase);
            Drawf.light(sourceX, sourceY, targetX, targetY, 18f * warmup, flowColor, warmup * 0.45f);
        }

        Draw.z(layer + 0.003f);
        Draw.blend(Blending.additive);
        float directionX = distance > 0.001f ? beamX / distance : 1f;
        float directionY = distance > 0.001f ? beamY / distance : 0f;
        drawNode(sourceX, sourceY, directionX, directionY, flowColor, warmup, phase);
        if (distance > 0.001f) {
            drawNode(targetX, targetY, directionX, directionY, flowColor, warmup, phase + Mathf.PI);
        }

        Draw.blend(previousBlend);
        Draw.reset();
        Draw.z(previousZ);
    }

    private void drawBeam(float sourceX, float sourceY, float beamX, float beamY, float distance,
                          Color flowColor, float warmup, float phase, boolean glow) {
        int segments = Mathf.clamp(Mathf.ceil(distance / 3f), 2, 48);
        float previousX = sourceX, previousY = sourceY;
        float previousRadius = beamRadius(0f, distance, warmup, phase);
        for (int segment = 1; segment <= segments; segment++) {
            float progress = segment / (float)segments;
            float currentX = sourceX + beamX * progress, currentY = sourceY + beamY * progress;
            float radius = beamRadius(progress, distance, warmup, phase);
            if (glow) {
                glowLine(previousX, previousY, currentX, currentY, previousRadius * 2.8f, radius * 2.8f,
                        flowColor, warmup * 0.14f);
                glowLine(previousX, previousY, currentX, currentY, previousRadius * 0.4f, radius * 0.4f,
                        Tmp.c3.set(flowColor).lerp(Color.white, 0.5f), warmup * 0.45f);
            } else {
                glowLine(previousX, previousY, currentX, currentY, previousRadius, radius,
                        flowColor, warmup * 0.8f);
            }
            previousX = currentX;
            previousY = currentY;
            previousRadius = radius;
        }
    }

    private float beamRadius(float progress, float distance, float warmup, float phase) {
        float pressure = 1f + Mathf.sin(progress * distance * 0.35f - Time.time * 0.12f + phase) * 0.1f;
        return (0.8f + stroke) * (0.8f + Mathf.sin(progress * Mathf.PI) * 0.2f) * pressure * warmup;
    }

    private float orbit(float progress, float distance, float phase, float radius) {
        return Mathf.sin(progress * Mathf.PI) * Mathf.sin(orbitAngle(progress, distance, phase)) * radius;
    }

    private float orbitAngle(float progress, float distance, float phase) {
        return progress * distance * Mathf.PI2 / 22f - Time.time * 0.075f + phase;
    }

    private void drawHelix(float sourceX, float sourceY, float beamX, float beamY, float distance,
                           Color flowColor, float warmup, float phase, boolean front) {
        int segments = Mathf.clamp(Mathf.ceil(distance / 0.85f), 4, 128);
        float normalX = -beamY / distance, normalY = beamX / distance;
        float radius = Math.min(Math.max(range, 0f) * 0.65f, distance * 0.18f) * warmup;
        for (int strand = 0; strand < 2; strand++) {
            float strandPhase = phase + strand * Mathf.PI;
            float previousX = sourceX, previousY = sourceY;
            float strandWidth = (0.45f + stroke * 0.3f) * warmup;
            float previousWidth = strandWidth * (0.8f + Mathf.cos(orbitAngle(0f, distance, strandPhase)) * 0.2f);
            for (int segment = 1; segment <= segments; segment++) {
                float progress = segment / (float)segments;
                float offset = orbit(progress, distance, strandPhase, radius);
                float currentX = sourceX + beamX * progress + normalX * offset;
                float currentY = sourceY + beamY * progress + normalY * offset;
                float depth = Mathf.cos(orbitAngle((segment - 0.5f) / segments, distance, strandPhase));
                float width = strandWidth * (0.8f + Mathf.cos(orbitAngle(progress, distance, strandPhase)) * 0.2f);
                if ((depth >= 0f) == front) {
                    float alpha = (0.34f + depth * 0.16f) * warmup;
                    glowStrip(previousX, previousY, currentX, currentY, previousWidth * 2.3f, width * 2.3f,
                            normalX, normalY, flowColor, alpha * 0.25f);
                    glowStrip(previousX, previousY, currentX, currentY, previousWidth * 0.35f, width * 0.35f,
                            normalX, normalY, Tmp.c3.set(flowColor).lerp(Color.white, 0.35f), alpha);
                }
                previousX = currentX;
                previousY = currentY;
                previousWidth = width;
            }
        }
    }

    private void drawPackets(float sourceX, float sourceY, float beamX, float beamY, float distance,
                             Color flowColor, float warmup, float phase) {
        int count = Math.max(0, Math.min(particles, Mathf.ceil(distance / 14f)));
        float lifetime = Math.max(1f, particleLife) * Mathf.sqrt(Math.max(distance, 12f) / 48f);
        float normalX = -beamY / distance, normalY = beamX / distance;
        float orbitRadius = Math.min(Math.max(range, 0f) * 0.65f, distance * 0.18f) * warmup;
        float tail = Math.min(0.2f, (Math.max(length, 0f) * 3.5f + 3f) / distance);
        for (int index = 0; index < count; index++) {
            float progress = Mathf.mod(Time.time / lifetime + index / (float)count + phase / Mathf.PI2, 1f);
            float travel = progress * progress * (3f - 2f * progress);
            float fade = Mathf.clamp(Math.min(travel, 1f - travel) * distance / 3f);
            float alpha = Mathf.clamp(particleAlpha) * warmup * fade;
            if (alpha <= 0.001f) continue;

            float strandPhase = phase + (index % 2) * Mathf.PI;
            float offset = orbit(travel, distance, strandPhase, orbitRadius);
            float headX = sourceX + beamX * travel + normalX * offset;
            float headY = sourceY + beamY * travel + normalY * offset;
            float radius = (0.7f + stroke * 0.6f) * warmup * fade;
            float previousX = headX, previousY = headY, previousRadius = radius;
            for (int segment = 1; segment <= 6; segment++) {
                float trail = Math.max(0f, travel - tail * segment / 6f);
                float trailOffset = orbit(trail, distance, strandPhase, orbitRadius);
                float trailX = sourceX + beamX * trail + normalX * trailOffset;
                float trailY = sourceY + beamY * trail + normalY * trailOffset;
                float trailRadius = radius * (1f - segment / 6f);
                glowStrip(previousX, previousY, trailX, trailY, previousRadius, trailRadius,
                        normalX, normalY, Tmp.c3.set(flowColor).lerp(Color.white, 0.6f), alpha * 0.5f);
                previousX = trailX;
                previousY = trailY;
                previousRadius = trailRadius;
            }
            Fill.light(headX, headY, 16, radius * 2.8f,
                    Tmp.c1.set(flowColor).a(alpha * 0.25f), Tmp.c2.set(flowColor).a(0f));
            Fill.light(headX, headY, 16, radius,
                    Tmp.c1.set(flowColor).lerp(Color.white, 0.65f).a(alpha * 0.85f), Tmp.c2.set(flowColor).a(0f));
        }
    }

    private void drawNode(float centerX, float centerY, float directionX, float directionY, Color flowColor, float warmup, float phase) {
        float radius = (1.5f + stroke * 0.8f) * warmup * (1f + Mathf.sin(Time.time * 0.08f + phase) * 0.06f);
        Fill.light(centerX, centerY, 24, radius * 3.5f,
                Tmp.c1.set(flowColor).a(warmup * 0.22f), Tmp.c2.set(flowColor).a(0f));
        Fill.light(centerX, centerY, 20, radius * 1.6f,
                Tmp.c1.set(flowColor).a(warmup * 0.38f), Tmp.c2.set(flowColor).a(0f));
        Fill.light(centerX, centerY, 20, radius,
                Tmp.c1.set(flowColor).lerp(Color.white, 0.75f).a(warmup * 0.7f), Tmp.c2.set(flowColor).a(0f));
        for (int side = -1; side <= 1; side += 2) {
            glowLine(centerX, centerY, centerX + directionX * radius * 2f * side, centerY + directionY * radius * 2f * side,
                    radius * 0.18f, 0f, Tmp.c3.set(flowColor).lerp(Color.white, 0.7f), warmup * 0.3f);
        }
        Draw.color(flowColor, Color.white, 0.25f);
        Draw.alpha(warmup * 0.45f);
        Lines.stroke(0.3f * warmup);
        float rotation = Time.time * 1.4f + phase * Mathf.radDeg;
        Lines.arc(centerX, centerY, radius * 1.35f, 0.18f, rotation, 12);
        Lines.arc(centerX, centerY, radius * 1.35f, 0.18f, rotation + 180f, 12);
        Drawf.light(centerX, centerY, 28f * warmup, flowColor, warmup * 0.7f);
    }

    private void glowLine(float startX, float startY, float endX, float endY, float startRadius, float endRadius,
                          Color tint, float alpha) {
        float deltaX = endX - startX, deltaY = endY - startY;
        float distance = Mathf.len(deltaX, deltaY);
        if (distance <= 0.001f || alpha <= 0.001f) return;

        glowStrip(startX, startY, endX, endY, startRadius, endRadius,
                -deltaY / distance, deltaX / distance, tint, alpha);
    }

    private void glowStrip(float startX, float startY, float endX, float endY, float startRadius, float endRadius,
                           float normalX, float normalY, Color tint, float alpha) {
        float centerColor = Tmp.c1.set(tint).a(alpha).toFloatBits();
        float edgeColor = Tmp.c2.set(tint).a(0f).toFloatBits();
        for (int side = -1; side <= 1; side += 2) {
            Fill.quad(startX, startY, centerColor, endX, endY, centerColor,
                    endX + normalX * endRadius * side, endY + normalY * endRadius * side, edgeColor,
                    startX + normalX * startRadius * side, startY + normalY * startRadius * side, edgeColor);
        }
    }

    public float getRot(Building build) {
        int rotation = ignoreRot2_3 ? build.rotation % 2 : build.rotation;
        return rotation * 90;
    }
}
