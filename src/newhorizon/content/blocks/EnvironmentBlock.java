package newhorizon.content.blocks;

import arc.graphics.Blending;
import arc.graphics.g2d.*;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Position;
import arc.math.geom.Rect;
import arc.math.geom.Vec2;
import arc.scene.ui.layout.Scl;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.effect.MultiEffect;
import mindustry.graphics.Drawf;
import mindustry.gen.Fire;
import mindustry.graphics.Trail;
import mindustry.type.UnitType;
import mindustry.ui.Fonts;
import newhorizon.NHSetting;
import newhorizon.expand.entities.UltFire;
import newhorizon.util.func.NHFunc;
import newhorizon.util.func.NHInterp;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.NHTrail;
import newhorizon.util.graphic.NHTrailPolyRenderer;
import newhorizon.util.struct.Vec2Seq;
import static arc.graphics.g2d.Draw.rect;
import static arc.graphics.g2d.Draw.*;
import static arc.graphics.g2d.Lines.*;
import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;
import arc.Core;
import arc.func.Cons;
import arc.graphics.Color;
import mindustry.content.Blocks;
import mindustry.content.StatusEffects;
import mindustry.graphics.CacheLayer;
import mindustry.graphics.Layer;
import mindustry.graphics.MultiPacker;
import mindustry.graphics.Pal;
import mindustry.world.Block;
import mindustry.world.blocks.environment.*;
import mindustry.world.meta.Attribute;
import newhorizon.NewHorizon;
import newhorizon.content.NHColor;
import newhorizon.content.NHContent;
import newhorizon.content.NHItems;
import newhorizon.content.NHLiquids;
import newhorizon.content.NHSounds;
import newhorizon.content.FxPresets;
import newhorizon.content.NHStatusEffects;
import newhorizon.expand.block.environment.PlateFloor;
import newhorizon.expand.block.environment.TiledFloor;
import newhorizon.util.graphic.OptionalMultiEffect;

import static arc.graphics.g2d.Draw.color;
import static arc.math.Angles.randLenVectors;

public class EnvironmentBlock {
    public static Block
            metalFloorPlain, labFloorLight, labFloorDark,
            metalWall, metalWallQuantum, metalTower, metalGround, metalGroundQuantum, metalGroundHeat,
            metalScarp, metalVent,
            oreCopperDense, oreLeadDense, oreScrapDense, oreCoalDense, oreTitaniumDense, oreThoriumDense,
            oreBerylliumDense, oreTungstenDense, oreCrystalThoriumDense,
            oreZeta, oreSilicar,
            oreZetaDense, oreSilicarDense,
            oreClusterSlicar, oreClusterTitanium, oreClusterZeta,
            oreWallTitanium, oreWallZeta,

    armorFloor0, armorFloor1, armorFloor2, armorFloor3, armorFloor4, armorFloor5, armorFloor6, armorFloor7,
            platingFloor1, platingFloor2, platingFloor3, platingFloor4,

    plateFloor, labFloor,

    conglomerateWall, darkConglomerateWall, thoriumStoneWall,
            conglomerateBoulder, darkConglomerateBoulder,

    conglomerateSparse, conglomerate, conglomerateDense,
            darkConglomerateSparse, darkConglomerate, darkConglomerateDense,
            cryoniteSparse, cryonite,
            erodeRock, erodeRockDense,
            siliceoustone,
            thoriumStoneSparse, thoriumStone, thoriumStoneDense,
            ammoniaWater, ammoniaWaterDeep, ammoniaWaterShallow,
            zetaCrystalFloor;
    public static Floor
            quantumField, quantumFieldDeep, quantumFieldDisturbing, quantumFieldLuminous,
            armorClear;

    public static void load() {
        oreCopperDense = new OreBlock("ore-copper-dense", NHItems.copper) {{
            attributes.set(NHContent.density, 1f);
        }};
        oreLeadDense = new OreBlock("ore-lead-dense", NHItems.lead) {{
            attributes.set(NHContent.density, 1f);
        }};
        oreCoalDense = new OreBlock("ore-coal-dense", NHItems.coal) {{
            attributes.set(NHContent.density, 1f);
        }};
        oreTitaniumDense = new OreBlock("ore-titanium-dense", NHItems.titanium) {{
            attributes.set(NHContent.density, 1f);
        }};
        oreThoriumDense = new OreBlock("ore-thorium-dense", NHItems.thorium) {{
            attributes.set(NHContent.density, 1f);
        }};
        oreBerylliumDense = new OreBlock("ore-beryllium-dense", NHItems.beryllium) {{
            attributes.set(NHContent.density, 1f);
        }};
        oreTungstenDense = new OreBlock("ore-tungsten-dense", NHItems.tungsten) {{
            attributes.set(NHContent.density, 1f);
        }};
        oreCrystalThoriumDense = new OreBlock("ore-crystal-thorium-dense", NHItems.thorium) {{
            attributes.set(NHContent.density, 1f);
        }};

        oreZeta = new OreBlock("ore-zeta", NHItems.zeta) {{
            oreDefault = true;
            oreThreshold = 0.95f;
            oreScale = 20.380953f;
        }};
        oreSilicar = new OreBlock("ore-silicar", NHItems.silicar) {{
            oreDefault = true;
            oreThreshold = 0.95f;
            oreScale = 20.380953f;
        }};

        oreZetaDense = new OreBlock("ore-zeta-dense", NHItems.zeta) {{
            attributes.set(NHContent.density, 1f);
        }};
        oreSilicarDense = new OreBlock("ore-silicar-dense", NHItems.silicar) {{
            attributes.set(NHContent.density, 1f);
        }};

        oreClusterSlicar = new TallBlock("ore-cluster-silicar") {{
            itemDrop = NHItems.silicar;
            shadowOffset = -1f;

            attributes.set(NHContent.density, 1f);
        }};

        oreClusterTitanium = new TallBlock("ore-cluster-titanium") {{
            itemDrop = NHItems.titanium;
            shadowOffset = -1f;
            variants = 3;

            attributes.set(NHContent.density, 1f);
        }};

        oreClusterZeta = new TallBlock("ore-cluster-zeta") {{
            itemDrop = NHItems.zeta;
            shadowOffset = -1f;
            variants = 3;

            attributes.set(NHContent.density, 1f);
        }};

        oreWallTitanium = new StaticWall("ore-wall-titanium") {{
            itemDrop = NHItems.titanium;
            attributes.set(NHContent.density, 0.5f);
            variants = 3;
        }};

        oreWallZeta = new StaticWall("ore-wall-zeta") {{
            itemDrop = NHItems.zeta;
            attributes.set(NHContent.density, 0.5f);
            variants = 3;
        }};

        conglomerateWall = new StaticWall("conglomerate-wall") {{
            variants = 3;
        }};
        darkConglomerateWall = new StaticWall("dark-conglomerate-wall") {{
            variants = 3;
        }};
        thoriumStoneWall = new StaticWall("thorium-stone-wall") {{
            variants = 3;
        }};

        conglomerateBoulder = new Prop("conglomerate-boulder") {{
            variants = 4;
        }};
        darkConglomerateBoulder = new Prop("dark-conglomerate-boulder") {{
            variants = 4;
        }};

        conglomerateSparse = new Floor("conglomerate-sparse") {{
            variants = 6;
            wall = conglomerateWall;
            decoration = conglomerateBoulder;
        }};
        conglomerate = new Floor("conglomerate") {
            {
                variants = 6;
                wall = conglomerateWall;
                decoration = conglomerateBoulder;
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                mapColor.set(conglomerateSparse.mapColor).mul(1.05f);
            }
        };
        conglomerateDense = new Floor("conglomerate-dense") {
            {
                variants = 6;
                wall = conglomerateWall;
                decoration = conglomerateBoulder;
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                mapColor.set(conglomerateSparse.mapColor).mul(1.10f);
            }
        };
        darkConglomerateSparse = new Floor("dark-conglomerate-sparse") {{
            variants = 6;
            wall = darkConglomerateWall;
            decoration = darkConglomerateBoulder;
        }};
        darkConglomerate = new Floor("dark-conglomerate") {
            {
                variants = 6;
                wall = darkConglomerateWall;
                decoration = darkConglomerateBoulder;
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                mapColor.set(darkConglomerateSparse.mapColor).mul(1.05f);
            }
        };
        darkConglomerateDense = new Floor("dark-conglomerate-dense") {
            {
                variants = 6;
                wall = darkConglomerateWall;
                decoration = darkConglomerateBoulder;
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                mapColor.set(darkConglomerateSparse.mapColor).mul(1.10f);
            }
        };

        cryoniteSparse = new Floor("cryonite-sparse") {{
            variants = 3;
        }};
        cryonite = new Floor("cryonite") {{
            variants = 3;
        }};

        erodeRock = new Floor("erode-rock") {{
            variants = 3;
        }};
        erodeRockDense = new Floor("erode-rock-dense") {{
            variants = 3;
        }};

        siliceoustone = new Floor("siliceoustone") {{
            variants = 4;
        }};

        thoriumStoneSparse = new Floor("thorium-stone-sparse") {{
            variants = 4;
            wall = thoriumStoneWall;
        }};
        thoriumStone = new Floor("thorium-stone") {
            {
                variants = 4;
                wall = thoriumStoneWall;
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                mapColor.set(thoriumStoneSparse.mapColor).mul(1.05f);
            }
        };
        thoriumStoneDense = new Floor("thorium-stone-dense") {
            {
                variants = 4;
                wall = thoriumStoneWall;
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                mapColor.set(thoriumStoneSparse.mapColor).mul(1.10f);
            }
        };

        zetaCrystalFloor = new Floor("zeta-crystal-floor") {{
            variants = 3;
        }};
        ammoniaWater = new Floor("ammonia-water") {{
            variants = 0;
            albedo = 0.9f;
            isLiquid = true;
            speedMultiplier = 0.75f;
            status = StatusEffects.wet;
            cacheLayer = CacheLayer.water;
            liquidDrop = NHLiquids.ammonia;
        }};

        ammoniaWaterDeep = new Floor("ammonia-water-deep") {{
            variants = 0;
            albedo = 0.9f;
            isLiquid = true;
            drownTime = 300f;
            speedMultiplier = 0.6f;
            liquidMultiplier = 1.5f;
            status = StatusEffects.wet;
            cacheLayer = CacheLayer.water;
            liquidDrop = NHLiquids.ammonia;
        }};

        ammoniaWaterShallow = new Floor("ammonia-water-shallow") {{
            variants = 3;
            albedo = 0.9f;
            isLiquid = true;
            speedMultiplier = 0.9f;
            status = StatusEffects.wet;
            cacheLayer = CacheLayer.water;
            liquidDrop = NHLiquids.ammonia;
        }};

        /*
        metalFloorGroove = new Atlas_4_12_Floor("metal-floor-groove", true);
        metalFloorGrooveDeep = new Atlas_4_12_Floor("metal-floor-deep-groove", true);
        metalFloorRidge = new Atlas_4_12_Floor("metal-floor-ridge");
        metalFloorRidgeHigh = new Atlas_4_12_Floor("metal-floor-high-ridge");

         */

        armorFloor0 = new Floor("armor-floor-0", 0) {{
            drawEdgeOut = false;
        }};
        armorFloor1 = new Floor("armor-floor-1", 0) {{
            drawEdgeOut = false;
        }};
        armorFloor2 = new Floor("armor-floor-2", 0) {{
            drawEdgeOut = false;
        }};
        armorFloor3 = new Floor("armor-floor-3", 0) {{
            drawEdgeOut = false;
        }};
        armorFloor4 = new Floor("armor-floor-4", 0) {{
            drawEdgeOut = false;
        }};
        armorFloor5 = new Floor("armor-floor-5", 0) {{
            drawEdgeOut = false;
        }};
        armorFloor6 = new Floor("armor-floor-6", 0) {{
            drawEdgeOut = false;
        }};
        armorFloor7 = new Floor("armor-floor-7", 0) {{
            drawEdgeOut = false;
        }};

        platingFloor1 = new TiledFloor("plating-floor-1") {{
            //useTiles = false;
            tileName = "plating-floor";

            autotile = true;
            drawEdgeOut = false;
            drawEdgeIn = false;
        }};

        //platingFloor2 = new TiledFloor("plating-block") {{
        //    useTiles = false;
        //    //tileName = "plating-floor";
        //    autotile = true;
        //    drawEdgeOut = false;
        //    drawEdgeIn = false;
        //}};

        platingFloor3 = new TiledFloor("plating-floor-3") {
            {
                useTiles = false;
                autotileVariants = 2;
                cacheLayer = NHContent.quantumLayer;

                autotile = true;
                drawEdgeOut = false;
                drawEdgeIn = false;
            }

            @Override
            public int variant(int x, int y, int max) {
                return (x + y) % 2;
            }
        };

        platingFloor4 = new TiledFloor("plating-floor-4") {{
            useTiles = false;
            cacheLayer = NHContent.quantumLayer;

            autotile = true;
            drawEdgeOut = false;
            drawEdgeIn = false;
        }};

        plateFloor = new PlateFloor("plate-floor") {{
            addVariant(1, 2);
            addVariant(2, 2);
            addVariant(3, 3);
        }};

        labFloor = new PlateFloor("lab-floor") {{
            addVariant(4, 2);
            addVariant(8, 2);
        }};

        ((PlateFloor) plateFloor).loadBlocks();
        ((PlateFloor) labFloor).loadBlocks();

        metalFloorPlain = new TiledFloor("plating-metal-floor") {{
            tileName = "plating-floor";

            autotile = true;
            drawEdgeOut = false;
            drawEdgeIn = false;
        }};

        Blocks.vibrantCrystalCluster.itemDrop = NHItems.thorium;
        Blocks.crystalCluster.itemDrop = NHItems.thorium;
        Blocks.crystalOrbs.itemDrop = NHItems.beryllium;
        Blocks.whiteTree.itemDrop = NHItems.sporePod;
        Blocks.crystalBlocks.itemDrop = NHItems.sand;

        Blocks.vibrantCrystalCluster.attributes.set(NHContent.density, 1f);
        Blocks.crystalCluster.attributes.set(NHContent.density, 1f);
        Blocks.crystalOrbs.attributes.set(NHContent.density, 0.75f);
        Blocks.whiteTree.attributes.set(NHContent.density, 0.25f);
        Blocks.crystalBlocks.attributes.set(NHContent.density, 0.5f);

        Blocks.graphiticWall.attributes.set(NHContent.density, 1f);

        metalScarp = new Prop("metal-scrap") {{
            variants = 3;
            breakEffect = new Effect(23, e -> {
                float scl = Math.max(e.rotation, 1);
                Fx.rand.setSeed(e.id);
                randLenVectors(e.id, 6, 19f * e.finpow() * scl, (x, y) -> {
                    color(Tmp.c1.set(e.color).mul(1 + Fx.rand.range(0.125f)));
                    Fill.square(e.x + x, e.y + y, e.fout() * 3.5f * scl + 0.3f);
                });
            }).layer(Layer.debris);
            breakSound = NHSounds.metalWalk;
        }};

        metalWall = new StaticWall("metal-unit-quantum") {{
            variants = 6;
        }};

        metalWallQuantum = new StaticWall("metal-unit") {{
            variants = 6;
        }};

        Cons<Floor> quantumSetter = f -> {
            f.wall = metalWall;
            f.attributes.set(Attribute.water, -1f);
            f.attributes.set(Attribute.oil, -1f);
            f.attributes.set(Attribute.heat, 0);
            f.attributes.set(Attribute.light, 0);
            f.attributes.set(Attribute.spores, -1f);
            f.walkSound = NHSounds.metalWalk;
            f.walkSoundVolume = 0.05f;
            f.speedMultiplier = 1.25f;
            f.decoration = metalScarp;
        };

        metalGroundHeat = new Floor("metal-ground-heat", 3) {{
            wall = metalWall;
            attributes.set(NHContent.quantum, 1f);
            attributes.set(Attribute.water, -1f);
            attributes.set(Attribute.oil, -1f);
            attributes.set(Attribute.heat, 1.25f);
            attributes.set(Attribute.light, 1f);
            attributes.set(Attribute.spores, -1f);
            walkSound = NHSounds.metalWalk;
            walkSoundVolume = 0.05f;
            speedMultiplier = 1.25f;

            liquidMultiplier = 0.8f;
            liquidDrop = NHLiquids.quantumLiquid;
            lightColor = NHColor.darkEnrColor;
            emitLight = true;
            lightRadius = 35f;

            decoration = metalScarp;
        }};

        quantumField = new Floor("quantum-field", 8) {{
            status = NHStatusEffects.quantization;
            statusDuration = 60f;
            speedMultiplier = 1.15f;
            liquidDrop = NHLiquids.quantumLiquid;
            liquidMultiplier = 0.25f;
            isLiquid = true;
            cacheLayer = CacheLayer.water;
            attributes.set(Attribute.light, 2f);
            emitLight = true;
            lightRadius = 32f;
            lightColor = NHColor.darkEnrColor.cpy().lerp(Color.black, 0.1f);
            blendGroup = this;

            attributes.set(NHContent.quantum, 0.25f);
            attributes.set(Attribute.heat, 0.05f);
            attributes.set(Attribute.water, -1f);
            attributes.set(Attribute.oil, -1f);
            attributes.set(Attribute.spores, -1f);
        }};

        quantumFieldDeep = new Floor("quantum-field-deep", 0) {{
            drownTime = 180f;
            status = NHStatusEffects.quantization;
            statusDuration = 240f;
            speedMultiplier = 1.3f;
            liquidDrop = NHLiquids.quantumLiquid;
            isLiquid = true;
            cacheLayer = CacheLayer.water;
            attributes.set(Attribute.light, 3f);
            emitLight = true;
            lightRadius = 40f;
            liquidMultiplier = 0.5f;
            lightColor = NHColor.darkEnrColor.cpy().lerp(Color.black, 0.2f);
            blendGroup = this;

            attributes.set(NHContent.quantum, 0.375f);
            attributes.set(Attribute.heat, 0.15f);
            attributes.set(Attribute.water, -1f);
            attributes.set(Attribute.oil, -1f);
            attributes.set(Attribute.spores, -1f);
        }};

        quantumFieldDisturbing = new Floor("quantum-field-disturbing", 0) {
            {
                status = NHStatusEffects.quantization;
                statusDuration = 240f;
                speedMultiplier = 1.3f;
                liquidDrop = NHLiquids.quantumLiquid;
                isLiquid = true;
                attributes.set(Attribute.light, 3f);
                emitLight = true;
                lightRadius = 40f;
                liquidMultiplier = 0.5f;
                lightColor = NHColor.darkEnrColor.cpy().lerp(Color.white, 0.2f);
                blendGroup = this;

                wall = metalWall;

                attributes.set(NHContent.quantum, 0.5f);
                attributes.set(Attribute.heat, 0.25f);
                attributes.set(Attribute.water, -1f);
                attributes.set(Attribute.oil, -1f);
                attributes.set(Attribute.spores, -1f);

                cacheLayer = NHContent.quantumLayer;

                details = "Has unique shader.";
            }

            @Override
            public void load() {
                super.load();

                fullIcon = uiIcon = region = Core.atlas.find(NewHorizon.name("quantum-field-disturbing-icon"));
            }
        };

        quantumFieldLuminous = new Floor("quantum-field-luminous", 1) {{
            status = NHStatusEffects.quantization;
            statusDuration = 120f;
            speedMultiplier = 1.2f;
            liquidDrop = NHLiquids.quantumLiquid;
            liquidMultiplier = 0.3f;
            isLiquid = true;
            cacheLayer = NHContent.luminousQuantumLayer;
            attributes.set(Attribute.light, 4f);
            emitLight = true;
            lightRadius = 48f;
            lightColor = NHColor.darkEnrColor.cpy().lerp(Color.white, 0.35f);
            blendGroup = this;

            attributes.set(NHContent.quantum, 0.5f);
            attributes.set(Attribute.heat, 0.2f);
            attributes.set(Attribute.water, -1f);
            attributes.set(Attribute.oil, -1f);
            attributes.set(Attribute.spores, -1f);
        }};

        metalTower = new StaticWall("metal-tower") {{
            variants = 3;
            layer = Layer.blockOver + 1;
        }};

        metalGround = new Floor("metal-ground", 6) {{
            mapColor = Pal.darkerGray;
            quantumSetter.get(this);
        }};

        metalVent = new SteamVent("metal-vent") {{
            variants = 2;
            parent = blendGroup = metalGround;
            attributes.set(NHContent.quantum, 1f);

            effectColor = Pal.darkerMetal;

            effect = new OptionalMultiEffect(new Effect(140f, e -> {
                color(e.color, NHColor.darkEnr, e.fin() * 0.86f);

                Draw.alpha(e.fslope() * 0.78f);

                float length = 3f + e.finpow() * 10f;
                Fx.rand.setSeed(e.id);
                for (int i = 0; i < Fx.rand.random(3, 5); i++) {
                    Fx.v.trns(Fx.rand.random(360f), Fx.rand.random(length));
                    Fill.circle(e.x + Fx.v.x, e.y + Fx.v.y, Fx.rand.random(1.2f, 3.5f) + e.fslope() * 1.1f);
                }
            }).layer(Layer.darkness - 1));
        }};

        metalGroundQuantum = new Floor("metal-ground-quantum", 2) {
            {
                mapColor = Pal.darkerMetal;
                wall = metalWall;
                blendGroup = metalGround;
                attributes.set(Attribute.heat, 0.2f);

                quantumSetter.get(this);
                wall = metalWallQuantum;

                emitLight = true;
                lightColor = NHColor.darkEnrColor;
                lightRadius = 4.4f;
            }

            @Override
            public void load() {
                super.load();
                region = Core.atlas.find(NewHorizon.name("metal-ground1"));
            }
        };

    }
}
