package newhorizon.content;

import arc.func.Boolf;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.Time;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.game.MapObjectives;
import mindustry.game.Team;
import mindustry.gen.LogicIO;
import mindustry.graphics.Pal;
import mindustry.logic.LAssembler;
import mindustry.logic.LCategory;
import mindustry.logic.LStatement;
import mindustry.world.Tile;
import mindustry.world.blocks.logic.LogicBlock;
import newhorizon.expand.game.MapObjectives.ReuseObjective;
import newhorizon.expand.game.MapObjectives.TriggerObjective;
import newhorizon.expand.logic.ActionLStatement;
import newhorizon.expand.logic.components.Action;
import newhorizon.expand.logic.components.CutsceneControl;
import newhorizon.expand.logic.components.action.*;
import newhorizon.expand.logic.cutscene.action.*;
import newhorizon.expand.logic.cutscene.actionBus.*;
import newhorizon.expand.logic.cutscene.letterbox.FreeZoom;
import newhorizon.expand.logic.cutscene.letterbox.LetterboxIn;
import newhorizon.expand.logic.cutscene.letterbox.LetterboxOut;
import newhorizon.expand.logic.cutscene.letterbox.LetterboxText;
import newhorizon.expand.logic.wproc.CaptureSector;
import newhorizon.expand.logic.wproc.CustomProgressBar;
import newhorizon.expand.logic.wproc.EventBanner;
import newhorizon.expand.logic.wproc.DefaultWeatherEvent;
import newhorizon.expand.logic.wproc.HUDsetting;
import newhorizon.expand.logic.wip.NearestSpawn;
import newhorizon.expand.logic.wip.RandomTarget;
import newhorizon.expand.game.DefaultIntervention;
import newhorizon.expand.game.DefaultRaid;
import newhorizon.expand.game.DefaultSpecialEvent;
import newhorizon.expand.game.WeatherEventState;
import newhorizon.expand.logic.wproc.WeatherEvent;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

import static mindustry.Vars.*;

public class NHLogic {
    public static Seq<LogicBlock.LogicBuild> processors = new Seq<>();
    public static LCategory
            nhwproc, nhcutscene, nhaction,
            actionCameraControl, actionInputControl, actionCurtainControl, actionFlowControl;

    private static boolean customRaidLogic;
    private static boolean customInterventionLogic;

    public static void load() {
        loadLCategory();
        loadLStatements();
        loadWprocStatements();
        loadActions();

        DefaultRaid.load();
        DefaultIntervention.load();
        DefaultSpecialEvent.load();
        WeatherEventState.load();
    }

    public static void loadLCategory() {
        NHLogic.nhwproc = new LCategory("nh-wproc", Pal.heal.cpy().lerp(Pal.gray, 0.2f));
        NHLogic.nhcutscene = new LCategory("nh-cutscene", Pal.remove.cpy().lerp(Pal.gray, 0.3f));

        NHLogic.nhaction = new LCategory("nh-action", Pal.surge.cpy().lerp(Pal.gray, 0.3f));

        NHLogic.actionFlowControl = new LCategory("nh-action-flow-control", Pal.surge.cpy().lerp(Pal.gray, 0.3f).shiftHue(0f));
        NHLogic.actionCameraControl = new LCategory("nh-action-camera-control", Pal.surge.cpy().lerp(Pal.gray, 0.3f).shiftHue(20f));
        NHLogic.actionInputControl = new LCategory("nh-action-input-control", Pal.surge.cpy().lerp(Pal.gray, 0.3f).shiftHue(40f));
        NHLogic.actionCurtainControl = new LCategory("nh-action-curtain-control", Pal.surge.cpy().lerp(Pal.gray, 0.3f).shiftHue(60f));

    }

    public static void loadLStatements() {
        registerStatement(InitActons.class);
        registerStatement(SaveActions.class);
        registerStatement(GetActions.class);
        registerStatement(RunMainBus.class);
        registerStatement(RunSubBus.class);
    }

    public static void loadWprocStatements() {
        registerPrivilegedStatement(EventBanner.class, "eventbanner");
        registerPrivilegedStatement(CustomProgressBar.class, "customprogress");
        registerPrivilegedStatement(HUDsetting.class, "hudsetting");
        registerPrivilegedStatement(newhorizon.expand.logic.wproc.DefaultRaid.class, "defaultraid");
        registerPrivilegedStatement(newhorizon.expand.logic.wproc.DefaultIntervention.class, "defaultintervention");
        registerPrivilegedStatement(newhorizon.expand.logic.wproc.DefaultSpecialEvent.class, "defaultspecialevent");
        registerPrivilegedStatement(DefaultWeatherEvent.class, "defeatweatherevent");
        registerPrivilegedStatement(WeatherEvent.class, "weatherevent");
        registerPrivilegedStatement(RandomTarget.class, "randtarget");
        registerPrivilegedStatement(NearestSpawn.class, "nearspawn");
        registerPrivilegedStatement(CaptureSector.class, "capturesector");

        registerPrivilegedStatement(FreeZoom.class, "freezoom");
    }

    public static void loadActions() {
        CutsceneControl.registerAction(NullAction.class);

        registerAction(Wait.class, WaitAction.class);

        registerAction(CurtainFadeIn.class, CurtainFadeInAction.class);
        registerAction(CurtainFadeOut.class, CurtainFadeOutAction.class);

        registerAction(LetterboxIn.class, LetterboxInAction.class);
        registerAction(LetterboxOut.class, LetterboxOutAction.class);
        registerAction(LetterboxText.class, LetterboxTextAction.class);

        registerAction(CameraControl.class, CameraControlAction.class);
        registerAction(CameraZoom.class, CameraZoomAction.class);
        registerAction(CameraReset.class, CameraResetAction.class);

        registerAction(InputLock.class, InputLockAction.class);
        registerAction(InputUnlock.class, InputUnlockAction.class);

        registerAction(EventRaid.class, EventRaidAction.class);
        registerAction(EventIntervention.class, EventInterventionAction.class);
        registerAction(EventSpecial.class, EventSpecialAction.class);
        CutsceneControl.registerAction(MarkWorldAction.class);
        registerStatement(EventSpecialUnit.class);

        //registerAction(WarningIcon.class, WarningIconAction.class);
    }

    public static void registerAction(Class<? extends ActionLStatement> lstatement, Class<? extends Action> actionClass) {
        registerStatement(lstatement);
        CutsceneControl.registerAction(actionClass);
    }

    public static void registerStatement(Class<? extends ActionLStatement> lstatement) {
        try {
            Constructor<? extends ActionLStatement> parserCons = lstatement.getDeclaredConstructor(String[].class);
            Constructor<? extends ActionLStatement> defaultCons = lstatement.getDeclaredConstructor();
            Method getNameMethod = lstatement.getDeclaredMethod("getLStatementName");

            parserCons.setAccessible(true);
            defaultCons.setAccessible(true);
            getNameMethod.setAccessible(true);

            String name;

            ActionLStatement tempInstance = defaultCons.newInstance();
            name = (String) getNameMethod.invoke(tempInstance);

            LAssembler.customParsers.put(name, tokens -> {
                try {
                    return parserCons.newInstance((Object) tokens);
                } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                    throw new RuntimeException("Failed to create instance of " + lstatement.getSimpleName() + " with tokens", e);
                }
            });
            LogicIO.allStatements.addUnique(() -> {
                try {
                    return defaultCons.newInstance();
                } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                    throw new RuntimeException("Failed to create default instance of " + lstatement.getSimpleName(), e);
                }
            });
        } catch (Exception e) {
            Log.err(e);
        }
    }

    public static void registerPrivilegedStatement(Class<? extends LStatement> lstatement, String name) {
        try {
            Constructor<? extends LStatement> parserCons = lstatement.getDeclaredConstructor(String[].class);
            Constructor<? extends LStatement> defaultCons = lstatement.getDeclaredConstructor();

            parserCons.setAccessible(true);
            defaultCons.setAccessible(true);

            LAssembler.customParsers.put(name, tokens -> {
                try {
                    return parserCons.newInstance((Object) tokens);
                } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                    throw new RuntimeException("Failed to create instance of " + lstatement.getSimpleName() + " with tokens", e);
                }
            });
            LogicIO.allStatements.addUnique(() -> {
                try {
                    return defaultCons.newInstance();
                } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                    throw new RuntimeException("Failed to create default instance of " + lstatement.getSimpleName(), e);
                }
            });
        } catch (Exception e) {
            Log.err(e);
        }
    }

    public static void registerWproc(String code, String tag) {
        AtomicBoolean contains = new AtomicBoolean(false);

        processors.each(logicBlock -> {
            if (Objects.equals(logicBlock.tag, tag)) {
                contains.set(true);
            }
        });

        if (contains.get()) {
            if (Log.level == Log.LogLevel.debug) {
                Log.info("Already registered wproc: " + tag + ", Skip.");
            }
            return;
        }

        boolean foundAny = false;

        outer:
        for (int y = 0; y < Vars.world.height(); y++) {
            for (int x = 0; x < Vars.world.width(); x++) {
                Tile tile = Vars.world.rawTile(x, y);
                if (!tile.synthetic()) {
                    foundAny = true;
                    tile.setNet(Blocks.worldProcessor, Team.sharded, 0);
                    if (tile.build instanceof LogicBlock.LogicBuild wproc) {
                        wproc.updateCode(code);
                        wproc.tag = tag;
                    }
                    if (!headless && ui.editor.isShown()) updateStatic(x, y);

                    Log.info("Registered wproc: " + tag);
                    break outer;
                }
            }
        }

        if (!foundAny) {
            Log.info("Failed to registered wproc: " + tag + ", no space available.");
        }
    }

    public static void updateStatic(int x, int y) {
        renderer.blocks.floor.recacheTile(x, y);
        if (x > 0) renderer.blocks.floor.recacheTile(x - 1, y);
        if (y > 0) renderer.blocks.floor.recacheTile(x, y - 1);
        if (x < world.width() - 1) renderer.blocks.floor.recacheTile(x + 1, y);
        if (y < world.height() - 1) renderer.blocks.floor.recacheTile(x, y + 1);
    }

    public static void updateWprocList() {
        processors.clear();
        Vars.world.tiles.eachTile(t -> {
            if (t.isCenter() && t.block() == Blocks.worldProcessor) {
                processors.add((LogicBlock.LogicBuild) t.build);
            }
        });
    }

    public static boolean hasCustomRaidLogic() {
        return customRaidLogic;
    }

    public static void refreshCustomRaidLogic() {
        customRaidLogic = scanCustomRaidLogic();
    }

    public static boolean hasCustomInterventionLogic() {
        return customInterventionLogic;
    }

    public static void refreshCustomInterventionLogic() {
        customInterventionLogic = scanCustomInterventionLogic();
    }

    private static boolean scanCustomRaidLogic() {
        boolean[] found = {false};

        world.tiles.eachTile(t -> {
            if (found[0]) return;
            if (!t.isCenter() || t.block() != Blocks.worldProcessor) return;
            if (!(t.build instanceof LogicBlock.LogicBuild proc)) return;

            String tag = proc.tag;
            if (tag != null && tag.toLowerCase().contains("raid")) {
                found[0] = true;
                return;
            }

            String code = proc.code;
            if (code != null && !code.isEmpty() && codeContainsRaid(code)) found[0] = true;
        });

        if (!found[0]) {
            state.rules.tags.each((key, value) -> {
                if (found[0]) return;
                if (!key.startsWith(CutsceneControl.CSS_ACTION)) return;
                if (value != null && value.contains("raidevent")) found[0] = true;
            });
        }

        return found[0];
    }

    private static boolean scanCustomInterventionLogic() {
        boolean[] found = {false};

        world.tiles.eachTile(t -> {
            if (found[0]) return;
            if (!t.isCenter() || t.block() != Blocks.worldProcessor) return;
            if (!(t.build instanceof LogicBlock.LogicBuild proc)) return;

            String tag = proc.tag;
            if (tag != null) {
                String lower = tag.toLowerCase();
                if (lower.contains("intervention") || lower.contains("fleet") || lower.contains("specialevent") || lower.contains("specialunit")) {
                    found[0] = true;
                    return;
                }
            }

            String code = proc.code;
            if (code != null && !code.isEmpty() && codeContainsIntervention(code)) found[0] = true;
        });

        if (!found[0]) {
            state.rules.tags.each((key, value) -> {
                if (found[0]) return;
                if (!key.startsWith(CutsceneControl.CSS_ACTION)) return;
                if (value != null && (value.contains("interventionevent") || value.contains("specialevent") || value.contains("specialunit") || value.contains("event-special"))) found[0] = true;
            });
        }

        return found[0];
    }

    private static boolean codeContainsRaid(String code) {
        if (code.contains("defaultraid") || code.contains("raidevent") || code.contains("raidcontrol")) return true;
        return code.contains("randtarget") && code.contains("nearspawn");
    }

    private static boolean codeContainsIntervention(String code) {
        return code.contains("defaultintervention")
                || code.contains("interventionevent")
                || code.contains("defaultspecialevent")
                || code.contains("specialevent")
                || code.contains("specialunit");
    }

    public static void registerReuseTimer(float time, String eventTrigger, String eventExecutor) {
        if (!containObjective(obj -> obj instanceof ReuseObjective reuse &&
                Objects.equals(reuse.trigger, eventTrigger) &&
                Objects.equals(reuse.executor, eventExecutor))) {
            objectives().all.add(new ReuseObjective(time, eventTrigger, eventExecutor));
            Log.info("Registered reuse timer: " + eventTrigger + "|" + eventExecutor);
                } else if (Log.level == Log.LogLevel.debug) {
            Log.info("Already registered reuse timer: " + eventTrigger + "|" + eventExecutor + ", Skip.");
                }
    }

    public static void registerTriggerTimer(String eventTimer) {
        if (!containObjective(obj -> obj instanceof TriggerObjective trigger && Objects.equals(trigger.timer, eventTimer))) {
            objectives().all.add(new TriggerObjective(eventTimer));
            Log.info("Registered trigger timer: " + eventTimer);
        } else if (Log.level == Log.LogLevel.debug) {
            Log.info("Already registered Trigger timer: " + eventTimer + ", Skip.");
        }
    }

    public static MapObjectives objectives() {
        return state.rules.objectives;
    }

    public static boolean containObjective(Boolf<MapObjectives.MapObjective> checker) {
        AtomicBoolean found = new AtomicBoolean(false);
        objectives().each(objective -> {
            if (checker.get(objective)) found.set(true);
        });
        return found.get();
    }
}

