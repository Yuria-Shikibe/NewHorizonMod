package newhorizon.expand.block.special;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.scene.style.TextureRegionDrawable;
import arc.scene.ui.ButtonGroup;
import arc.scene.ui.ImageButton;
import arc.scene.ui.TextField;
import arc.scene.ui.layout.Table;
import arc.util.Eachable;
import arc.util.Strings;
import arc.util.Tmp;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.ctype.UnlockableContent;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.gen.Icon;
import mindustry.gen.Unit;
import mindustry.graphics.Layer;
import mindustry.ui.Styles;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.environment.CharacterOverlay;

import static mindustry.Vars.control;
import static mindustry.Vars.ui;

public class CharacterDisplay extends Block {
    public TextureRegion maskRegion;
    public TextureRegion[] letterRegions;
    private TextureRegionDrawable[] letterDrawables;

    public static String queueText = "";

    public CharacterDisplay(String name) {
        super(name);

        size = 2;
        sync = true;
        update = true;
        rotate = false;
        saveConfig = true;
        configurable = true;
        logicConfigurable = true;
        selectionRows = selectionColumns = 8;

        config(Integer.class, (SpriteDisplayBuild build, Integer color) -> {
            if (color != null) build.displayColor = color;
        });
        config(Integer[].class, (SpriteDisplayBuild build, Integer[] character) -> {
            if (character == null || character.length < 2 || character[0] == null || character[1] == null) return;
            int index = character[1];
            if (index < -1 || index >= CharacterOverlay.chars.length()) return;
            build.displayColor = character[0];
            build.displayCharacter = index;
        });
        config(String.class, (SpriteDisplayBuild build, String packed) -> applyPacked(build, packed));
        configClear((SpriteDisplayBuild build) -> {
            build.displayCharacter = -1;
            build.displayColor = Color.white.rgba();
        });
    }

    @Override
    public void placeEnded(Tile tile, Unit builder, int rotation, Object config) {
        if (tile.build == null) return;
        if (queueText.isEmpty()) return;
        if (config instanceof String conf) {
            int at = conf.indexOf('@');
            if (at > 0 && at < conf.length() - 1) {
                tile.build.configure(conf.substring(0, at) + "@" + CharacterOverlay.charToData(queueText.charAt(0)));
            }
        }
        queueText = queueText.substring(1);
    }

    @Override
    public void load() {
        super.load();
        maskRegion = Core.atlas.find(name + "-mask");
        letterRegions = new TextureRegion[CharacterOverlay.chars.length()];
        letterDrawables = null;
        for (int i = 0; i < letterRegions.length; i++) {
            letterRegions[i] = Core.atlas.find("character-overlay" + i);
        }
    }

    private TextureRegionDrawable letterDrawable(int index) {
        if (letterDrawables == null) {
            letterDrawables = new TextureRegionDrawable[letterRegions.length];
            for (int i = 0; i < letterRegions.length; i++) {
                letterDrawables[i] = new TextureRegionDrawable(letterRegions[i]);
            }
        }
        return letterDrawables[index];
    }

    private void applyPacked(SpriteDisplayBuild build, String packed) {
        if (packed == null || packed.length() > 32) return;
        int at = packed.indexOf('@');
        if (at <= 0 || at >= packed.length() - 1) return;
        String colorText = packed.substring(0, at);
        String characterText = packed.substring(at + 1);
        if (!Strings.canParseInt(colorText) || !Strings.canParseInt(characterText)) return;
        int color = Strings.parseInt(colorText);
        int character = Strings.parseInt(characterText);
        if (character < -1 || character >= CharacterOverlay.chars.length()) return;
        build.displayColor = color;
        build.displayCharacter = character;
    }

    @Override
    public void drawPlanConfig(BuildPlan plan, Eachable<BuildPlan> list) {
        if (plan.config instanceof UnlockableContent content) {
            Draw.rect(content.uiIcon, plan.drawx(), plan.drawy());
        }
    }

    public class SpriteDisplayBuild extends Building {
        public int displayCharacter = -1;
        public int displayColor = Color.white.rgba();
        private int cachedColor;
        private int cachedCharacter;
        private String cachedConfig;

        @Override
        public void buildConfiguration(Table table) {
            ButtonGroup<ImageButton> group = new ButtonGroup<>();
            group.setMinCheckCount(0);
            group.clear();
            Table color = new Table();
            color.table(input -> {
                TextField text = new TextField(queueText);
                text.update(() -> queueText = text.getText());
                input.add(text).growX();
                input.button(Icon.pick, Styles.clearNonei, () -> ui.picker.show(
                        Tmp.c1.set(displayColor), c -> configure(c.rgba() + "@" + displayCharacter)));
            }).growX().row();

            Table cont = new Table().top();
            cont.defaults().size(40);
            cont.clearChildren();

            int i = 0;

            for (int region = 0; region < letterRegions.length; region++) {
                int finalRegion = region;
                TextureRegion character = letterRegions[region];
                ImageButton button = cont.button(letterDrawable(region), Styles.clearNoneTogglei, (character.width + character.height) / 2f, () -> control.input.config.hideConfig()).group(group).get();
                button.changed(() -> configure(displayColor + "@" + (button.isChecked() ? finalRegion : -1)));
                button.update(() -> button.setChecked(displayCharacter == finalRegion));

                if (i++ % 8 == 7) cont.row();
            }

            Table main = new Table(Styles.black6);
            main.add(color).growX().row();
            main.add(cont).maxHeight(40 * 8);
            table.top().add(main);
        }

        @Override
        public String config() {
            if (cachedConfig == null || cachedColor != displayColor || cachedCharacter != displayCharacter) {
                cachedColor = displayColor;
                cachedCharacter = displayCharacter;
                cachedConfig = displayColor + "@" + displayCharacter;
            }
            return cachedConfig;
        }

        @Override
        public void draw() {
            Draw.rect(region, x, y);

            if (displayCharacter >= 0 && displayCharacter < letterRegions.length) {
                Tmp.c1.set(displayColor);
                Draw.z(Layer.blockOver);
                Draw.rect(maskRegion, x, y);
                TextureRegion character = letterRegions[displayCharacter];
                Draw.color(Tmp.c1);
                Draw.rect(character, x, y, character.width * 0.16f * size, character.height * 0.16f * size);
            }

            Draw.reset();
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            write.i(displayCharacter);
            write.i(displayColor);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            displayCharacter = read.i();
            displayColor = read.i();
        }
    }
}
