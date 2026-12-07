package newhorizon.expand.units.unitType;

import arc.graphics.Color;
import arc.graphics.Pixmap;
import mindustry.graphics.MultiPacker;
import mindustry.entities.units.AIController;
import mindustry.gen.Unit;
import newhorizon.content.NHColor;
import newhorizon.expand.units.advanced.SynapticNetworkRenderer;
import newhorizon.expand.units.unitEntity.SynapticClusterEntity;

public class SynapticClusterUnitType extends AncientUnitType {
    public SynapticClusterUnitType(String name) {
        super(name);
        constructor = SynapticClusterEntity::new;
        aiController = AIController::new;
        controller = unit -> new AIController();
        health = 10000f;
        hitSize = 28f;
        speed = 0f;
        accel = 0f;
        drag = 1f;
        flying = true;
        wobble = false;
        bounded = false;
        physics = false;
        targetable = true;
        playerControllable = false;
        logicControllable = false;
        canAttack = false;
        autoFindTarget = false;
        allowedInPayloads = false;
        useUnitCap = false;
        drawMinimap = false;
        drawBody = false;
        drawCell = false;
        drawItems = false;
        drawShields = false;
        drawSoftShadow = false;
        alwaysUnlocked = true;
        createWreck = false;
        createScorch = false;
    }

    @Override
    public void draw(Unit unit) {
        if (unit instanceof SynapticClusterEntity node) SynapticNetworkRenderer.drawNode(node);
    }

    @Override
    public void createIcons(MultiPacker packer) {
        super.createIcons(packer);
        Pixmap icon = new Pixmap(48, 48);
        icon.fill(0x00000000);
        int[] x = {24, 42, 42, 24, 6, 6};
        int[] y = {3, 13, 35, 45, 35, 13};
        int edge = NHColor.ancientLightMid.rgba8888();
        for (int i = 0; i < x.length; i++) {
            int next = (i + 1) % x.length;
            icon.drawLine(x[i], y[i], x[next], y[next], edge);
        }
        icon.drawCircle(24, 24, 9, Color.white.rgba8888());
        icon.drawLine(24, 24, 24, 7, edge);
        icon.drawLine(24, 24, 39, 33, edge);
        icon.drawLine(24, 24, 9, 33, edge);
        icon.fillCircle(24, 24, 3, Color.white.rgba8888());
        packer.add(MultiPacker.PageType.main, name, icon);
        icon.dispose();
    }
}
