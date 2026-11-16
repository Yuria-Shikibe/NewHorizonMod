package newhorizon.util.graphic;

import arc.graphics.Color;

public class TrailStyle {
    public float widthPow = 0.85f;
    public float tailWidth = 0.12f;
    public float tailSpread = 1.8f;
    public float widthScale = 2.5f;
    public float alphaPow = 0.8f;
    public float strandScale = 18f;
    public float strandStrength = 0.5f;
    public float noiseWorldScale = 0.12f;
    public float strandWorldScale = 0.28f;
    public float edgeWorldScale = 0.08f;
    public Color tailColor;

    public float wobbleAmp = 2.5f;
    public float wobbleFreq = 1.5f;
    public float wobbleSpeed = 0.03f;
    public float turbulence = 0.6f;
    public float edgeNoise = 6f;

    public float bodyAlpha = 0.85f;
    public float glowAlpha = 0.32f;
    public float coreAlpha = 0.92f;
    public float coreLineWidth = 0.8f;
    public float coreLineAlpha = 1f;
    public float coreLineSpread = 1.1f;

    public float glowScale = 3.2f;
    public float coreScale = 0.42f;
    public float headGlow = 0.65f;
    public float wideAlpha = 0.12f;

    public float dissolve = 0.18f;
    public float noiseScale = 6f;
    public float flowSpeed = 0.12f;

    public boolean additive = true;
    public boolean shader = true;

    public int wispCount = 0;
    public Color wispColor;
    public float wispWidth = 1f;
    public float wispAmplitude = 5f;
    public float wispFrequency = 2f;
    public float wispSpeed = 0.04f;
    public float wispAlpha = 0.5f;
    public float wispPow = 0.7f;

    public boolean smoke = false;
    public float smokeSpacing = 20f;
    public float smokeLife = 30f;
    public float smokeSize = 6f;
    public float smokeAlpha = 0.25f;
    public float smokeSpread = 4f;
    public float smokeDrift = 0.15f;
    public int smokeMax = 40;
    public Color smokeColor;

    public Color coreColor = Color.white.cpy();

    public int maxPoints = 48;
    public float minStep = 4f;
    public float fadeLife = 26f;
    public float fadeDissolve = 0.75f;
}
