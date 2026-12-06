package newhorizon;

import arc.Core;
import arc.func.Boolp;
import arc.func.Floatp;
import arc.func.Intp;
import arc.func.Prov;
import arc.graphics.Color;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.scene.Element;
import arc.scene.event.Touchable;
import arc.scene.style.TextureRegionDrawable;
import arc.scene.ui.ImageButton;
import arc.scene.ui.ScrollPane;
import arc.scene.ui.layout.Stack;
import arc.scene.ui.layout.Table;
import arc.scene.ui.layout.WidgetGroup;
import arc.struct.Seq;
import arc.util.Align;
import arc.util.Log;
import arc.util.Reflect;
import arc.util.Scaling;
import arc.util.Strings;
import arc.util.Time;
import mindustry.game.Gamemode;
import mindustry.game.MapObjectives;
import mindustry.game.Team;
import mindustry.gen.Icon;
import mindustry.gen.Tex;
import mindustry.graphics.Pal;
import mindustry.ui.Styles;
import newhorizon.content.NHContent;
import newhorizon.content.NHDatabaseEntries;
import newhorizon.content.NHLogic;
import newhorizon.expand.game.DefaultRaidStrength;
import newhorizon.expand.game.RaidState;
import newhorizon.expand.game.WeatherEventState;
import newhorizon.expand.net.packet.LongInfoMessageCallPacket;
import newhorizon.util.ui.DelayCollapser;
import newhorizon.util.ui.DelaySlideBar;
import newhorizon.util.ui.CustomProgressBarEntry;
import newhorizon.util.ui.ObjectiveSign;
import newhorizon.util.ui.dialog.NHLongMessageDialog;
import newhorizon.util.ui.dialog.NHResearchDialog;

import static mindustry.Vars.*;
import static mindustry.gen.Tex.underline;
import static newhorizon.NHVars.cutsceneUI;

public class NHUI {
    private static final float vanillaWidthFallback = 65f * 5f + 4f;
    private static float contentWidth = vanillaWidthFallback;
    public static Table HUD_overlay, HUD_waves, HUD_statustable;
    public static WidgetGroup HUD_waves_editor;
    public static Element infoTable;

    public static Table eventList;
    public static final Seq<CustomProgressBarEntry> customProgressBars = new Seq<>();

    private static final float raidStrengthCacheInterval = 0.5f;
    private static int lastObjectiveCount = -1;
    private static String objectiveCountText = "";
    private static int lastEventCount = -1;
    private static String eventCountText = "";
    private static float raidStrengthCacheTime = -999f;
    private static String raidStrengthText = "";
    private static String raidStrengthLabel = "";
    private static float raidStrengthProgress;

    public static void init() {

        NHResearchDialog.install();
        LongInfoMessageCallPacket.clientHandler = message -> new NHLongMessageDialog(message).show();

        try {
            getReferences();
            rebuildSkipButton();
            preProcess();
            buildListTable();
            postProcess();
        } catch (Exception e) {
            Log.err(e);
        }
    }

    public static void getReferences() {
        HUD_overlay = ui.hudGroup.find("overlaymarker");
        HUD_waves_editor = HUD_overlay.find("waves/editor");
        HUD_waves = HUD_waves_editor.find("waves");
        HUD_statustable = HUD_waves.find("statustable");
    }

    public static void rebuildSkipButton() {
        ImageButton skip = HUD_statustable.find("skip");

        skip.setStyle(new ImageButton.ImageButtonStyle() {{
            over = Tex.buttonSelectTrans;
            down = Tex.whitePane;
            up = Tex.pane;
            imageUp = Icon.play;
            disabled = Tex.paneRight;
            imageDisabledColor = Color.clear;
            imageUpColor = Color.white;
        }});

        skip.addChild(new Table(underline) {{
            touchable = Touchable.disabled;
            update(() -> setSize(skip.getWidth(), skip.getHeight()));
        }}.visible(() -> !(state.rules.waves && state.rules.waveSending
                && (net.server() || (player != null && player.admin) || !net.active())
                && state.enemies == 0 && !spawner.isSpawning())));
    }

    public static void preProcess() {
        infoTable = HUD_waves.find("infotable");
        if (infoTable instanceof Table table) {
            table.validate();
            float preferredWidth = table.getPrefWidth();
            if (preferredWidth > 0f) contentWidth = preferredWidth;
        }
        infoTable.remove();
    }

    public static void postProcess() {
        HUD_waves.add(infoTable).width(contentWidth).left();
    }

    public static void buildListTable() {
        HUD_waves.row().add(new Table(Tex.buttonEdge4, t -> {
            Table infoT = new Table();
            infoT.touchable = Touchable.childrenOnly;

            eventList = new Table();

            rebuildEventList();

            ImageButton b = new ImageButton(Icon.downOpen, Styles.clearNonei);
            b.clicked(() -> {
                if (b.isChecked()) {
                    infoT.clear();
                    infoT.table().padTop(4);
                    ScrollPane pane = infoT.pane(Styles.smallPane, i -> {
                        if (showRaidStrengthHud()) {
                            i.add(getRaidStrengthTable()).growX().row();
                        }
                        i.table(p -> {
                            p.align(Align.topLeft).defaults().growX().fillY().row();
                            state.rules.objectives.each(mapObjective -> {
                                Table objectiveTable = getObjectiveTable(mapObjective);
                                boolean hasUi = objectiveTable.getChildren().size > 0;
                                Boolp shown = () -> hasUi && mapObjective.qualified() && !mapObjective.hidden;
                                DelayCollapser col = new DelayCollapser(objectiveTable, !shown.get());
                                col.setCollapsed(true, () -> !shown.get());
                                p.add(col).row();
                            });
                        }).growX().row();
                        i.add(eventList).growX().row();
                    }).grow().maxHeight(Core.graphics.getHeight() / 2f).get();
                    pane.name = "pane";
                    pane.setFadeScrollBars(true);
                    pane.setForceScroll(false, true);
                    infoT.exited(() -> Core.scene.unfocus(infoT));
                } else {
                    Core.scene.unfocus(infoT);
                }
            });

            b.update(() -> {
                if (state.isMenu()) b.setChecked(false);
            });

            t.table(bl -> {
                bl.table(table -> {
                    table.label(NHUI::getDisplayObjectiveCount).labelAlign(Align.left).growX().pad(2, 16, 4, 0).row();
                    table.label(NHUI::getDisplayEventCount).labelAlign(Align.left).growX().pad(4, 16, 2, 0).row();
                }).growX().height(50).marginLeft(10f);
                bl.add(b).size(50).padLeft(10f);
            }).growX().fillY().margin(4f).padBottom(4f);

            t.row().collapser(infoT, true, b::isChecked).growX().get().setDuration(0.1f);
        })).left().width(contentWidth).row();
    }

    public static void rebuildEventList() {
        if (eventList == null) return;
        eventList.clear();
        eventList.align(Align.topLeft).defaults().growX().fillY().row();
        if (WeatherEventState.active()) {
            eventList.add(WeatherEventState.getForecastTable()).growX().left().row();
        }
        // Keep custom bars directly below the raid-strength bar in their creation order.
        for (CustomProgressBarEntry progressBar : customProgressBars) {
            DelayCollapser col = new DelayCollapser(progressBar.getDisplayStack(), progressBar.completed());
            col.setCollapsed(true, progressBar::completed);
            eventList.add(col).row();
        }
        for (var eventHudMarker : cutsceneUI.markers) {
            if (!eventHudMarker.visibleInEventUI) continue;
            Boolp shown = eventHudMarker::completed;
            DelayCollapser col = new DelayCollapser(eventHudMarker.getDisplayStack(), shown.get());
            col.setCollapsed(true, shown);
            eventList.add(col).row();
        }
    }

    public static CustomProgressBarEntry addCustomProgressBar() {
        CustomProgressBarEntry entry = new CustomProgressBarEntry();
        customProgressBars.add(entry);
        rebuildEventList();
        return entry;
    }

    public static void completeCustomProgressBar(CustomProgressBarEntry entry) {
        entry.complete();
        Time.run(30f, () -> {
            if (customProgressBars.remove(entry)) rebuildEventList();
        });
    }

    public static void clearCustomProgressBars() {
        customProgressBars.clear();
        rebuildEventList();
    }

    public static String getDisplayObjectiveCount() {
        int activeCount = 0;
        for (int i = 0; i < state.rules.objectives.all.size; i++) {
            MapObjectives.MapObjective mapObjective = state.rules.objectives.all.get(i);
            if (mapObjective.qualified() && !mapObjective.hidden) {
                activeCount++;
            }
        }
        if (activeCount != lastObjectiveCount) {
            lastObjectiveCount = activeCount;
            objectiveCountText = activeCount == 0 ? Core.bundle.get("mod.ui.no-objective") : Core.bundle.format("mod.ui.objective-count", activeCount);
        }
        return objectiveCountText;
    }

    public static String getDisplayEventCount() {
        int visibleMarkerCount = 0;
        for (int i = 0; i < cutsceneUI.markers.size; i++) {
            if (cutsceneUI.markers.get(i).visibleInEventUI) visibleMarkerCount++;
        }
        int eventCount = visibleMarkerCount + customProgressBars.size + (WeatherEventState.active() ? 1 : 0);
        if (eventCount != lastEventCount) {
            lastEventCount = eventCount;
            eventCountText = eventCount == 0 ? Core.bundle.get("mod.ui.no-event") : Core.bundle.format("mod.ui.event-count", eventCount);
        }
        return eventCountText;
    }

    public static boolean showRaidStrengthHud() {
        return RaidState.enabled()
                && state.isGame()
                && !state.rules.editor
                && state.rules.mode() != Gamemode.sandbox
                && state.rules.mode() != Gamemode.pvp
                && !NHLogic.hasCustomRaidLogic();
    }

    public static Table getRaidStrengthTable() {
        refreshRaidStrengthCache();
        return new Table(t -> {
            t.defaults().growX().fillY().padBottom(6f).pad(6f);
            t.add(new Stack(
                    new Table(table -> table.add(new DelaySlideBar(
                            () -> Pal.accent,
                            () -> raidStrengthLabel,
                            NHUI::getRaidStrengthProgress
                    )).padLeft(20f).height(40).expandX().fillX()),
                    new Table(table -> table.button(new TextureRegionDrawable(NHContent.danger), Styles.clearNonei, () -> {
                        ui.content.show(NHDatabaseEntries.raidThreat);
                    }).size(54).pad(-8).expandX().left())
            ));
        });
    }

    private static void refreshRaidStrengthCache() {
        if (Time.time - raidStrengthCacheTime < raidStrengthCacheInterval) return;
        raidStrengthCacheTime = Time.time;

        Team player = state.rules.defaultTeam;
        if (player == null) {
            setRaidStrengthText(Core.bundle.get("mod.ui.raid-strength-bar-empty"));
            raidStrengthProgress = 0f;
            return;
        }

        float strength = DefaultRaidStrength.evaluate(player);
        int tier = displayThreatTier(DefaultRaidStrength.scoreToTier(strength));
        float next = DefaultRaidStrength.nextTierMin(tier);
        String strengthText = Strings.fixed(strength, 0);

        if (next < 0f) {
            setRaidStrengthText(Core.bundle.format("mod.ui.raid-strength-bar-max", strengthText, tier));
            raidStrengthProgress = 1f;
            return;
        }

        setRaidStrengthText(Core.bundle.format("mod.ui.raid-strength-bar", strengthText, Strings.fixed(next, 0), tier));
        float base = DefaultRaidStrength.tierMin(tier);
        float range = next - base;
        raidStrengthProgress = range <= 0f ? 1f : Mathf.clamp((strength - base) / range);
    }

    private static void setRaidStrengthText(String text) {
        raidStrengthText = text;
        raidStrengthLabel = "     " + text;
    }

    public static CharSequence getRaidStrengthBarText() {
        refreshRaidStrengthCache();
        return raidStrengthText;
    }

    public static int displayThreatTier(int tier) {
        return Math.min(Math.max(tier, 1), DefaultRaidStrength.maxTier());
    }

    public static float getRaidStrengthProgress() {
        refreshRaidStrengthCache();
        return raidStrengthProgress;
    }

    public static CharSequence objectiveDisplayText(MapObjectives.MapObjective obj) {
        String text = obj.text();
        if (text == null || text.isEmpty()) return null;
        return text.replace('\n', ' ');
    }

    public static Stack buildObjectiveStack(MapObjectives.MapObjective e) {
        CharSequence text = objectiveDisplayText(e);
        if (text == null) return null;
        CharSequence indented = "            " + text;
        Prov<CharSequence> labelProv = () -> indented;

        if (e instanceof MapObjectives.ResearchObjective obj) {
            return objectiveTable(obj.content.fullIcon, () -> Mathf.num(obj.isCompleted()), () -> 1, labelProv, obj::isCompleted, false);
        }

        if (e instanceof MapObjectives.ProduceObjective obj) {
            return objectiveTable(obj.content.fullIcon, () -> Mathf.num(obj.isCompleted()), () -> 1, labelProv, obj::isCompleted, false);
        }

        if (e instanceof MapObjectives.ItemObjective obj) {
            return objectiveTable(obj.item.fullIcon, () -> state.rules.defaultTeam.items().get(obj.item), () -> obj.amount, labelProv, obj::isCompleted, false);
        }

        if (e instanceof MapObjectives.CoreItemObjective obj) {
            return objectiveTable(obj.item.fullIcon, () -> state.stats.coreItemCount.get(obj.item), () -> obj.amount, labelProv, obj::isCompleted, false);
        }

        if (e instanceof MapObjectives.BuildCountObjective obj) {
            return objectiveTable(obj.block.fullIcon, () -> state.stats.placedBlockCount.get(obj.block, 0), () -> obj.count, labelProv, obj::isCompleted, false);
        }

        if (e instanceof MapObjectives.UnitCountObjective obj) {
            return objectiveTable(obj.unit.fullIcon, () -> state.rules.defaultTeam.data().countType(obj.unit), () -> obj.count, labelProv, obj::isCompleted, false);
        }

        if (e instanceof MapObjectives.DestroyUnitsObjective obj) {
            return objectiveTable(Icon.units.getRegion(), () -> state.stats.enemyUnitsDestroyed, () -> obj.count, labelProv, obj::isCompleted, false);
        }

        if (e instanceof MapObjectives.TimerObjective obj) {
            Floatp countup = () -> Reflect.get(obj, "countup");
            Floatp realTime = () -> obj.duration * state.rules.objectiveTimerMultiplier;
            return objectiveTable(Icon.refresh.getRegion(), () -> (int) countup.get(), () -> (int) realTime.get(), labelProv, obj::isCompleted, false);
        }

        if (e instanceof MapObjectives.DestroyBlockObjective obj) {
            return objectiveTable(obj.block.fullIcon, () -> Mathf.num(obj.isCompleted()), () -> 1, labelProv, obj::isCompleted, false);
        }

        if (e instanceof MapObjectives.DestroyBlocksObjective obj) {
            return objectiveTable(obj.block.fullIcon, obj::progress, () -> obj.positions.length, labelProv, obj::isCompleted, false);
        }

        if (e instanceof MapObjectives.CommandModeObjective obj) {
            return objectiveTable(Icon.units.getRegion(), () -> Mathf.num(obj.isCompleted()), () -> 1, labelProv, obj::isCompleted, false);
        }

        if (e instanceof MapObjectives.FlagObjective obj) {
            return objectiveTable(Icon.info.getRegion(), () -> Mathf.num(obj.isCompleted()), () -> 1, labelProv, obj::isCompleted, false);
        }

        if (e instanceof MapObjectives.DestroyCoreObjective obj) {
            return objectiveTable(Icon.effect.getRegion(), () -> Mathf.num(obj.isCompleted()), () -> 1, labelProv, obj::isCompleted, false);
        }

        return objectiveTable(Icon.info.getRegion(), () -> 0, () -> 1, labelProv, () -> false, false);
    }

    public static Table getObjectiveTable(MapObjectives.MapObjective e) {
        return new Table(t -> {
            t.defaults().growX().fillY().padBottom(6f).pad(6f);
            Stack stack = buildObjectiveStack(e);
            if (stack != null) t.add(stack);
        });
    }

    public static Stack objectiveTable(TextureRegion region, Intp value, Intp target, Prov<CharSequence> info, Boolp checked, boolean text) {
        return new Stack(
                new Table(table -> table.add(new DelaySlideBar(
                        () -> Pal.accent,
                        () -> text ? info.get() + " " + value.get() + "/" + target.get() : info.get(),
                        () -> {
                            int max = target.get();
                            return max <= 0 ? 0f : Mathf.clamp((float) value.get() / max);
                        }
                )).padLeft(20f).height(40).expandX().fillX()),
                new Table(image -> image.image(region).scaling(Scaling.fit).size(32).padTop(4f).padBottom(4f).padLeft(56f).padRight(8)).left(),
                new Table(table -> table.add(new ObjectiveSign(Pal.gray, Pal.accent, 2, 4, 5, checked)).size(40).expandX().left())
        );
    }

    public static Stack objectiveTable(TextureRegion region, Intp value, Intp target, Prov<CharSequence> info, Boolp checked) {
        return objectiveTable(region, value, target, info, checked, true);
    }
}
