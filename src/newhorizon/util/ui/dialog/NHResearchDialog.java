package newhorizon.util.ui.dialog;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.math.geom.Rect;
import arc.scene.event.ElementGestureListener;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.Dialog;
import arc.scene.ui.TextButton;
import arc.scene.ui.TextButton.TextButtonStyle;
import arc.scene.ui.layout.Collapser;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Stack;
import arc.scene.ui.layout.Table;
import arc.struct.ObjectSet;
import arc.util.Align;
import arc.util.Scaling;
import mindustry.content.TechTree;
import mindustry.content.TechTree.TechNode;
import mindustry.core.UI;
import mindustry.gen.Icon;
import mindustry.gen.Tex;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.type.ItemSeq;
import mindustry.type.Planet;
import mindustry.type.Sector;
import mindustry.ui.Fonts;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.BaseDialog;
import mindustry.ui.dialogs.ResearchDialog;
import mindustry.ui.layout.BranchTreeLayout;
import mindustry.ui.layout.TreeLayout.TreeNode;
import newhorizon.NHSetting;
import newhorizon.content.NHPlanets;

import java.util.Arrays;

import static mindustry.Vars.*;

/**
 * Advanced Techtree Dialog.
 * Vanilla-style tree layout: planet switch at the top, expandable planet items at the top-left,
 * a pannable/zoomable tech tree on one side, and only a back button at the bottom.
 */
public class NHResearchDialog extends BaseDialog {
    private static final float NODE_WIDTH = Scl.scl(240f);
    private static final float NODE_HEIGHT = Scl.scl(96f);
    private static final float NODE_ICON = Scl.scl(64f);
    private static final float TREE_PAD = Scl.scl(16f);
    private static final float TREE_GAP = Scl.scl(24f);

    private static final TextButtonStyle paneStyle = new TextButtonStyle() {{
        up = Tex.pane;
        over = Tex.pane;
        down = Tex.pane;
        font = Fonts.def;
        fontColor = Color.white;
        disabledFontColor = Color.gray;
    }};

    private final ObjectSet<TechTreeNode> nodes = new ObjectSet<>();
    private Rect bounds = new Rect();

    private Table itemOverlay;
    private TechTreeView treeView;
    private ItemSeq researchItems;
    private final arc.struct.ObjectMap<Sector, ItemSeq> researchCache = new arc.struct.ObjectMap<>();
    private boolean itemsCollapsed;
    private TechNode selectedRoot;

    public static void install() {
        if (ui == null || ui.research instanceof Wrapper) return;
        ui.research = new Wrapper();
    }

    public NHResearchDialog() {
        super(Core.bundle.get("research", "Research"));
        shouldPause = true;
        buildShell();
    }

    @Override
    public NHResearchDialog show() {
        if (!hasContext()) return this;

        researchItems = buildResearchItems();
        rebuildItems();
        treeView.rebuild();
        super.show();
        return this;
    }

    @Override
    public void hide() {
        super.hide();
        selectedRoot = null;
    }

    private TechNode resolveRoot() {
        if (selectedRoot != null) return selectedRoot;

        Planet planet = null;
        if (ui != null && ui.planet != null && ui.planet.isShown()) {
            planet = ui.planet.state.planet;
        } else if (state != null && state.isCampaign() && state.rules.sector != null) {
            planet = state.rules.sector.planet;
        }
        return planet == null ? null : planet.techTree;
    }

    private boolean hasContext() {
        return resolveRoot() != null;
    }

    private void buildShell() {
        cont.clearChildren();
        buttons.clearChildren();
        cont.top().left().margin(8f);

        buildTitleTable();

        treeView = new TechTreeView();

        itemOverlay = new Table();
        itemOverlay.top().left().margin(8f);
        itemOverlay.touchable = Touchable.childrenOnly;

        Stack stack = new Stack();
        stack.touchable = Touchable.childrenOnly;
        stack.add(treeView);
        stack.add(itemOverlay);

        addListener(new InputListener() {
            @Override
            public boolean scrolled(InputEvent event, float x, float y, float amountX, float amountY) {
                treeView.setZoom(treeView.zoom - amountY / 10f * treeView.zoom);
                return true;
            }
        });

        cont.add(stack).grow().row();
        addCloseButton();
        titleTable.toFront();
    }

    private void buildTitleTable() {
        titleTable.clearChildren();
        titleTable.top();
        titleTable.button(button -> {
            button.imageDraw(() -> {
                TechNode root = resolveRoot();
                return root == null ? Icon.tree : root.icon();
            }).padRight(8f).size(Scl.scl(32f));
            button.add().growX();
            button.label(() -> {
                TechNode root = resolveRoot();
                return root == null ? "" : root.localizedName();
            }).color(Pal.accent);
            button.add().growX();
            button.add().size(Scl.scl(32f));
        }, this::openRootSelector)
                .visible(() -> TechTree.roots.count(node -> !(node.requiresUnlock && !node.content.unlockedHost())) > 1)
                .minWidth(300f);
    }

    private void openRootSelector() {
        new BaseDialog(Core.bundle.get("techtree.select")) {{
            cont.pane(t -> {
                t.table(Tex.button, in -> {
                    in.defaults().width(300f).height(60f);
                    for (TechNode node : TechTree.roots) {
                        if (node.requiresUnlock && !node.content.unlockedHost()
                                && node != NHResearchDialog.this.resolveRoot()) continue;

                        in.button(node.localizedName(), node.icon(), Styles.flatTogglet, Scl.scl(32f), () -> {
                            if (node == NHResearchDialog.this.resolveRoot()) return;

                            hide();
                            selectedRoot = node;
                            NHResearchDialog.this.show();
                        }).marginLeft(12f).checked(node == NHResearchDialog.this.resolveRoot()).row();
                    }
                });
            });
            addCloseButton();
        }}.show();
    }

    private void rebuildItems() {
        if (itemOverlay == null) return;
        itemOverlay.clearChildren();

        itemOverlay.table(Tex.pane, box -> {
            box.top().left().margin(8f);

            Collapser collapser = new Collapser(list -> {
                list.marginRight(24f);
                list.left();
                if (researchItems != null) {
                    for (Item item : content.items()) {
                        if (!researchItems.has(item)) continue;

                        list.table(row -> {
                            row.left();
                            row.add(UI.formatAmount(researchItems.get(item))).width(58f).left();
                            row.image(item.uiIcon).size(24f).pad(4f);
                            row.add(item.localizedName).color(Color.lightGray).left();
                        }).growX().row();
                    }
                }
            }, false).setDuration(0.2f);

            if (itemsCollapsed) collapser.setCollapsed(true, false);

            box.button("@globalitems", Icon.downOpen, Styles.flatTogglet, () -> {
                itemsCollapsed = !itemsCollapsed;
                collapser.setCollapsed(itemsCollapsed, true);
            }).padBottom(4f).left().fillX().margin(8f).minWidth(210f);
            box.row();
            box.add(collapser).left();
        }).top().left();
    }

    private ItemSeq buildResearchItems() {
        ItemSeq result = new ItemSeq();
        researchCache.clear();

        Planet planet = researchPlanet();
        if (planet == null) return result;

        for (Sector sector : planet.sectors) {
            if (sector.hasBase() && !sector.isFrozen()) {
                ItemSeq cached = sector.items();
                researchCache.put(sector, cached);
                cached.each((item, amount) -> result.add(item, Math.max(amount, 0)));
            }
        }
        return result;
    }

    private Planet researchPlanet() {
        TechNode active = resolveRoot();
        if (active != null) {
            for (Planet planet : content.planets()) {
                if (planet.techTree == active) return planet;
            }
        }
        if (state != null && state.isCampaign() && state.rules.sector != null) {
            return state.rules.sector.planet;
        }
        if (ui != null && ui.planet != null && ui.planet.isShown()) {
            return ui.planet.state.planet;
        }
        return NHPlanets.midantha;
    }

    private final class TechTreeView extends arc.scene.ui.layout.WidgetGroup {
        private float panX;
        private float panY;
        private float zoom = 1f;
        private boolean moved;
        private boolean panInitialized;
        private TechTreeNode root;

        TechTreeView() {
            setTransform(true);
            setOrigin(Align.bottomLeft);
            setScale(zoom);

            addCaptureListener(new ElementGestureListener() {
                @Override
                public void pan(InputEvent event, float x, float y, float deltaX, float deltaY) {
                    panX += deltaX / zoom;
                    panY += deltaY / zoom;
                    moved = true;
                    clampPan();
                    updatePositions();
                }
            });

            released(() -> moved = false);
        }

        void rebuild() {
            clearChildren();
            nodes.clear();
            root = new TechTreeNode(resolveRoot(), null);
            treeLayout();

            for (TechTreeNode node : nodes) {
                node.button = createNodeCard(node);
                addChild(node.button);
            }

            panX = 0f;
            panY = 0f;
            panInitialized = false;
            prepare();
        }

        void setZoom(float value) {
            zoom = Mathf.clamp(value, 0.25f, 1.5f);
            setScale(zoom);
            clampPan();
            updatePositions();
        }

        void prepare() {
            if (root == null) return;
            if (!panInitialized && getHeight() > 0f) {
                panX = (getWidth() - TREE_PAD) / zoom - (bounds.x + bounds.width);
                panY = (getHeight() - TREE_PAD) / zoom - (bounds.y + bounds.height);
                clampPan();
                panInitialized = true;
            }
            updatePositions();
        }

        @Override
        public void layout() {
            super.layout();
            prepare();
        }

        private void updatePositions() {
            for (TechTreeNode node : nodes) {
                if (node.button == null) continue;
                node.button.setPosition(
                        node.x + panX - NODE_WIDTH / 2f,
                        node.y + panY - NODE_HEIGHT / 2f
                );
            }
        }

        private void clampPan() {
            if (root == null) return;
            float pad = TREE_PAD / zoom;
            panX = Mathf.clamp(panX, pad - (bounds.x + bounds.width), getWidth() / zoom - pad - bounds.x);
            panY = Mathf.clamp(panY, pad - (bounds.y + bounds.height), getHeight() / zoom - pad - bounds.y);
        }

        private TextButton createNodeCard(TechTreeNode node) {
            boolean locked = !node.node.content.unlockedHost();
            TextButton button = new TextButton("", paneStyle);
            button.clearChildren();
            button.left().margin(6f);
            button.image(node.node.content.uiIcon).size(NODE_ICON).padRight(8f).get().setScaling(Scaling.fit);
            button.table(info -> {
                info.left();
                info.add(node.node.content.localizedName)
                        .color(locked ? Pal.gray : Color.white)
                        .wrap().width(NODE_WIDTH - NODE_ICON - 28f).left().row();
                info.add(node.parent == null ? "" : node.parent.node.content.localizedName)
                        .color(Color.lightGray).width(NODE_WIDTH - NODE_ICON - 28f).left();
            }).left();
            button.setSize(NODE_WIDTH, NODE_HEIGHT);
            button.clicked(() -> {
                if (moved) return;
                ui.content.show(node.node.content);
            });
            return button;
        }

        private void treeLayout() {
            float spacing = TREE_GAP;
            LayoutNode layout = new LayoutNode(root, null);
            LayoutNode[] children = layout.children;
            int mid = Mathf.ceil(children.length / 2f);
            LayoutNode[] left = Arrays.copyOfRange(children, 0, mid);
            LayoutNode[] right = Arrays.copyOfRange(children, mid, children.length);

            layout.children = left;
            new BranchTreeLayout() {{
                gapBetweenLevels = gapBetweenNodes = spacing;
                rootLocation = TreeLocation.top;
            }}.layout(layout);

            float lastY = layout.y;

            if (right.length > 0) {
                layout.children = right;
                new BranchTreeLayout() {{
                    gapBetweenLevels = gapBetweenNodes = spacing;
                    rootLocation = TreeLocation.bottom;
                }}.layout(layout);

                shift(left, layout.y - lastY);
            }

            layout.children = children;
            copyInfo(layout);
            computeBounds();
        }

        private void shift(LayoutNode[] children, float amount) {
            for (LayoutNode node : children) {
                node.y += amount;
                if (node.children != null && node.children.length > 0) shift(node.children, amount);
            }
        }

        private void copyInfo(LayoutNode layout) {
            layout.node.x = layout.x;
            layout.node.y = layout.y;
            if (layout.children != null) {
                for (LayoutNode child : layout.children) {
                    copyInfo(child);
                }
            }
        }

        private void computeBounds() {
            float minX = 0f, minY = 0f, maxX = 0f, maxY = 0f;
            for (TechTreeNode node : nodes) {
                minX = Math.min(node.x - NODE_WIDTH / 2f, minX);
                maxX = Math.max(node.x + NODE_WIDTH / 2f, maxX);
                minY = Math.min(node.y - NODE_HEIGHT / 2f, minY);
                maxY = Math.max(node.y + NODE_HEIGHT / 2f, maxY);
            }
            bounds = new Rect(minX, minY, maxX - minX, maxY - minY);
        }

        @Override
        public void drawChildren() {
            prepare();
            drawConnections();
            super.drawChildren();
        }

        private void drawConnections() {
            for (TechTreeNode node : nodes) {
                if (node.children == null) continue;

                for (TechTreeNode child : node.children) {
                    boolean locked = !node.node.content.unlockedHost() || !child.node.content.unlockedHost();
                    Lines.stroke(Scl.scl(3f), locked ? Pal.gray : Pal.accent);

                    float startX = node.x + panX;
                    float startY = node.y + panY;
                    float endX = child.x + panX;
                    float endY = child.y + panY;

                    if (Mathf.equal(Math.abs(startX - endX), Math.abs(startY - endY), 1f)
                            && Mathf.dstm(startX, startY, endX, endY) <= NODE_WIDTH * 3f) {
                        Lines.line(startX, startY, endX, endY);
                    } else {
                        Lines.line(startX, startY, endX, startY);
                        Lines.line(endX, startY, endX, endY);
                    }
                }
            }
            Draw.reset();
        }
    }

    private final class TechTreeNode extends TreeNode<TechTreeNode> {
        final TechNode node;
        TextButton button;

        TechTreeNode(TechNode node, TechTreeNode parent) {
            this.node = node;
            this.parent = parent;
            this.width = NODE_WIDTH;
            this.height = NODE_HEIGHT;
            nodes.add(this);

            children = new TechTreeNode[node.children.size];
            for (int i = 0; i < children.length; i++) {
                children[i] = new TechTreeNode(node.children.get(i), this);
            }
        }
    }

    private final class LayoutNode extends TreeNode<LayoutNode> {
        final TechTreeNode node;

        LayoutNode(TechTreeNode node, LayoutNode parent) {
            this.node = node;
            this.parent = parent;
            this.width = NODE_WIDTH;
            this.height = NODE_HEIGHT;

            children = new LayoutNode[node.children.length];
            for (int i = 0; i < children.length; i++) {
                children[i] = new LayoutNode(node.children[i], this);
            }
        }
    }

    private static final class Wrapper extends ResearchDialog {
        private final ResearchDialog vanilla = new ResearchDialog();
        private final NHResearchDialog advanced = new NHResearchDialog();

        Wrapper() {
            shouldPause = true;
        }

        @Override
        public Dialog show() {
            if (NHSetting.getBool(NHSetting.ADVANCED_TECH_TREE) && advanced.hasContext()) {
                if (vanilla.isShown()) vanilla.hide();
                advanced.show();
            } else {
                if (advanced.isShown()) advanced.hide();
                vanilla.show();
            }
            return this;
        }

        @Override
        public boolean isShown() {
            return super.isShown() || advanced.isShown() || vanilla.isShown();
        }

        @Override
        public void hide() {
            if (advanced.isShown()) advanced.hide();
            if (vanilla.isShown()) vanilla.hide();
            super.hide();
        }
    }
}
