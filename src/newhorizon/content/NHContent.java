package newhorizon.content;

import arc.Core;
import arc.func.Cons;
import arc.graphics.Texture;
import arc.graphics.g2d.TextureRegion;
import arc.scene.style.TextureRegionDrawable;
import mindustry.Vars;
import mindustry.ctype.Content;
import mindustry.ctype.ContentType;
import mindustry.game.MapObjectives;
import mindustry.gen.Icon;
import mindustry.graphics.CacheLayer;
import mindustry.graphics.Layer;
import mindustry.world.meta.Attribute;
import newhorizon.NewHorizon;
import newhorizon.expand.block.distribution.platform.FloatPlatformDrawer;
import newhorizon.expand.entities.UltFire;
import newhorizon.expand.game.MapMarker.RaidIndicator;
import newhorizon.expand.logic.ThreatLevel;

public class NHContent extends Content {
    public static final float GRAVITY_TRAP_LAYER = Layer.light + 2.472f;
    public static final float HEX_SHIELD_LAYER = 76.172f;
    public static final float QUANTUM_LAYER = Layer.blockOver + 0.1919f;
    public static final float POWER_AREA = Layer.power + 0.114f;
    public static final float POWER_DYNAMIC = Layer.power + 0.514f;

    public static final int radioactive = 1 << 8;

    public static Texture smoothNoise, particleNoise, darkerNoise, noise;

    public static CacheLayer quantumLayer, luminousQuantumLayer, armorLayer;

    public static TextureRegion crossRegion, sourceCenter;
    public static TextureRegion icon, icon2, xenIcon, timeIcon, iconLevel, upgrade, upgrade2, ammoInfo;
    public static TextureRegion arrowRegion, pointerRegion, linkArrow, activeBoost, danger;
    public static TextureRegion beamLaser, beamLaserEnd, beamLaserInner, beamLaserInnerEnd;
    public static TextureRegion raid, objective, fleet, capture, adfsds;

    public static Attribute quantum, density;

    public static void loadPriority() {
        new NHContent().load();
    }

    public static void loadBeforeContentLoad() {
        // Cache layers and their shaders allocate OpenGL resources (FrameBuffers) during
        // construction.  A headless server has no Core.gl, so registering them here would
        // crash content loading before the server can finish starting.
        if (!Vars.headless) {
            CacheLayer.add(quantumLayer = new CacheLayer.ShaderLayer(NHShaders.quantum));
            CacheLayer.add(luminousQuantumLayer = new NHShaders.LuminousQuantumCacheLayer());
        } else {
            quantumLayer = luminousQuantumLayer = CacheLayer.normal;
        }
        quantum = Attribute.add("quantum");
        density = Attribute.add("density");
    }

    public static void loadLast() {
        ThreatLevel.init();
        MapObjectives.registerMarker(RaidIndicator::new);
    }

    @Override
    public ContentType getContentType() {
        return ContentType.error;
    }

    public void load() {
        if (Vars.headless) return;

        Icon.icons.put("midantha", new TextureRegionDrawable(region("midantha")));
        Icon.icons.put("nh", new TextureRegionDrawable(region("icon-2")));

        UltFire.load();

        crossRegion = Core.atlas.find("cross");
        sourceCenter = region("source-center");

        icon = region("icon-white");
        icon2 = region("icon-2");
        xenIcon = region("xen-icon");
        iconLevel = region("level-up");
        upgrade = region("upgrade");
        upgrade2 = region("upgrade2");
        ammoInfo = region("upgrade-info");

        arrowRegion = region("jump-gate-arrow");
        pointerRegion = region("jump-gate-pointer");
        linkArrow = region("linked-arrow");
        activeBoost = region("active-boost");
        danger = region("danger");

        beamLaser = region("stream-beam");
        beamLaserEnd = region("stream-beam-end");
        beamLaserInner = region("stream-beam-inner");
        beamLaserInnerEnd = region("stream-beam-inner-end");

        raid = region("event-default-raid-t1");
        objective = region("objective");
        fleet = region("fleet");
        capture = region("capture");
        adfsds = region("ADFSDS");

        FloatPlatformDrawer.load();

        smoothNoise = loadNoiseTex("smooth-noise");
        particleNoise = loadNoiseTex("particle-noise");
        darkerNoise = loadNoiseTex("darker-noise");
        noise = loadNoiseTex("noise");
    }

    private static TextureRegion region(String name) {
        return Core.atlas.find(NewHorizon.name(name));
    }

    private static Texture loadNoiseTex(String name) {
        return loadTex(name, t -> {
            t.setFilter(Texture.TextureFilter.linear);
            t.setWrap(Texture.TextureWrap.repeat);
        });
    }

    private static Texture loadTex(String name, Cons<Texture> modifier) {
        Texture tex = new Texture(NewHorizon.MOD.root.child("textures").child(name + (name.endsWith(".png") ? "" : ".png")));
        modifier.get(tex);

        return tex;
    }
}
