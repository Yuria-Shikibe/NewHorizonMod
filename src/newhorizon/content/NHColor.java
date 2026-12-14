package newhorizon.content;

import arc.graphics.Color;
import arc.graphics.Colors;
import mindustry.content.Items;
import mindustry.graphics.Pal;

public class NHColor {

    public static Color
            ancient = Items.surgeAlloy.color.cpy().lerp(Pal.accent, 0.115f),
            ancientLight = ancient.cpy().lerp(Color.white, 0.7f),
            ancientLightMid = ancient.cpy().lerp(Color.white, 0.4f),
            ancientDark = ancient.cpy().lerp(Color.black, 0.995f),
            ancientHeat = Color.red.cpy().mul(1.075f),

            bulletFrontColor = Color.valueOf("94b3fa"),
            bulletBackColor = Color.valueOf("c3d4fc"),

            presstaniumBulletFront = Color.valueOf("cbd97f").lerp(Color.white, 0.1f).lerp(Color.white, 0.35f),
            presstaniumBulletBack = Color.valueOf("cbd97f").lerp(Color.white, 0.1f),

            zetaBulletFront = Color.valueOf("ffb380").lerp(Color.white, 0.35f),
            zetaBulletBack = Color.valueOf("ffb380"),

            ally = new Color(0, 0, 1, 0.15f),
            hostile = new Color(1, 0, 0, 0.15f),
            deeperBlue = Color.valueOf("#778ff2"),

            lightSky = Color.valueOf("#8DB0FF"),
            lightSkyBack = lightSky.cpy().lerp(Color.white, 0.2f),
            lightSkyMiddle = lightSky.cpy().lerp(Color.white, 0.6f),
            lightSkyFront = lightSky.cpy().lerp(Color.white, 0.77f),

            thurmixRed = Color.valueOf("#FF9492"),
            thurmixRedLight = Color.valueOf("#FFCED0"),
            thurmixRedDark = thurmixRed.cpy().lerp(Color.black, 0.9f),

            darkEnergy = Color.valueOf("bf92f9").mul(1.075f).lerp(Color.white, 0.075f),
            darkEnergyBack = darkEnergy.cpy().lerp(Color.black, 0.85f),
            darkEnergyFront = darkEnergy.cpy().lerp(Color.white, 0.45f),

            trail = Color.lightGray.cpy().lerp(Color.gray, 0.65f),
            thermoPst = Color.valueOf("CFFF87").lerp(Color.white, 0.15f),
            powerArea = Pal.power.cpy().a(0.5f),
            stampingArc = NHColor.lightSkyBack.cpy().lerp(Color.lightGray, 0.3f),
            processorBlue = Color.valueOf("cee5ed");

    static {
        Colors.put("heal", Pal.heal);
        Colors.put("ancient", ancient);
        Colors.put("reddust", Pal.redderDust);
        Colors.put("ammo", Pal.ammo);
    }

}

