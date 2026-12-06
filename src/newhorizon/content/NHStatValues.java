package newhorizon.content;

import arc.Core;
import arc.func.Boolf;
import arc.func.Floatf;
import arc.graphics.Color;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.scene.ui.layout.Cell;
import arc.scene.ui.layout.Collapser;
import arc.scene.ui.layout.Table;
import arc.struct.ObjectMap;
import arc.struct.Seq;
import arc.util.Scaling;
import arc.util.Strings;
import mindustry.content.StatusEffects;
import mindustry.ctype.UnlockableContent;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Icon;
import mindustry.type.*;
import mindustry.ui.Styles;
import mindustry.world.blocks.defense.turrets.Turret;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;
import mindustry.world.meta.StatValue;
import mindustry.world.meta.StatValues;
import newhorizon.expand.type.ParticleStream;

import static mindustry.Vars.content;
import static mindustry.world.meta.StatValues.stack;

public class NHStatValues {
    public static StatValue particleStream(ParticleStream stream, float amount) {
        return table -> {
            table.row();
            table.table(Styles.grayPanel, panel -> {
                panel.image(stream.uiIcon).size(40f).pad(10f).left().scaling(Scaling.fit);
                panel.table(info -> {
                    info.add(stream.localizedName).left().row();
                    info.add(Strings.autoFixed(amount * 60f, 2) + StatUnit.perSecond.localized())
                            .left().color(Color.lightGray);
                });
            }).growX().pad(5f).row();
        };
    }

    public static <T extends UnlockableContent> StatValue ammo(ObjectMap<T, BulletType> map, int indent, boolean showUnit) {
        return table -> StatValues.ammo(map, indent > 0, showUnit, null).display(table);
    }

    public static StatValue itemsWithEfficiency(float timePeriod, ItemStack... stacks) {
        return table -> {
            for (ItemStack stack : stacks) {
                table.add(displayItemWithEfficiency(stack.item, stack.amount, timePeriod, true)).padRight(5);
            }
        };
    }

    public static Table displayItemWithEfficiency(Item item, int amount, float timePeriod, boolean showName) {
        Table t = new Table();
        t.add(stack(item, amount, !showName));
        t.add((showName ? item.localizedName + "\n" : "") +
                "[lightgray]" + Strings.autoFixed(amount / (timePeriod / 60f), 3) + " " +
                Core.bundle.get("nh.building-efficiency-multiplier") + StatUnit.perSecond.localized()
        ).padLeft(2).padRight(5).style(Styles.outlineLabel);
        return t;
    }

    public static StatValue itemsWithSolarMultiplier(float timePeriod, ItemStack... stacks) {
        return table -> {
            for (ItemStack stack : stacks) {
                table.add(displayItemWithSolarMultiplier(stack.item, stack.amount, timePeriod, true)).padRight(5);
            }
        };
    }

    public static Table displayItemWithSolarMultiplier(Item item, int amount, float timePeriod, boolean showName) {
        Table t = new Table();
        t.add(stack(item, amount, !showName));
        t.add((showName ? item.localizedName + "\n" : "") +
                "[lightgray]" + Strings.autoFixed(amount / (timePeriod / 60f), 3) + " " +
                Core.bundle.get("nh.building-solar-multiplier") + StatUnit.perSecond.localized()
        ).padLeft(2).padRight(5).style(Styles.outlineLabel);
        return t;
    }

    public static StatValue boosters(float reload, float maxUsed, float multiplier, boolean baseReload, Boolf<Liquid> filter, boolean noReloadBoost) {
        return table -> {
            table.row();
            table.table(c -> {
                for (Liquid liquid : content.liquids()) {
                    if (!filter.get(liquid)) continue;

                    c.table(Styles.grayPanel, b -> {
                        b.image(liquid.uiIcon).size(40).pad(10f).left().scaling(Scaling.fit);
                        b.table(info -> {
                            info.add(liquid.localizedName).left().row();
                            info.add(Strings.autoFixed(maxUsed * 60f, 2) + StatUnit.perSecond.localized()).left().color(Color.lightGray);
                        });

                        b.table(bt -> {

                            bt.right().defaults().padRight(3).left();
                            float reloadRate = (baseReload ? 1f : 0f) + maxUsed * multiplier * liquid.heatCapacity;
                            float standardReload = baseReload ? reload : reload / (maxUsed * multiplier * 0.4f);
                            float result = standardReload / (reload / reloadRate);
                            if (!noReloadBoost)
                                bt.add(Core.bundle.format("bullet.reload", Strings.autoFixed(result * 100, 2))).pad(5).right().row();
                            bt.add(Core.bundle.format("nh.stat.speed-up-turret-coolant",
                                    Strings.autoFixed((liquid.heatCapacity + 1) * 100, 2),
                                    Strings.autoFixed((1 / (liquid.heatCapacity + 1)) * 100, 0)
                            )).pad(5);
                        }).right().grow().pad(10f).padRight(15f);
                    }).growX().pad(5).row();
                }
            }).growX().colspan(table.getColumns());
            table.row();
        };
    }

    public static StatValue liquidRadiatorLiquids(float amount, Boolf<Liquid> filter, Floatf<Liquid> efficiencyBoost, Floatf<Liquid> powerMultiplier) {
        return table -> {
            table.row();
            table.table(c -> {
                for (Liquid liquid : content.liquids()) {
                    if (liquid.isHidden() || !filter.get(liquid)) continue;

                    c.table(Styles.grayPanel, b -> {
                        b.image(liquid.uiIcon).size(40f).pad(10f).left().scaling(Scaling.fit);
                        b.table(info -> {
                            info.add(liquid.localizedName).left().row();
                            info.add(Strings.autoFixed(amount * 60f, 2) + StatUnit.perSecond.localized())
                                    .left().color(Color.lightGray);
                        });

                        b.add(Core.bundle.format(
                                "nh.stat.liquid-radiator",
                                Strings.autoFixed(efficiencyBoost.get(liquid) * 100f, 0),
                                Strings.autoFixed(powerMultiplier.get(liquid), 2)
                        )).pad(10f).padRight(15f).right().growX();
                    }).growX().pad(5f).row();
                }
            }).growX().colspan(table.getColumns());
            table.row();
        };
    }

    public static StatValue weapons(UnitType unit, Seq<Weapon> weapons) {
        return table -> {
            table.row();
            for (int i = 0; i < weapons.size; i++) {
                Weapon weapon = weapons.get(i);

                if (weapon.flipSprite || !weapon.hasStats(unit)) {
                    //flipped weapons are not given stats
                    continue;
                }

                TextureRegion region = !weapon.name.isEmpty() ? Core.atlas.find(weapon.name + "-preview", weapon.region) : null;

                table.table(Styles.grayPanel, w -> {
                    w.left().top().defaults().padRight(3).left();
                    if (region != null && region.found() && weapon.showStatSprite)
                        w.image(region).size(60).scaling(Scaling.bounded).left().top();
                    w.row();

                    if (weapon.inaccuracy > 0) {
                        w.row();
                        w.add("[lightgray]" + Stat.inaccuracy.localized() + ": [white]" + (int) weapon.inaccuracy + " " + StatUnit.degrees.localized());
                    }
                    if (!weapon.alwaysContinuous && weapon.reload > 0) {
                        w.row();
                        w.add("[lightgray]" + Stat.reload.localized() + ": " + (weapon.mirror ? "2x " : "") + "[white]" +
                                Strings.autoFixed(60f / weapon.reload * weapon.shoot.shots, 2) + " " + StatUnit.perSecond.localized());
                    }

                    ammo(ObjectMap.of(unit, weapon.bullet), 0, false).display(w);

                }).growX().pad(5).margin(10);
                table.row();
            }
        };
    }

    //for AmmoListValue
    private static Cell<?> sep(Table table, String text) {
        table.row();
        return table.add(text);
    }

    //for AmmoListValue
    private static String ammoStat(float val) {
        return (val > 0 ? "[stat]+" : "[negstat]") + Strings.autoFixed(val, 1);
    }

    private static TextureRegion icon(UnlockableContent t) {
        return t.uiIcon;
    }
}
