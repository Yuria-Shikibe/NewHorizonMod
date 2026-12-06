if (typeof __CONTENT_SHOWCASE__ === "undefined" || __CONTENT_SHOWCASE__ == null) {
    __CONTENT_SHOWCASE__ = (function () {
        var config = {
            mod: null,
            includeVanillaWithAllMods: false,
            includeHidden: false,
            includeDebug: false,
            includeSandboxed: false,
            rowWidth: 0,
            maxRowWidth: 200,
            gap: 0,
            aspectRatio: 0,
            originPad: 3,
            feedInterval: 5,
            maxBlocks: 220,
            maxUnits: 250,
            unitGap: 24,
            unitFloorPad: 8,
            unitFloor: "metal-tiles-9",
            unitWater: "deepwater",
            addItemVoid: true,
            addLiquidVoid: true,
            itemVoid: "item-void",
            liquidVoid: "liquid-void",
            prepareGround: true,
            supplyPower: true,
            supplyHeat: true,
            powerSource: "power-source",
            heatSource: "heat-source",
            powerPerSource: 12000,
            heatPerSource: 900,
            autoOpen: true
        };

        var Vars = Packages.mindustry.Vars;
        var Core = Packages.arc.Core;
        var Events = Packages.arc.Events;
        var Log = Packages.arc.util.Log;
        var cons = function (fn) { return new Packages.arc.func.Cons({get: fn}); };
        var run = function (fn) { return new Packages.java.lang.Runnable({run: fn}); };
        var boolp = function (fn) { return new Packages.arc.func.Boolp({get: fn}); };
        var Turret = Packages.mindustry.world.blocks.defense.turrets.Turret;
        var ItemTurret = Packages.mindustry.world.blocks.defense.turrets.ItemTurret;
        var GenericCrafter = Packages.mindustry.world.blocks.production.GenericCrafter;
        var HeatConsumer = Packages.mindustry.world.blocks.heat.HeatConsumer;
        var Drill = Packages.mindustry.world.blocks.production.Drill;
        var Pump = Packages.mindustry.world.blocks.production.Pump;
        var SolidPump = Packages.mindustry.world.blocks.production.SolidPump;
        var CoreBlock = Packages.mindustry.world.blocks.storage.CoreBlock;
        var Groups = Packages.mindustry.gen.Groups;
        var Blocks = Packages.mindustry.content.Blocks;
        var Category = Packages.mindustry.type.Category;
        var BuildVisibility = Packages.mindustry.world.meta.BuildVisibility;
        var Item = Packages.mindustry.type.Item;
        var Liquid = Packages.mindustry.type.Liquid;
        var Unlockable = Packages.mindustry.ctype.UnlockableContent;
        var ConsumePower = Packages.mindustry.world.consumers.ConsumePower;
        var ConsumeItems = Packages.mindustry.world.consumers.ConsumeItems;
        var ConsumeItemDynamic = Packages.mindustry.world.consumers.ConsumeItemDynamic;
        var ConsumeItemFilter = Packages.mindustry.world.consumers.ConsumeItemFilter;
        var ConsumeLiquid = Packages.mindustry.world.consumers.ConsumeLiquid;
        var ConsumeLiquids = Packages.mindustry.world.consumers.ConsumeLiquids;
        var ConsumeLiquidFilter = Packages.mindustry.world.consumers.ConsumeLiquidFilter;
        var ConsumeLiquidsDynamic = Packages.mindustry.world.consumers.ConsumeLiquidsDynamic;
        var ConsumePayloads = Packages.mindustry.world.consumers.ConsumePayloads;
        var ConsumePayloadDynamic = Packages.mindustry.world.consumers.ConsumePayloadDynamic;
        var ConsumePayloadFilter = Packages.mindustry.world.consumers.ConsumePayloadFilter;

        var tagPrefix = "content-showcase-";
        var showcases = {turrets: null, factories: null, units: null, buildings: null};
        var kinds = [
            {key: "turrets", title: "turrets"},
            {key: "factories", title: "factories"},
            {key: "units", title: "units"},
            {key: "buildings", title: "buildings"}
        ];
        var activeMod = null;
        var installed = false;
        var lastFeedTick = -999;
        var lastUnitTagTick = -999;
        var reported = {};

        try {
            activeMod = normalizeModKey(config.mod);
        } catch (err) {
            activeMod = null;
        }

        function key(x, y) {
            return x + "," + y;
        }

        function say(text) {
            try {
                Log.info(text);
            } catch (err) {
            }
            if (!Vars.headless && Vars.ui != null) {
                try {
                    Vars.ui.showInfoToast(text, 4);
                } catch (err) {
                }
            }
        }

        function reportOnce(id, err) {
            if (reported[id]) return;
            reported[id] = true;
            try {
                Log.err("[ContentShowcase] " + id + ": " + err);
            } catch (e) {
            }
        }

        function countOf(list) {
            if (list == null) return 0;
            if (list.length !== undefined && list.length !== null) return list.length;
            if (list.size !== undefined && list.size !== null) return list.size;
            return 0;
        }

        function atOf(list, index) {
            if (list.length !== undefined && list.length !== null) return list[index];
            return list.get(index);
        }

        function isFunction(value) {
            return typeof value == "function";
        }

        function modOf(block) {
            if (block == null || block.minfo == null) return null;
            return block.minfo.mod;
        }

        function modNameOf(block) {
            var mod = modOf(block);
            return mod == null ? "__vanilla__" : String(mod.name);
        }

        function enabledMods() {
            var out = [];
            try {
                if (Vars.mods == null || Vars.mods.list() == null) return out;
                var list = Vars.mods.list();
                for (var i = 0; i < list.size; i++) {
                    var mod = list.get(i);
                    if (mod != null && mod.enabled()) out.push(mod);
                }
            } catch (err) {
            }
            out.sort(function (a, b) {
                var an = modLabel(a);
                var bn = modLabel(b);
                return an < bn ? -1 : (an > bn ? 1 : 0);
            });
            return out;
        }

        function modLabel(mod) {
            if (mod == null) return "Unknown";
            var internal = String(mod.name);
            var display = internal;
            try {
                if (mod.meta != null) {
                    if (mod.meta.displayName != null && String(mod.meta.displayName).length > 0) {
                        display = String(mod.meta.displayName);
                    } else if (mod.meta.name != null && String(mod.meta.name).length > 0) {
                        display = String(mod.meta.name);
                    }
                }
            } catch (err) {
            }
            return display == internal ? display : display + " [" + internal + "]";
        }

        function normalizeModKey(value) {
            if (value == null || value === "" || value === "__all__") return null;
            value = String(value);
            if (value === "__vanilla__") return value;
            var mods = enabledMods();
            for (var i = 0; i < mods.length; i++) {
                if (String(mods[i].name) === value) return value;
            }
            for (var j = 0; j < mods.length; j++) {
                try {
                    if (mods[j].meta != null && mods[j].meta.displayName != null && String(mods[j].meta.displayName) === value) {
                        return String(mods[j].name);
                    }
                    if (mods[j].meta != null && mods[j].meta.name != null && String(mods[j].meta.name) === value) {
                        return String(mods[j].name);
                    }
                } catch (err) {
                }
            }
            return value;
        }

        function activeLabel() {
            if (activeMod == null) return "All mods";
            if (activeMod === "__vanilla__") return "Vanilla";
            var mods = enabledMods();
            for (var i = 0; i < mods.length; i++) {
                if (String(mods[i].name) === String(activeMod)) return modLabel(mods[i]);
            }
            return String(activeMod);
        }

        function allowedMod(block, target) {
            var mod = modOf(block);
            if (target === "__vanilla__") return mod == null;
            if (target == null) return mod != null || config.includeVanillaWithAllMods;
            return mod != null && String(mod.name) === String(target);
        }

        function allowedVisibility(block) {
            var bv = block.buildVisibility;
            if (bv == BuildVisibility.hidden && !config.includeHidden) return false;
            if (bv == BuildVisibility.debugOnly && !config.includeDebug) return false;
            if (bv == BuildVisibility.sandboxOnly && !config.includeSandboxed) return false;
            return true;
        }

        function isTurretBlock(block) {
            return block instanceof Turret;
        }

        function isFactoryBlock(block) {
            return block.category == Category.crafting || block instanceof GenericCrafter;
        }

        function footprint(block) {
            var size = block.size;
            var shift = (size + 1) % 2;
            var minX = -Math.floor(size / 2) + shift;
            var maxX = Math.floor(size / 2);
            var minY = minX;
            var maxY = maxX;
            var tiles = [];
            var seen = {};
            function addTile(tx, ty) {
                var id = key(tx, ty);
                if (seen[id]) return;
                seen[id] = true;
                tiles.push([tx, ty]);
                if (tx < minX) minX = tx;
                if (tx > maxX) maxX = tx;
                if (ty < minY) minY = ty;
                if (ty > maxY) maxY = ty;
            }
            for (var mx = -Math.floor(size / 2) + shift; mx <= Math.floor(size / 2); mx++) {
                for (var my = -Math.floor(size / 2) + shift; my <= Math.floor(size / 2); my++) {
                    addTile(mx, my);
                }
            }
            try {
                if (isFunction(block.linkSize) && isFunction(block.getLink)) {
                    var n = block.linkSize();
                    for (var i = 0; i < n; i++) {
                        var p = block.getLink(i);
                        if (p == null) continue;
                        var px = Number(p.x);
                        var py = Number(p.y);
                        if (!isNaN(px) && !isNaN(py)) addTile(px, py);
                    }
                }
            } catch (err) {
            }
            return {
                minX: minX,
                maxX: maxX,
                minY: minY,
                maxY: maxY,
                width: maxX - minX + 1,
                height: maxY - minY + 1,
                area: (maxX - minX + 1) * (maxY - minY + 1),
                tiles: tiles
            };
        }

        function sortBlocks(list) {
            list.sort(function (a, b) {
                var fa = footprint(a);
                var fb = footprint(b);
                if (fa.area != fb.area) return fb.area - fa.area;
                var an = String(a.name);
                var bn = String(b.name);
                return an < bn ? -1 : (an > bn ? 1 : 0);
            });
            return list;
        }

        function isOtherBlock(block) {
            if (block == null || block instanceof CoreBlock) return false;
            if (isTurretBlock(block) || isFactoryBlock(block)) return false;
            if (block.isFloor() || block.isOverlay() || block.isStatic() || block.isAir()) return false;
            return block.hasBuilding();
        }

        function collectUnits(target) {
            var out = [];
            try {
                var units = Vars.content.units();
                for (var i = 0; i < units.size; i++) {
                    var unit = units.get(i);
                    if (unit == null || unit.isHidden()) continue;
                    if (!allowedMod(unit, target)) continue;
                    out.push(unit);
                }
            } catch (err) {
                reportOnce("collect-units", err);
            }
            out.sort(function (a, b) {
                var sa = Number(a.hitSize) || 0;
                var sb = Number(b.hitSize) || 0;
                if (sa != sb) return sb - sa;
                var an = String(a.name);
                var bn = String(b.name);
                return an < bn ? -1 : (an > bn ? 1 : 0);
            });
            return out;
        }

        function collect(kind, target) {
            if (kind === "units") return collectUnits(target);
            var out = [];
            try {
                var blocks = Vars.content.blocks();
                for (var i = 0; i < blocks.size; i++) {
                    var block = blocks.get(i);
                    if (block == null) continue;
                    if (!allowedMod(block, target)) continue;
                    if (!allowedVisibility(block)) continue;
                    if (kind === "turrets") {
                        if (!isTurretBlock(block)) continue;
                    } else if (kind === "factories") {
                        if (!isFactoryBlock(block)) continue;
                    } else {
                        if (!isOtherBlock(block)) continue;
                    }
                    out.push(block);
                }
            } catch (err) {
                reportOnce("collect-" + kind, err);
            }
            try {
                return sortBlocks(out);
            } catch (err) {
                reportOnce("sort-" + kind, err);
                return out;
            }
        }

        function targetAspect() {
            var ratio = Number(config.aspectRatio);
            if (!isNaN(ratio) && ratio > 0) return ratio;
            var width = Core.graphics.getWidth();
            var height = Core.graphics.getHeight();
            if (width > 0 && height > 0) {
                var screen = width / height;
                if (screen > 0.2 && screen < 6) return screen;
            }
            return 16 / 9;
        }

        function sortEntries(entries) {
            entries.sort(function (a, b) {
                if (a.fp.area != b.fp.area) return b.fp.area - a.fp.area;
                var an = String(a.block.name);
                var bn = String(b.block.name);
                return an < bn ? -1 : (an > bn ? 1 : 0);
            });
            return entries;
        }

        function linkTilesOf(block) {
            var out = [];
            try {
                if (isFunction(block.linkSize) && isFunction(block.getLink)) {
                    var n = block.linkSize();
                    for (var i = 0; i < n; i++) {
                        var p = block.getLink(i);
                        if (p == null) continue;
                        var px = Number(p.x);
                        var py = Number(p.y);
                        if (!isNaN(px) && !isNaN(py)) out.push([px, py]);
                    }
                }
            } catch (err) {
            }
            return out;
        }

        function findVoidSlot(fp, used, preferred) {
            var occupied = {};
            for (var i = 0; i < fp.tiles.length; i++) {
                occupied[key(fp.tiles[i][0], fp.tiles[i][1])] = true;
            }
            for (var u = 0; u < used.length; u++) {
                occupied[key(used[u].x, used[u].y)] = true;
            }
            var sides = [
                [1, 0],
                [0, -1],
                [-1, 0],
                [0, 1]
            ];
            var sources = preferred != null && preferred.length > 0 ? preferred : fp.tiles;
            var best = null;
            var bestScore = 1e9;
            for (var s = 0; s < sides.length; s++) {
                for (var t = 0; t < sources.length; t++) {
                    var tx = sources[t][0];
                    var ty = sources[t][1];
                    var cx = tx + sides[s][0];
                    var cy = ty + sides[s][1];
                    if (occupied[key(cx, cy)]) continue;
                    var score = s * 1000 + Math.abs(cx) + Math.abs(cy);
                    if (score < bestScore) {
                        bestScore = score;
                        best = {x: cx, y: cy};
                    }
                }
            }
            if (best == null && sources !== fp.tiles) return findVoidSlot(fp, used, null);
            return best;
        }

        function combineFootprint(base, voidSlots) {
            var tiles = [];
            var seen = {};
            var minX = base.minX;
            var maxX = base.maxX;
            var minY = base.minY;
            var maxY = base.maxY;
            function add(tx, ty) {
                var id = key(tx, ty);
                if (seen[id]) return;
                seen[id] = true;
                tiles.push([tx, ty]);
                if (tx < minX) minX = tx;
                if (tx > maxX) maxX = tx;
                if (ty < minY) minY = ty;
                if (ty > maxY) maxY = ty;
            }
            for (var i = 0; i < base.tiles.length; i++) add(base.tiles[i][0], base.tiles[i][1]);
            for (var j = 0; j < voidSlots.length; j++) add(voidSlots[j].x, voidSlots[j].y);
            return {
                minX: minX,
                maxX: maxX,
                minY: minY,
                maxY: maxY,
                width: maxX - minX + 1,
                height: maxY - minY + 1,
                area: (maxX - minX + 1) * (maxY - minY + 1),
                tiles: tiles
            };
        }

        function prepareEntries(kind, list) {
            var entries = [];
            for (var i = 0; i < list.length; i++) {
                var block = list[i];
                var base = footprint(block);
                var linkTiles = linkTilesOf(block);
                var voids = [];
                if (kind === "factories") {
                    if (config.addItemVoid && voidBlock("item") != null) {
                        var itemSlot = findVoidSlot(base, voids, linkTiles);
                        if (itemSlot != null) {
                            itemSlot.type = "item";
                            voids.push(itemSlot);
                        }
                    }
                    if (config.addLiquidVoid && hasLiquidOutput(block) && voidBlock("liquid") != null) {
                        var liquidSlot = findVoidSlot(base, voids, linkTiles);
                        if (liquidSlot != null) {
                            liquidSlot.type = "liquid";
                            voids.push(liquidSlot);
                        }
                    }
                }
                var requirement = config.supplyHeat ? heatRequirementOf(block) : 0;
                var heatSlots = [];
                if (requirement > 0 && heatSourceBlock() != null) {
                    var need = Math.max(1, Math.ceil(requirement / config.heatPerSource));
                    for (var h = 0; h < need; h++) {
                        var heatSlot = findVoidSlot(base, voids, linkTiles);
                        if (heatSlot == null) break;
                        heatSlot.type = "heat";
                        voids.push(heatSlot);
                        heatSlots.push(heatSlot);
                    }
                }
                entries.push({
                    block: block,
                    baseFp: base,
                    fp: voids.length > 0 ? combineFootprint(base, voids) : base,
                    voids: voids,
                    heatSlots: heatSlots,
                    heatPlaced: 0
                });
            }
            return sortEntries(entries);
        }

        function simulateShelf(entries, rowWidth, gap) {
            var cursorX = 0;
            var cursorY = 0;
            var rowHeight = 0;
            var totalWidth = 0;
            var totalCells = 0;
            var placements = [];
            for (var i = 0; i < entries.length; i++) {
                var entry = entries[i];
                var fp = entry.fp;
                if (fp.width > rowWidth) return null;
                if (cursorX > 0 && cursorX + fp.width > rowWidth) {
                    cursorX = 0;
                    cursorY += rowHeight + gap;
                    rowHeight = 0;
                }
                placements.push({entry: entry, cornerX: cursorX, cornerY: cursorY});
                if (cursorX + fp.width > totalWidth) totalWidth = cursorX + fp.width;
                if (fp.height > rowHeight) rowHeight = fp.height;
                totalCells += fp.width * fp.height;
                cursorX += fp.width + gap;
            }
            return {
                placements: placements,
                width: totalWidth,
                height: cursorY + rowHeight,
                cells: totalCells
            };
        }

        function scorePlan(plan, target) {
            var aspect = plan.width / Math.max(1, plan.height);
            var aspectError = Math.abs(Math.log(aspect / target));
            var density = plan.cells / Math.max(1, plan.width * plan.height);
            return aspectError * 10 + Math.max(0, 1 - density) * 3;
        }

        function layoutPlan(entries, originX, originY) {
            if (entries.length === 0) return null;
            var maxWidth = Math.min(config.maxRowWidth, Vars.world.width() - originX - 1);
            var maxHeight = Vars.world.height() - originY - 1;
            var minWidth = 0;
            var totalCells = 0;
            for (var i = 0; i < entries.length; i++) {
                if (entries[i].fp.width > minWidth) minWidth = entries[i].fp.width;
                totalCells += entries[i].fp.width * entries[i].fp.height;
            }
            if (minWidth > maxWidth) return null;
            var target = targetAspect();
            var candidates = [];
            if (config.rowWidth > 0) {
                candidates.push(Math.min(config.rowWidth, maxWidth));
            } else {
                var step = Math.max(1, Math.floor((maxWidth - minWidth) / 180));
                for (var w = minWidth; w <= maxWidth; w += step) candidates.push(w);
                if (candidates.length === 0) candidates.push(minWidth);
            }
            var best = null;
            var bestScore = 1e9;
            for (var c = 0; c < candidates.length; c++) {
                var rowWidth = candidates[c];
                var sim = simulateShelf(entries, rowWidth, config.gap);
                if (sim == null || sim.height > maxHeight) continue;
                var score = scorePlan(sim, target);
                if (score < bestScore) {
                    bestScore = score;
                    best = sim;
                }
            }
            if (best == null) return null;
            var items = [];
            for (var p = 0; p < best.placements.length; p++) {
                var place = best.placements[p];
                var entry = place.entry;
                items.push({
                    block: entry.block,
                    fp: entry.fp,
                    baseFp: entry.baseFp,
                    voids: entry.voids,
                    heatSlots: entry.heatSlots,
                    heatPlaced: entry.heatPlaced,
                    x: originX + place.cornerX - entry.fp.minX,
                    y: originY + place.cornerY - entry.fp.minY
                });
            }
            return {items: items, width: best.width, height: best.height};
        }

        function unitFloorPad() {
            return Math.max(0, Number(config.unitFloorPad) || 0);
        }

        function unitCellSize(unit) {
            var size = Math.max(8, Number(unit.hitSize) || 8);
            var pad = unitFloorPad();
            return {size: size, pad: pad, cell: size + pad * 2};
        }

        function simulateUnitShelf(units, rowWidth, gap) {
            var cursorX = 0;
            var cursorY = 0;
            var rowHeight = 0;
            var totalWidth = 0;
            var totalArea = 0;
            var placements = [];
            for (var i = 0; i < units.length; i++) {
                var unit = units[i];
                var cellInfo = unitCellSize(unit);
                var cell = cellInfo.cell;
                if (cell > rowWidth) return null;
                if (cursorX > 0 && cursorX + cell > rowWidth) {
                    cursorX = 0;
                    cursorY += rowHeight + gap;
                    rowHeight = 0;
                }
                placements.push({unit: unit, size: cellInfo.size, pad: cellInfo.pad, cell: cell, cellX: cursorX, cellY: cursorY});
                if (cursorX + cell > totalWidth) totalWidth = cursorX + cell;
                if (cell > rowHeight) rowHeight = cell;
                totalArea += cell * cell;
                cursorX += cell + gap;
            }
            return {
                placements: placements,
                width: totalWidth,
                height: cursorY + rowHeight,
                cells: totalArea
            };
        }

        function layoutUnits(units, originX, originY) {
            if (units.length === 0) return null;
            var gap = Math.max(0, Number(config.unitGap) || 0);
            var maxWidth = Math.min(config.maxRowWidth * 8, Vars.world.width() * 8 - originX - 8);
            var maxHeight = Vars.world.height() * 8 - originY - 8;
            var minWidth = 0;
            for (var i = 0; i < units.length; i++) {
                var cell = unitCellSize(units[i]).cell;
                if (cell > minWidth) minWidth = cell;
            }
            if (minWidth > maxWidth) return null;
            var target = targetAspect();
            var step = Math.max(8, Math.floor((maxWidth - minWidth) / 220));
            var best = null;
            var bestScore = 1e9;
            for (var w = minWidth; w <= maxWidth; w += step) {
                var sim = simulateUnitShelf(units, w, gap);
                if (sim == null || sim.height > maxHeight) continue;
                var score = scorePlan(sim, target);
                if (score < bestScore) {
                    bestScore = score;
                    best = sim;
                }
            }
            if (best == null) return null;
            var items = [];
            for (var p = 0; p < best.placements.length; p++) {
                var place = best.placements[p];
                items.push({
                    unit: place.unit,
                    size: place.size,
                    pad: place.pad,
                    cell: place.cell,
                    x: originX + place.cellX + place.cell / 2,
                    y: originY + place.cellY + place.cell / 2
                });
            }
            return {items: items, width: best.width, height: best.height};
        }

        function occupancyOf(plan) {
            var occ = {};
            for (var i = 0; i < plan.items.length; i++) {
                var item = plan.items[i];
                var fp = item.fp;
                for (var x = fp.minX; x <= fp.maxX; x++) {
                    for (var y = fp.minY; y <= fp.maxY; y++) {
                        occ[key(item.x + x, item.y + y)] = true;
                    }
                }
            }
            return occ;
        }

        function inPlayableArea(x, y) {
            var rules = Vars.state.rules;
            if (rules == null || !rules.limitMapArea || !rules.disableOutsideArea) return true;
            return x >= rules.limitX && y >= rules.limitY && x < rules.limitX + rules.limitWidth && y < rules.limitY + rules.limitHeight;
        }

        function inMap(x, y) {
            return x >= 0 && y >= 0 && x < Vars.world.width() && y < Vars.world.height();
        }

        function insideBounds(bounds, x, y, margin) {
            if (bounds == null) return false;
            return x >= bounds.x1 - margin && x <= bounds.x2 + margin && y >= bounds.y1 - margin && y <= bounds.y2 + margin;
        }

        function intersects(a, b, margin) {
            if (a == null || b == null) return false;
            return !(a.x2 + margin < b.x1 || b.x2 + margin < a.x1 || a.y2 + margin < b.y1 || b.y2 + margin < a.y1);
        }

        function findFreeTile(occ, bounds, avoid) {
            if (bounds == null) return null;
            var x1 = Math.max(0, bounds.x1 - 12);
            var y1 = Math.max(0, bounds.y1 - 12);
            var x2 = Math.min(Vars.world.width() - 1, bounds.x2 + 12);
            var y2 = Math.min(Vars.world.height() - 1, bounds.y2 + 12);
            var px = Vars.player == null ? -9999 : Vars.player.tileX();
            var py = Vars.player == null ? -9999 : Vars.player.tileY();
            for (var y = y1; y <= y2; y++) {
                for (var x = x1; x <= x2; x++) {
                    if (x == px && y == py) continue;
                    if (!inPlayableArea(x, y)) continue;
                    if (occ[key(x, y)]) continue;
                    if (insideBounds(avoid, x, y, 2)) continue;
                    var tile = Vars.world.tile(x, y);
                    if (tile == null || tile.build != null || !tile.block().isAir()) continue;
                    return {x: x, y: y};
                }
            }
            return null;
        }

        function buildAt(pos) {
            if (pos == null) return null;
            var tile = Vars.world.tile(pos.x, pos.y);
            if (tile == null || tile.build == null || !tile.build.isValid()) return null;
            return tile.build;
        }

        function matchesName(build, pos) {
            if (build == null || pos == null) return false;
            if (pos.name == null) return true;
            return String(build.block.name) == String(pos.name);
        }

        function itemCapacity(block) {
            return Math.max(Number(block.itemCapacity) || 0, 10);
        }

        function liquidCapacity(block) {
            return Math.max(Number(block.liquidCapacity) || 0, 10);
        }

        function fillItemStacks(build, list, capacity) {
            if (build.items == null) return;
            var n = countOf(list);
            for (var i = 0; i < n; i++) {
                var stack = atOf(list, i);
                if (stack == null || stack.item == null) continue;
                if (build.items.get(stack.item) < capacity) build.items.set(stack.item, capacity);
            }
        }

        function fillLiquidStacks(build, list, capacity) {
            if (build.liquids == null) return;
            var n = countOf(list);
            for (var i = 0; i < n; i++) {
                var stack = atOf(list, i);
                if (stack == null || stack.liquid == null) continue;
                if (build.liquids.get(stack.liquid) < capacity) build.liquids.set(stack.liquid, capacity);
            }
        }

        function fillPayloadStacks(build, list) {
            var seq = build.getPayloads();
            if (seq == null) return;
            var n = countOf(list);
            for (var i = 0; i < n; i++) {
                var stack = atOf(list, i);
                if (stack == null || stack.item == null) continue;
                var amount = Math.max(Number(stack.amount) || 1, 1);
                var current = seq.get(stack.item);
                if (current < amount) seq.add(stack.item, amount - current);
            }
        }

        function sameMod(a, b) {
            if (a == null && b == null) return true;
            if (a == null || b == null) return false;
            return String(a.name) === String(b.name);
        }

        function pickItem(build, consumer, capacity) {
            if (build.items == null) return;
            var current = null;
            try {
                if (isFunction(consumer.getConsumed)) current = consumer.getConsumed(build);
            } catch (err) {
                current = null;
            }
            if (current instanceof Item) {
                if (build.items.get(current) < capacity) build.items.set(current, capacity);
                return;
            }
            var filter = null;
            try {
                filter = consumer.filter;
            } catch (err) {
                filter = null;
            }
            if (filter == null || !isFunction(filter.get)) return;
            var owner = modOf(build.block);
            var fallback = null;
            var items = Vars.content.items();
            for (var i = 0; i < items.size; i++) {
                var item = items.get(i);
                try {
                    if (item.isHidden() || !filter.get(item)) continue;
                } catch (err) {
                    continue;
                }
                if (sameMod(modOf(item), owner)) {
                    fallback = item;
                    break;
                }
                if (fallback == null) fallback = item;
            }
            if (fallback != null && build.items.get(fallback) < capacity) build.items.set(fallback, capacity);
        }

        function pickLiquid(build, consumer, capacity) {
            if (build.liquids == null) return;
            var filter = null;
            try {
                filter = consumer.filter;
            } catch (err) {
                filter = null;
            }
            if (filter == null || !isFunction(filter.get)) return;
            var current = build.liquids.current();
            if (current != null && build.liquids.get(current) > 0) {
                try {
                    if (filter.get(current)) {
                        if (build.liquids.get(current) < capacity) build.liquids.set(current, capacity);
                        return;
                    }
                } catch (err) {
                }
            }
            var owner = modOf(build.block);
            var fallback = null;
            var liquids = Vars.content.liquids();
            for (var i = 0; i < liquids.size; i++) {
                var liquid = liquids.get(i);
                try {
                    if (liquid.isHidden() || !filter.get(liquid)) continue;
                } catch (err) {
                    continue;
                }
                if (sameMod(modOf(liquid), owner)) {
                    fallback = liquid;
                    break;
                }
                if (fallback == null) fallback = liquid;
            }
            if (fallback != null && build.liquids.get(fallback) < capacity) build.liquids.set(fallback, capacity);
        }

        function pickPayload(build, consumer) {
            var seq = build.getPayloads();
            if (seq == null) return;
            var filter = null;
            try {
                filter = consumer.filter;
            } catch (err) {
                filter = null;
            }
            if (filter == null || !isFunction(filter.get)) return;
            var owner = modOf(build.block);
            var blocks = Vars.content.blocks();
            var fallback = null;
            for (var i = 0; i < blocks.size; i++) {
                var block = blocks.get(i);
                try {
                    if (block.isHidden() || !filter.get(block)) continue;
                } catch (err) {
                    continue;
                }
                if (sameMod(modOf(block), owner)) {
                    fallback = block;
                    break;
                }
                if (fallback == null) fallback = block;
            }
            if (fallback == null) {
                var units = Vars.content.units();
                for (var j = 0; j < units.size; j++) {
                    var unit = units.get(j);
                    try {
                        if (unit.isHidden() || !filter.get(unit)) continue;
                    } catch (err) {
                        continue;
                    }
                    if (sameMod(modOf(unit), owner)) {
                        fallback = unit;
                        break;
                    }
                    if (fallback == null) fallback = unit;
                }
            }
            if (fallback != null && seq.get(fallback) < 1) seq.add(fallback, 1);
        }

        function topItem(build, item, capacity) {
            if (build.items == null || item == null) return;
            if (build.items.get(item) < capacity) build.items.set(item, capacity);
        }

        function topLiquid(build, liquid, capacity) {
            if (build.liquids == null || liquid == null) return;
            if (build.liquids.get(liquid) < capacity) build.liquids.set(liquid, capacity);
        }

        function fillRecipeObject(build, recipe, iCap, lCap) {
            if (recipe == null) return false;
            var filled = false;
            try {
                if (recipe.inputItem != null) {
                    fillItemStacks(build, recipe.inputItem, iCap);
                    filled = true;
                }
            } catch (err) {
            }
            try {
                if (recipe.inputLiquid != null) {
                    fillLiquidStacks(build, recipe.inputLiquid, lCap);
                    filled = true;
                }
            } catch (err) {
            }
            try {
                if (recipe.inputPayload != null) {
                    fillPayloadStacks(build, recipe.inputPayload);
                    filled = true;
                }
            } catch (err) {
            }
            return filled;
        }

        function blockRecipe(block) {
            try {
                var recipes = block.recipes;
                if (recipes == null || countOf(recipes) <= 0) return null;
                return atOf(recipes, 0);
            } catch (err) {
                return null;
            }
        }

        function hasLiquidOutput(block) {
            try {
                if (block.outputLiquid != null) return true;
                if (countOf(block.outputLiquids) > 0) return true;
            } catch (err) {
            }
            try {
                var recipes = block.recipes;
                if (recipes != null && countOf(recipes) > 0) {
                    for (var i = 0; i < countOf(recipes); i++) {
                        var recipe = atOf(recipes, i);
                        if (recipe == null) continue;
                        if (recipe.outputLiquid != null) return true;
                        if (countOf(recipe.outputLiquids) > 0) return true;
                    }
                }
            } catch (err) {
            }
            return false;
        }

        function voidBlock(type) {
            var name = type === "liquid" ? config.liquidVoid : config.itemVoid;
            var block = null;
            try {
                block = Vars.content.block(name);
            } catch (err) {
                block = null;
            }
            if (block == null) block = type === "liquid" ? Blocks.liquidVoid : Blocks.itemVoid;
            return block;
        }

        function consumerRecipe(build, consumer) {
            var func = null;
            try {
                func = consumer.display;
            } catch (err) {
                func = null;
            }
            if (func == null) {
                try {
                    func = consumer.recipe;
                } catch (err) {
                    func = null;
                }
            }
            if (func != null && isFunction(func.get)) {
                try {
                    var recipe = func.get(build);
                    if (recipe != null) return recipe;
                } catch (err) {
                }
            }
            return blockRecipe(build.block);
        }

        function fillBlockRecipe(build, block, iCap, lCap) {
            var recipe = blockRecipe(block);
            if (recipe == null) return;
            fillRecipeObject(build, recipe, iCap, lCap);
        }

        function feedAmmo(build) {
            var block = build.block;
            if (!(block instanceof ItemTurret)) return;
            var max = Number(block.maxAmmo) || 0;
            if (max <= 0 || build.totalAmmo >= max) return;
            var item = null;
            try {
                item = block.ammoTypes.keys().next();
            } catch (err) {
                item = null;
            }
            if (item == null) return;
            var guard = 0;
            while (build.totalAmmo < max && guard < 512) {
                build.handleItem(build, item);
                guard++;
            }
        }

        function feedUnknown(build, consumer, iCap, lCap) {
            var handled = false;
            var value = null;
            try {
                value = consumer.items;
            } catch (err) {
                value = null;
            }
            if (value != null) {
                if (value instanceof Item) {
                    topItem(build, value, iCap);
                    handled = true;
                } else if (value.item instanceof Item) {
                    topItem(build, value.item, iCap);
                    handled = true;
                } else if (isFunction(value.get) && countOf(value) <= 0) {
                    try {
                        var dynamicItems = value.get(build);
                        fillItemStacks(build, dynamicItems, iCap);
                        handled = true;
                    } catch (err) {
                    }
                } else {
                    fillItemStacks(build, value, iCap);
                    handled = true;
                }
            }
            try {
                value = consumer.liquid;
            } catch (err) {
                value = null;
            }
            if (value != null) {
                if (value instanceof Liquid) {
                    topLiquid(build, value, lCap);
                    handled = true;
                } else if (value.liquid instanceof Liquid) {
                    topLiquid(build, value.liquid, lCap);
                    handled = true;
                }
            }
            try {
                value = consumer.liquids;
            } catch (err) {
                value = null;
            }
            if (value != null) {
                if (value instanceof Liquid) {
                    topLiquid(build, value, lCap);
                    handled = true;
                } else if (value.liquid instanceof Liquid) {
                    topLiquid(build, value.liquid, lCap);
                    handled = true;
                } else if (isFunction(value.get) && countOf(value) <= 0) {
                    try {
                        var dynamicLiquids = value.get(build);
                        fillLiquidStacks(build, dynamicLiquids, lCap);
                        handled = true;
                    } catch (err) {
                    }
                } else {
                    fillLiquidStacks(build, value, lCap);
                    handled = true;
                }
            }
            try {
                value = consumer.payloads;
            } catch (err) {
                value = null;
            }
            if (value != null) {
                if (value instanceof Unlockable) {
                    var payloadSeq = build.getPayloads();
                    if (payloadSeq != null && payloadSeq.get(value) < 1) payloadSeq.add(value, 1);
                    handled = true;
                } else if (value.item instanceof Unlockable) {
                    var payloadSeq2 = build.getPayloads();
                    if (payloadSeq2 != null && payloadSeq2.get(value.item) < 1) payloadSeq2.add(value.item, 1);
                    handled = true;
                } else if (isFunction(value.get) && countOf(value) <= 0) {
                    try {
                        var dynamicPayloads = value.get(build);
                        fillPayloadStacks(build, dynamicPayloads);
                        handled = true;
                    } catch (err) {
                    }
                } else {
                    fillPayloadStacks(build, value);
                    handled = true;
                }
            }
            var recipe = consumerRecipe(build, consumer);
            if (recipe != null && fillRecipeObject(build, recipe, iCap, lCap)) handled = true;
            try {
                if (isFunction(consumer.getConsumed)) {
                    var consumed = consumer.getConsumed(build);
                    if (consumed != null) {
                        if (consumed instanceof Item) {
                            topItem(build, consumed, iCap);
                            handled = true;
                        } else if (consumed instanceof Liquid) {
                            topLiquid(build, consumed, lCap);
                            handled = true;
                        } else if (consumed instanceof Unlockable) {
                            var seq = build.getPayloads();
                            if (seq != null && seq.get(consumed) < 1) seq.add(consumed, 1);
                            handled = true;
                        }
                    }
                }
            } catch (err) {
            }
            var filter = null;
            try {
                filter = consumer.filter;
            } catch (err) {
                filter = null;
            }
            if (!handled && filter != null && isFunction(filter.get)) {
                pickItem(build, consumer, iCap);
                pickLiquid(build, consumer, lCap);
                pickPayload(build, consumer);
            }
        }

        function feedItems(build) {
            var block = build.block;
            if (block instanceof ItemTurret) feedAmmo(build);
            if (build.items == null || !block.hasItems) return;
            var iCap = itemCapacity(block);
            fillBlockRecipe(build, block, iCap, liquidCapacity(block));
            var consumers = block.consumers;
            if (consumers == null) return;
            for (var i = 0; i < consumers.length; i++) {
                var consumer = consumers[i];
                if (consumer instanceof ConsumePower) continue;
                if (consumer instanceof ConsumeItems) {
                    fillItemStacks(build, consumer.items, iCap);
                } else if (consumer instanceof ConsumeItemDynamic) {
                    fillItemStacks(build, consumer.items.get(build), iCap);
                } else if (consumer instanceof ConsumeItemFilter) {
                    pickItem(build, consumer, iCap);
                } else {
                    feedUnknown(build, consumer, iCap, liquidCapacity(block));
                }
            }
        }

        function feedLiquids(build) {
            var block = build.block;
            if (build.liquids == null || !block.hasLiquids) return;
            var lCap = liquidCapacity(block);
            fillBlockRecipe(build, block, itemCapacity(block), lCap);
            var consumers = block.consumers;
            if (consumers == null) return;
            for (var i = 0; i < consumers.length; i++) {
                var consumer = consumers[i];
                if (consumer instanceof ConsumePower) continue;
                if (consumer instanceof ConsumeLiquid) {
                    topLiquid(build, consumer.liquid, lCap);
                } else if (consumer instanceof ConsumeLiquids) {
                    fillLiquidStacks(build, consumer.liquids, lCap);
                } else if (consumer instanceof ConsumeLiquidFilter) {
                    pickLiquid(build, consumer, lCap);
                } else if (consumer instanceof ConsumeLiquidsDynamic) {
                    fillLiquidStacks(build, consumer.liquids.get(build), lCap);
                } else {
                    feedUnknown(build, consumer, itemCapacity(block), lCap);
                }
            }
        }

        function feedPayloads(build) {
            var block = build.block;
            if (build.getPayloads() == null) return;
            fillBlockRecipe(build, block, itemCapacity(block), liquidCapacity(block));
            var consumers = block.consumers;
            if (consumers == null) return;
            for (var i = 0; i < consumers.length; i++) {
                var consumer = consumers[i];
                if (consumer instanceof ConsumePower) continue;
                if (consumer instanceof ConsumePayloads) {
                    fillPayloadStacks(build, consumer.payloads);
                } else if (consumer instanceof ConsumePayloadDynamic) {
                    fillPayloadStacks(build, consumer.payloads.get(build));
                } else if (consumer instanceof ConsumePayloadFilter) {
                    pickPayload(build, consumer);
                } else {
                    feedUnknown(build, consumer, itemCapacity(block), liquidCapacity(block));
                }
            }
        }

        function energize(build) {
            if (build == null || build.power == null) return;
            build.power.status = 1;
            try {
                build.shouldConsumePower = true;
            } catch (err) {
            }
        }

        function feedBuild(build) {
            if (build == null || !build.isValid()) return;
            feedItems(build);
            feedLiquids(build);
            feedPayloads(build);
        }

        function safeFeed(build) {
            try {
                energize(build);
                feedBuild(build);
            } catch (err) {
                reportOnce("feed-" + String(build.block.name), err);
            }
        }

        function seedBuild(build) {
            if (build == null || !build.isValid()) return;
            try {
                energize(build);
                build.updateConsumption();
                energize(build);
            } catch (err) {
                reportOnce("seed-" + String(build.block.name), err);
            }
        }

        function heatRequirementOf(block) {
            try {
                if (block instanceof HeatConsumer) {
                    var consumerValue = Number(block.heatRequirement());
                    return !isNaN(consumerValue) && consumerValue > 0 ? consumerValue : 0;
                }
            } catch (err) {
            }
            var value = null;
            try {
                value = block.heatRequirement;
            } catch (err) {
                value = null;
            }
            if (isFunction(value)) {
                try {
                    value = block.heatRequirement();
                } catch (err) {
                    value = null;
                }
            }
            var number = Number(value);
            if (isNaN(number) || number <= 0) return 0;
            return number;
        }

        function powerSourceBlock() {
            var block = null;
            try {
                block = Vars.content.block(config.powerSource);
            } catch (err) {
                block = null;
            }
            if (block == null) block = Packages.mindustry.content.Blocks.powerSource;
            return block;
        }

        function heatSourceBlock() {
            var block = null;
            try {
                block = Vars.content.block(config.heatSource);
            } catch (err) {
                block = null;
            }
            if (block == null) block = Packages.mindustry.content.Blocks.heatSource;
            return block;
        }

        function placeContent(show, team) {
            for (var i = 0; i < show.items.length; i++) {
                var item = show.items[i];
                var tile = Vars.world.tile(item.x, item.y);
                if (tile == null) throw new Error("missing tile at " + item.x + "," + item.y);
                tile.setBlock(item.block, team, 0);
                show.tracked.push({x: item.x, y: item.y, name: String(item.block.name)});
            }
        }

        function placeVoids(show, team) {
            for (var i = 0; i < show.items.length; i++) {
                var item = show.items[i];
                var voids = item.voids;
                if (voids == null || voids.length === 0) continue;
                for (var v = 0; v < voids.length; v++) {
                    var slot = voids[v];
                    var block = slot.type === "heat" ? heatSourceBlock() : voidBlock(slot.type);
                    if (block == null) continue;
                    var x = item.x + slot.x;
                    var y = item.y + slot.y;
                    if (!inMap(x, y)) continue;
                    var tile = Vars.world.tile(x, y);
                    if (tile == null) continue;
                    tile.setBlock(block, team, 0);
                    show.infra.push({x: x, y: y, name: String(block.name)});
                    if (slot.type === "heat") item.heatPlaced = (item.heatPlaced || 0) + 1;
                }
            }
        }

        function setupPower(show, occ, avoid, team) {
            if (!config.supplyPower) return;
            var anyPower = false;
            var usage = 0;
            for (var i = 0; i < show.tracked.length; i++) {
                var build = buildAt(show.tracked[i]);
                if (build == null || build.power == null) continue;
                anyPower = true;
                try {
                    if (build.block.consPower != null) usage += Number(build.block.consPower.usage) || 0;
                } catch (err) {
                }
            }
            if (!anyPower) return;
            var source = powerSourceBlock();
            if (source == null) {
                say("[scarlet]No power source block found.");
                return;
            }
            try {
                if (!source.outputsPower) {
                    say("[scarlet]Configured power block does not output power.");
                    return;
                }
            } catch (err) {
                say("[scarlet]Configured power block cannot supply power.");
                return;
            }
            var count = Math.min(32, Math.max(1, Math.ceil(usage / config.powerPerSource)));
            var placed = 0;
            for (var n = 0; n < count; n++) {
                var pos = findFreeTile(occ, show.bounds, avoid);
                if (pos == null) break;
                var tile = Vars.world.tile(pos.x, pos.y);
                if (tile == null) break;
                tile.setBlock(source, team, 0);
                occ[key(pos.x, pos.y)] = true;
                show.infra.push({x: pos.x, y: pos.y, name: String(source.name)});
                placed++;
            }
            if (placed == 0) say("[scarlet]No space for a power source.");
        }

        function heatCandidates(item) {
            var out = [];
            var seen = {};
            function add(tx, ty) {
                var id = key(tx, ty);
                if (seen[id]) return;
                seen[id] = true;
                out.push({x: tx, y: ty});
            }
            var tiles = (item.baseFp || item.fp).tiles;
            for (var i = 0; i < tiles.length; i++) {
                var tx = item.x + tiles[i][0];
                var ty = item.y + tiles[i][1];
                add(tx + 1, ty);
                add(tx - 1, ty);
                add(tx, ty + 1);
                add(tx, ty - 1);
            }
            return out;
        }

        function setupHeat(show, occ, avoid, team) {
            if (!config.supplyHeat) return;
            var source = heatSourceBlock();
            if (source == null) {
                say("[scarlet]No heat source block found.");
                return;
            }
            var px = Vars.player == null ? -9999 : Vars.player.tileX();
            var py = Vars.player == null ? -9999 : Vars.player.tileY();
            var failures = 0;
            var placedCount = 0;
            for (var i = 0; i < show.items.length; i++) {
                var item = show.items[i];
                var build = buildAt({x: item.x, y: item.y});
                if (build == null) continue;
                var requirement = heatRequirementOf(build.block);
                if (requirement <= 0) continue;
                var need = Math.max(1, Math.ceil(requirement / config.heatPerSource));
                var remaining = need - (item.heatPlaced || 0);
                if (remaining <= 0) continue;
                var candidates = heatCandidates(item);
                var placed = 0;
                for (var c = 0; c < candidates.length && placed < remaining; c++) {
                    var pos = candidates[c];
                    if (!inMap(pos.x, pos.y) || !inPlayableArea(pos.x, pos.y)) continue;
                    if (pos.x == px && pos.y == py) continue;
                    if (occ[key(pos.x, pos.y)]) continue;
                    if (insideBounds(avoid, pos.x, pos.y, 2)) continue;
                    var tile = Vars.world.tile(pos.x, pos.y);
                    if (tile == null || tile.build != null || !tile.block().isAir()) continue;
                    tile.setBlock(source, team, 0);
                    occ[key(pos.x, pos.y)] = true;
                    show.infra.push({x: pos.x, y: pos.y, name: String(source.name)});
                    placed++;
                    placedCount++;
                }
                if (placed < remaining) failures++;
            }
            if (failures > 0) say("[scarlet]Heat sources could not be placed for " + failures + " block(s).");
        }

        function blockByName(name, fallback) {
            var block = null;
            try {
                block = Vars.content.block(name);
            } catch (err) {
                block = null;
            }
            return block == null ? fallback : block;
        }

        function floorBlock(name, fallback) {
            var block = blockByName(name, fallback);
            return block != null && block.isFloor() ? block.asFloor() : fallback;
        }

        function deepWaterBlock() {
            try {
                if (Blocks.deepwater != null) return Blocks.deepwater;
            } catch (err) {
            }
            try {
                if (Blocks.deepWater != null) return Blocks.deepWater;
            } catch (err) {
            }
            return null;
        }

        function unitWaterFloor() {
            var fallback = deepWaterBlock();
            var block = blockByName(config.unitWater, null);
            if (block == null || !block.isFloor()) block = blockByName("deepwater", null);
            if (block == null || !block.isFloor()) block = blockByName("deep-water", null);
            if (block == null || !block.isFloor()) block = fallback;
            return block != null && block.isFloor() ? block.asFloor() : null;
        }

        function unitLandFloor() {
            var fallback = null;
            try {
                fallback = Blocks.metalTiles9;
            } catch (err) {
            }
            var block = blockByName(config.unitFloor, null);
            if (block == null || !block.isFloor()) block = blockByName("metal-tiles-9", null);
            if (block == null || !block.isFloor()) block = fallback;
            return block != null && block.isFloor() ? block.asFloor() : null;
        }

        function trackGround(show, tile) {
            if (show.groundSeen == null) show.groundSeen = {};
            var id = key(tile.x, tile.y);
            if (show.groundSeen[id]) return;
            show.groundSeen[id] = true;
            show.ground.push({
                x: tile.x,
                y: tile.y,
                floor: String(tile.floor().name),
                overlay: String(tile.overlay().name)
            });
        }

        function setTileGround(show, tile, floor, overlay) {
            if (tile == null) return;
            trackGround(show, tile);
            if (floor != null) tile.setFloor(floor);
            if (overlay != null) {
                if (overlay === Blocks.air) tile.clearOverlay();
                else tile.setOverlay(overlay);
            }
        }

        function restoreGround(show) {
            if (show == null || show.ground == null) return;
            for (var i = 0; i < show.ground.length; i++) {
                var entry = show.ground[i];
                var tile = Vars.world.tile(entry.x, entry.y);
                if (tile == null) continue;
                var floor = blockByName(entry.floor, null);
                if (floor != null && floor.isFloor()) tile.setFloor(floor.asFloor());
                var overlay = blockByName(entry.overlay, Blocks.air);
                if (overlay == null || overlay === Blocks.air) tile.clearOverlay();
                else tile.setOverlay(overlay);
            }
        }

        function findOreOverlay(drill) {
            var tier = Number(drill.tier) || 0;
            var blockedItems = null;
            var blockedItem = null;
            try {
                blockedItems = drill.blockedItems;
            } catch (err) {
            }
            try {
                blockedItem = drill.blockedItem;
            } catch (err) {
            }
            var owner = modOf(drill);
            var fallback = null;
            var blocks = Vars.content.blocks();
            for (var i = 0; i < blocks.size; i++) {
                var block = blocks.get(i);
                if (block == null || !block.isOverlay() || block.itemDrop == null) continue;
                try {
                    if (block.wallOre) continue;
                } catch (err) {
                }
                if (block.itemDrop.hardness > tier) continue;
                if (blockedItem != null && block.itemDrop == blockedItem) continue;
                try {
                    if (blockedItems != null && blockedItems.contains(block.itemDrop)) continue;
                } catch (err) {
                }
                if (sameMod(modOf(block), owner)) return block;
                if (fallback == null) fallback = block;
            }
            return fallback;
        }

        function prepareOtherGround(show) {
            if (!config.prepareGround) return;
            for (var i = 0; i < show.items.length; i++) {
                var item = show.items[i];
                var block = item.block;
                var build = buildAt({x: item.x, y: item.y});
                if (build == null) continue;
                if (block instanceof Drill) {
                    var ore = findOreOverlay(block);
                    if (ore == null) continue;
                    var tiles = (item.baseFp || item.fp).tiles;
                    for (var t = 0; t < tiles.length; t++) {
                        var tile = Vars.world.tile(item.x + tiles[t][0], item.y + tiles[t][1]);
                        if (tile != null) setTileGround(show, tile, null, ore);
                    }
                } else if (block instanceof Pump) {
                    var solid = block instanceof SolidPump;
                    var floor = null;
                    if (solid) {
                        var attribute = null;
                        try {
                            attribute = block.attribute;
                        } catch (err) {
                        }
                        if (attribute != null) {
                            var floors = Vars.content.blocks();
                            for (var f = 0; f < floors.size; f++) {
                                var candidate = floors.get(f);
                                if (candidate == null || !candidate.isFloor()) continue;
                                try {
                                    if (candidate.attributes.get(attribute) > 0) {
                                        floor = candidate.asFloor();
                                        break;
                                    }
                                } catch (err) {
                                }
                            }
                        }
                        if (floor == null) floor = floorBlock("dark-panel-1", Blocks.darkPanel1);
                    } else {
                        floor = floorBlock("water", Blocks.water);
                    }
                    var ptiles = (item.baseFp || item.fp).tiles;
                    for (var p = 0; p < ptiles.length; p++) {
                        var ptile = Vars.world.tile(item.x + ptiles[p][0], item.y + ptiles[p][1]);
                        if (ptile != null) setTileGround(show, ptile, floor, null);
                    }
                }
            }
        }

        function prepareUnitGround(show, item) {
            if (!config.prepareGround) return;
            var naval = false;
            try {
                naval = unitIsNaval(item.unit);
            } catch (err) {
                naval = false;
            }
            var floor = naval ? unitWaterFloor() : unitLandFloor();
            var size = Math.max(8, Number(item.unit.hitSize) || 8);
            var pad = item.pad != null ? Math.max(0, Number(item.pad) || 0) : unitFloorPad();
            var reach = size / 2 + pad;
            var x1 = Math.floor((item.x - reach) / 8);
            var y1 = Math.floor((item.y - reach) / 8);
            var x2 = Math.floor((item.x + reach - 0.001) / 8);
            var y2 = Math.floor((item.y + reach - 0.001) / 8);
            for (var x = x1; x <= x2; x++) {
                for (var y = y1; y <= y2; y++) {
                    if (!inMap(x, y)) continue;
                    var tile = Vars.world.tile(x, y);
                    if (tile != null) setTileGround(show, tile, floor, Blocks.air);
                }
            }
        }

        function unitIsNaval(unit) {
            try {
                return !!unit.naval;
            } catch (err) {
                return false;
            }
        }

        function findExistingShowcaseUnit(type, x, y, team) {
            var seq = Groups.unit.rawSeq();
            var best = null;
            var bestDst = 128 * 128;
            for (var i = 0; i < seq.size; i++) {
                var unit = seq.get(i);
                if (unit == null || unit.team != team) continue;
                if (String(unit.type().name) !== String(type.name)) continue;
                var dx = unit.x - x;
                var dy = unit.y - y;
                var dst = dx * dx + dy * dy;
                if (dst < bestDst) {
                    bestDst = dst;
                    best = unit;
                }
            }
            return best;
        }

        function spawnShowcaseUnit(show, type, x, y, team) {
            try {
                prepareUnitGround(show, {unit: type, x: x, y: y});
            } catch (err) {
                reportOnce("unit-ground-" + type.name, err);
            }
            var unit = type.spawn(team, x, y);
            if (unit == null) return null;
            var entry = {
                unit: unit,
                type: String(type.name),
                x: x,
                y: y,
                size: Math.max(8, Number(type.hitSize) || 8),
                pad: unitFloorPad()
            };
            show.units.push(entry);
            return entry;
        }

        function computeUnitBounds(units) {
            var out = null;
            for (var i = 0; i < units.length; i++) {
                var entry = units[i];
                var size = entry.size;
                var pad = entry.pad != null ? Math.max(0, Number(entry.pad) || 0) : unitFloorPad();
                var reach = size / 2 + pad;
                var x1 = Math.floor((entry.x - reach) / 8);
                var y1 = Math.floor((entry.y - reach) / 8);
                var x2 = Math.floor((entry.x + reach - 0.001) / 8);
                var y2 = Math.floor((entry.y + reach - 0.001) / 8);
                if (out == null) {
                    out = {x1: x1, y1: y1, x2: x2, y2: y2};
                } else {
                    out.x1 = Math.min(out.x1, x1);
                    out.y1 = Math.min(out.y1, y1);
                    out.x2 = Math.max(out.x2, x2);
                    out.y2 = Math.max(out.y2, y2);
                }
            }
            return out;
        }

        function saveUnitTag() {
            var show = showcases.units;
            if (show == null || Vars.state == null || Vars.state.rules == null) return;
            var parts = [];
            for (var i = 0; i < show.units.length; i++) {
                var entry = show.units[i];
                if (entry.unit == null || !entry.unit.isAdded()) continue;
                parts.push(Math.round(entry.unit.x) + "," + Math.round(entry.unit.y) + "," + entry.type);
            }
            if (parts.length === 0) {
                removeTag("units");
                return;
            }
            var target = show.key == null ? "__all__" : String(show.key);
            try {
                Vars.state.rules.tags.put(tagPrefix + "units", target + "#" + parts.join(";"));
            } catch (err) {
                reportOnce("tag-save-units", err);
            }
        }

        function restoreUnits() {
            if (showcases.units != null || Vars.state == null || Vars.state.rules == null || Vars.player == null) return;
            var tag = null;
            try {
                tag = Vars.state.rules.tags.get(tagPrefix + "units");
            } catch (err) {
                tag = null;
            }
            if (tag == null || tag.length == 0) return;
            var parts = tag.split("#");
            var target = parts.length > 0 ? parts[0] : "__all__";
            var key = target === "__all__" ? null : target;
            var positions = decodePositions(parts.length > 1 ? parts[1] : "");
            var team = Vars.player.team();
            var show = {kind: "units", key: key, items: [], tracked: [], infra: [], units: [], ground: [], groundSeen: {}, bounds: null};
            showcases.units = show;
            for (var i = 0; i < positions.length; i++) {
                var pos = positions[i];
                var type = null;
                try {
                    type = Vars.content.unit(pos.name);
                } catch (err) {
                    type = null;
                }
                if (type == null) continue;
                var unit = findExistingShowcaseUnit(type, pos.x, pos.y, team);
                if (unit != null) {
                    try {
                        prepareUnitGround(show, {unit: type, x: unit.x, y: unit.y});
                    } catch (err) {
                        reportOnce("unit-ground-" + type.name, err);
                    }
                    show.units.push({
                        unit: unit,
                        type: String(type.name),
                        x: unit.x,
                        y: unit.y,
                        size: Math.max(8, Number(type.hitSize) || 8),
                        pad: unitFloorPad()
                    });
                } else {
                    try {
                        spawnShowcaseUnit(show, type, pos.x, pos.y, team);
                    } catch (err) {
                        reportOnce("unit-spawn-" + type.name, err);
                    }
                }
            }
            if (show.units.length === 0) {
                restoreGround(show);
                removeTag("units");
                showcases.units = null;
                return;
            }
            activeMod = key;
            show.bounds = computeUnitBounds(show.units);
            saveUnitTag();
        }

        function clearUnits() {
            var show = showcases.units;
            if (show != null) {
                for (var i = 0; i < show.units.length; i++) {
                    var unit = show.units[i].unit;
                    if (unit != null && unit.isAdded()) {
                        try {
                            unit.remove();
                        } catch (err) {
                        }
                    }
                }
                restoreGround(show);
                showcases.units = null;
            }
            removeTag("units");
        }

        function mergePower(show) {
            var sources = [];
            for (var i = 0; i < show.infra.length; i++) {
                var build = buildAt(show.infra[i]);
                if (build == null || build.power == null) continue;
                try {
                    if (build.block.outputsPower) sources.push(build);
                } catch (err) {
                }
            }
            for (var g = 0; g < show.tracked.length; g++) {
                var generator = buildAt(show.tracked[g]);
                if (generator == null || generator.power == null) continue;
                try {
                    if (generator.block.outputsPower) sources.push(generator);
                } catch (err) {
                }
            }
            if (sources.length == 0) return;
            var main = sources[0];
            for (var s = 1; s < sources.length; s++) {
                try {
                    main.power.graph.addGraph(sources[s].power.graph);
                } catch (err) {
                    reportOnce("merge-source", err);
                }
            }
            for (var t = 0; t < show.tracked.length; t++) {
                var consumer = buildAt(show.tracked[t]);
                if (consumer == null || consumer.power == null) continue;
                try {
                    main.power.graph.addGraph(consumer.power.graph);
                } catch (err) {
                    reportOnce("merge-" + String(consumer.block.name), err);
                }
            }
            for (var e = 0; e < show.tracked.length; e++) {
                var energized = buildAt(show.tracked[e]);
                if (energized != null) energize(energized);
            }
        }

        function refillInfra(show) {
            for (var i = 0; i < show.infra.length; i++) {
                var build = buildAt(show.infra[i]);
                if (build == null || build.power == null) continue;
                try {
                    if (build.block.consPower != null && build.block.consPower.buffered) build.power.status = 1;
                } catch (err) {
                }
            }
        }

        function applySupport(kind) {
            var show = showcases[kind];
            if (show == null) return;
            for (var i = 0; i < show.tracked.length; i++) {
                if (!matchesName(buildAt(show.tracked[i]), show.tracked[i])) continue;
                var build = buildAt(show.tracked[i]);
                if (build == null) continue;
                safeFeed(build);
                seedBuild(build);
            }
            mergePower(show);
            refillInfra(show);
        }

        function computeBounds(tracked, infra) {
            var out = null;
            for (var i = 0; i < tracked.length; i++) {
                var pos = tracked[i];
                var build = buildAt(pos);
                if (build == null) continue;
                var fp = footprint(build.block);
                if (out == null) {
                    out = {x1: pos.x + fp.minX, y1: pos.y + fp.minY, x2: pos.x + fp.maxX, y2: pos.y + fp.maxY};
                } else {
                    out.x1 = Math.min(out.x1, pos.x + fp.minX);
                    out.y1 = Math.min(out.y1, pos.y + fp.minY);
                    out.x2 = Math.max(out.x2, pos.x + fp.maxX);
                    out.y2 = Math.max(out.y2, pos.y + fp.maxY);
                }
            }
            for (var j = 0; j < infra.length; j++) {
                var p = infra[j];
                if (out == null) {
                    out = {x1: p.x, y1: p.y, x2: p.x, y2: p.y};
                } else {
                    out.x1 = Math.min(out.x1, p.x);
                    out.y1 = Math.min(out.y1, p.y);
                    out.x2 = Math.max(out.x2, p.x);
                    out.y2 = Math.max(out.y2, p.y);
                }
            }
            return out;
        }

        function encodePositions(list) {
            var parts = [];
            for (var i = 0; i < list.length; i++) {
                parts.push(list[i].x + "," + list[i].y + "," + list[i].name);
            }
            return parts.join(";");
        }

        function decodePositions(text) {
            var out = [];
            if (text == null || text.length == 0) return out;
            var segments = text.split(";");
            for (var i = 0; i < segments.length; i++) {
                var parts = segments[i].split(",");
                if (parts.length < 2) continue;
                var x = parseInt(parts[0], 10);
                var y = parseInt(parts[1], 10);
                if (isNaN(x) || isNaN(y)) continue;
                out.push({x: x, y: y, name: parts.length > 2 ? String(parts[2]) : null});
            }
            return out;
        }

        function saveTag(kind) {
            var show = showcases[kind];
            if (show == null || Vars.state == null || Vars.state.rules == null) return;
            var target = show.key == null ? "__all__" : String(show.key);
            var value = target + "#" + encodePositions(show.tracked) + "#" + encodePositions(show.infra);
            try {
                Vars.state.rules.tags.put(tagPrefix + kind, value);
            } catch (err) {
                reportOnce("tag-save-" + kind, err);
            }
        }

        function removeTag(kind) {
            if (Vars.state == null || Vars.state.rules == null) return;
            try {
                Vars.state.rules.tags.remove(tagPrefix + kind);
            } catch (err) {
            }
        }

        function removeAt(pos) {
            if (pos == null) return;
            var tile = Vars.world.tile(pos.x, pos.y);
            if (tile == null || tile.build == null) return;
            if (!matchesName(tile.build, pos)) return;
            var block = tile.build.block;
            try {
                if (isFunction(block.getLinkTiles)) {
                    var links = block.getLinkTiles(tile, block.size, 0);
                    for (var i = 0; i < links.size; i++) {
                        var linkTile = links.get(i);
                        if (linkTile != null && linkTile.build != null && linkTile.build.block.isHidden()) {
                            linkTile.setAir();
                        }
                    }
                }
            } catch (err) {
            }
            tile.setAir();
        }

        function matchesKind(kind, block) {
            if (kind === "turrets") return isTurretBlock(block);
            if (kind === "factories") return isFactoryBlock(block);
            if (kind === "buildings") return isOtherBlock(block);
            return false;
        }

        function clearKind(kind, silent) {
            if (Vars.net.active() && !silent) {
                say("[scarlet]Singleplayer only.");
                return;
            }
            if (kind === "units") {
                clearUnits();
                if (!silent) say("[accent]Cleared units.");
                return;
            }
            var show = showcases[kind];
            if (show != null) {
                for (var i = 0; i < show.tracked.length; i++) removeAt(show.tracked[i]);
                for (var j = 0; j < show.infra.length; j++) removeAt(show.infra[j]);
                restoreGround(show);
                showcases[kind] = null;
            }
            removeTag(kind);
            if (!silent) say("[accent]Cleared " + kind + ".");
        }

        function clearAll() {
            if (Vars.net.active()) {
                say("[scarlet]Singleplayer only.");
                return;
            }
            for (var i = 0; i < kinds.length; i++) clearKind(kinds[i].key, true);
            say("[accent]Cleared all showcases.");
        }

        function otherBounds(kind) {
            var out = null;
            for (var i = 0; i < kinds.length; i++) {
                if (kinds[i].key === kind) continue;
                var show = showcases[kinds[i].key];
                if (show == null || show.bounds == null) continue;
                if (out == null) {
                    out = {x1: show.bounds.x1, y1: show.bounds.y1, x2: show.bounds.x2, y2: show.bounds.y2};
                } else {
                    out.x1 = Math.min(out.x1, show.bounds.x1);
                    out.y1 = Math.min(out.y1, show.bounds.y1);
                    out.x2 = Math.max(out.x2, show.bounds.x2);
                    out.y2 = Math.max(out.y2, show.bounds.y2);
                }
            }
            return out;
        }

        function ownsBuild(kind, x, y) {
            var show = showcases[kind];
            if (show == null) return false;
            for (var i = 0; i < show.tracked.length; i++) {
                if (show.tracked[i].x == x && show.tracked[i].y == y) return true;
            }
            for (var j = 0; j < show.infra.length; j++) {
                if (show.infra[j].x == x && show.infra[j].y == y) return true;
            }
            return false;
        }

        function hasForeignBuild(bounds, kind) {
            if (bounds == null) return false;
            var x1 = Math.max(0, Math.floor(bounds.x1));
            var y1 = Math.max(0, Math.floor(bounds.y1));
            var x2 = Math.min(Vars.world.width() - 1, Math.ceil(bounds.x2));
            var y2 = Math.min(Vars.world.height() - 1, Math.ceil(bounds.y2));
            for (var y = y1; y <= y2; y++) {
                for (var x = x1; x <= x2; x++) {
                    var tile = Vars.world.tile(x, y);
                    if (tile == null || (tile.build == null && tile.block().isAir())) continue;
                    if (ownsBuild(kind, x, y)) continue;
                    try {
                        if (tile.build != null && tile.build.block.isHidden()) continue;
                    } catch (err) {
                    }
                    return true;
                }
            }
            return false;
        }

        function canGenerate() {
            if (Vars.headless || Vars.state == null || !Vars.state.isGame() || Vars.player == null || Vars.player.unit() == null) {
                say("[scarlet]Enter a singleplayer game first.");
                return false;
            }
            if (Vars.state.isEditor()) {
                say("[scarlet]Not available in the editor.");
                return false;
            }
            if (Vars.net.active()) {
                say("[scarlet]Singleplayer only.");
                return false;
            }
            return true;
        }

        function generate(kind) {
            if (!canGenerate()) return;
            var list = collect(kind, activeMod);
            if (list.length === 0) {
                say("[scarlet]No " + kind + " found for " + activeLabel() + ".");
                return;
            }
            var originX = Vars.player.tileX() + config.originPad;
            var originY = Vars.player.tileY() + config.originPad;
            var team = Vars.player.team();
            if (kind === "units") {
                if (list.length > config.maxUnits) {
                    say("[scarlet]Too many units (" + list.length + "). Select one mod or raise maxUnits.");
                    return;
                }
                var planUnits = layoutUnits(list, originX * 8, originY * 8);
                if (planUnits == null) {
                    say("[scarlet]Not enough space for units. Move left/down and retry.");
                    return;
                }
                var unitBounds = {
                    x1: Math.floor(originX),
                    y1: Math.floor(originY),
                    x2: Math.ceil(originX + planUnits.width / 8),
                    y2: Math.ceil(originY + planUnits.height / 8)
                };
                var avoidUnits = otherBounds(kind);
                if (intersects(unitBounds, avoidUnits, 4)) {
                    say("[scarlet]Another showcase is in the way. Move or clear it.");
                    return;
                }
                if (hasForeignBuild(unitBounds, "units")) {
                    say("[scarlet]Existing buildings are in the way. Move or clear them.");
                    return;
                }
                clearUnits();
                var unitShow = {
                    kind: "units",
                    key: activeMod,
                    items: [],
                    tracked: [],
                    infra: [],
                    units: [],
                    ground: [],
                    groundSeen: {},
                    bounds: unitBounds
                };
                showcases.units = unitShow;
                for (var u = 0; u < planUnits.items.length; u++) {
                    var unitItem = planUnits.items[u];
                    try {
                        spawnShowcaseUnit(unitShow, unitItem.unit, unitItem.x, unitItem.y, team);
                    } catch (err) {
                        reportOnce("unit-spawn-" + unitItem.unit.name, err);
                    }
                }
                if (unitShow.units.length === 0) {
                    clearUnits();
                    say("[scarlet]Unit spawn failed.");
                    return;
                }
                unitShow.bounds = computeUnitBounds(unitShow.units) || unitBounds;
                saveUnitTag();
                say("[accent]Spawned " + unitShow.units.length + " units for " + activeLabel() + ".");
                return;
            }
            if (list.length > config.maxBlocks) {
                say("[scarlet]Too many blocks (" + list.length + "). Select one mod or raise maxBlocks.");
                return;
            }
            var entries = prepareEntries(kind, list);
            var plan = layoutPlan(entries, originX, originY);
            if (plan == null) {
                say("[scarlet]Not enough space. Move left/down and retry.");
                return;
            }
            if (originY + plan.height > Vars.world.height() - 1) {
                say("[scarlet]Not enough vertical space. Move down and retry.");
                return;
            }
            var contentBounds = {x1: originX, y1: originY, x2: originX + plan.width, y2: originY + plan.height};
            var avoid = otherBounds(kind);
            if (intersects(contentBounds, avoid, 4)) {
                say("[scarlet]Another showcase is in the way. Move or clear it.");
                return;
            }
            if (hasForeignBuild(contentBounds, kind)) {
                say("[scarlet]Existing buildings are in the way. Move or clear them.");
                return;
            }
            clearKind(kind, true);
            var show = {
                kind: kind,
                key: activeMod,
                items: plan.items,
                tracked: [],
                infra: [],
                ground: [],
                groundSeen: {},
                bounds: contentBounds
            };
            showcases[kind] = show;
            try {
                placeContent(show, team);
                placeVoids(show, team);
                if (kind === "buildings") prepareOtherGround(show);
            } catch (err) {
                clearKind(kind, true);
                say("[scarlet]Placement failed: " + err);
                return;
            }
            var occ = occupancyOf(plan);
            try {
                setupPower(show, occ, avoid, team);
            } catch (err) {
                reportOnce("power-setup", err);
            }
            try {
                setupHeat(show, occ, avoid, team);
            } catch (err) {
                reportOnce("heat-setup", err);
            }
            try {
                applySupport(kind);
            } catch (err) {
                reportOnce("support-" + kind, err);
            }
            show.bounds = computeBounds(show.tracked, show.infra) || contentBounds;
            saveTag(kind);
            say("[accent]Spawned " + list.length + " " + kind + " for " + activeLabel() + ".");
        }

        function restoreKind(kind) {
            if (showcases[kind] != null || Vars.state == null || Vars.state.rules == null) return;
            var tag = null;
            try {
                tag = Vars.state.rules.tags.get(tagPrefix + kind);
            } catch (err) {
                tag = null;
            }
            if (tag == null || tag.length == 0) return;
            var parts = tag.split("#");
            var target = parts.length > 0 ? parts[0] : "__all__";
            var keyValue = target === "__all__" ? null : target;
            var trackedPositions = decodePositions(parts.length > 1 ? parts[1] : "");
            var infraPositions = decodePositions(parts.length > 2 ? parts[2] : "");
            var tracked = [];
            var infra = [];
            for (var i = 0; i < trackedPositions.length; i++) {
                var pos = trackedPositions[i];
                var build = buildAt(pos);
                if (build == null || !matchesName(build, pos)) continue;
                if (!matchesKind(kind, build.block)) continue;
                tracked.push({x: pos.x, y: pos.y, name: String(build.block.name)});
            }
            for (var j = 0; j < infraPositions.length; j++) {
                var ipos = infraPositions[j];
                var ibuild = buildAt(ipos);
                if (ibuild == null || !matchesName(ibuild, ipos)) continue;
                infra.push({x: ipos.x, y: ipos.y, name: String(ibuild.block.name)});
            }
            if (tracked.length === 0) {
                for (var r = 0; r < infra.length; r++) removeAt(infra[r]);
                removeTag(kind);
                return;
            }
            activeMod = keyValue;
            showcases[kind] = {
                kind: kind,
                key: keyValue,
                items: [],
                tracked: tracked,
                infra: infra,
                ground: [],
                groundSeen: {},
                bounds: computeBounds(tracked, infra)
            };
            applySupport(kind);
        }

        function restoreAll() {
            if (Vars.headless || Vars.net.active() || Vars.state == null || !Vars.state.isGame()) return;
            for (var i = 0; i < kinds.length; i++) {
                try {
                    if (kinds[i].key === "units") {
                        restoreUnits();
                    } else {
                        restoreKind(kinds[i].key);
                    }
                } catch (err) {
                    reportOnce("restore-" + kinds[i].key, err);
                }
            }
        }

        function showDialog() {
            if (Vars.headless || Vars.state == null || !Vars.state.isGame() || Vars.ui == null) return;
            var styles = Packages.mindustry.ui.Styles;
            var dialog = new Packages.mindustry.ui.dialogs.BaseDialog("Content Showcase");
            var info = new Packages.arc.scene.ui.Label("");
            var refresh = function () {
                var turrets = 0;
                var factories = 0;
                var units = 0;
                var buildings = 0;
                try {
                    turrets = collect("turrets", activeMod).length;
                    factories = collect("factories", activeMod).length;
                    units = collect("units", activeMod).length;
                    buildings = collect("buildings", activeMod).length;
                } catch (err) {
                }
                info.setText("Target: " + activeLabel() + "\nTurrets: " + turrets + "    Factories: " + factories + "\nUnits: " + units + "    Buildings: " + buildings);
            };
            function addChoice(pane, label, value) {
                pane.button(label, styles.defaultt, run(function () {
                    activeMod = value;
                    refresh();
                })).width(520).row();
            }
            dialog.cont.add(info).width(540).left().pad(6).row();
            dialog.cont.pane(cons(function (pane) {
                pane.defaults().height(36).pad(2);
                addChoice(pane, "All mods", null);
                addChoice(pane, "Vanilla", "__vanilla__");
                var mods = enabledMods();
                for (var i = 0; i < mods.length; i++) {
                    addChoice(pane, modLabel(mods[i]), String(mods[i].name));
                }
            })).width(560).height(230).row();
            dialog.cont.table(cons(function (row) {
                row.defaults().width(120).height(46).pad(4);
                row.button("Turrets", styles.defaultt, run(function () {
                    generate("turrets");
                }));
                row.button("Factories", styles.defaultt, run(function () {
                    generate("factories");
                }));
                row.button("Units", styles.defaultt, run(function () {
                    generate("units");
                }));
                row.button("Buildings", styles.defaultt, run(function () {
                    generate("buildings");
                }));
            })).row();
            dialog.cont.table(cons(function (row) {
                row.defaults().width(140).height(46).pad(4);
                row.button("Clear All", styles.defaultt, run(clearAll));
            })).row();
            dialog.cont.add("Select a target, then generate. F4 menu, F7 turrets, F9 factories, F2 units, F3 buildings.").pad(4).row();
            dialog.addCloseButton();
            refresh();
            dialog.show();
        }

        function buildHud() {
            if (Vars.headless || Vars.ui == null || Vars.ui.hudGroup == null) return;
            var styles = Packages.mindustry.ui.Styles;
            var touchable = Packages.arc.scene.event.Touchable;
            Vars.ui.hudGroup.fill(cons(function (table) {
                table.touchable = touchable.childrenOnly;
                table.bottom().left().margin(10);
                table.visible(boolp(function () {
                    return Vars.ui != null && Vars.ui.hudfrag != null && Vars.ui.hudfrag.shown();
                }));
                table.table(styles.black6, cons(function (row) {
                    row.defaults().height(40).pad(2);
                    row.button("Turrets", styles.defaultt, run(function () {
                        generate("turrets");
                    })).width(96);
                    row.button("Factories", styles.defaultt, run(function () {
                        generate("factories");
                    })).width(96);
                    row.button("Units", styles.defaultt, run(function () {
                        generate("units");
                    })).width(80);
                    row.button("Buildings", styles.defaultt, run(function () {
                        generate("buildings");
                    })).width(92);
                    row.row();
                    row.button("Menu", styles.defaultt, run(showDialog)).width(96);
                    row.button("Clear", styles.defaultt, run(clearAll)).width(96);
                }));
            }));
        }

        function registerOne(handler, name, description, action) {
            try {
                handler.removeCommand(name);
            } catch (err) {
            }
            handler.register(name, "", description, cons(function (args) {
                action();
            }));
        }

        function registerCommands() {
            if (Vars.netServer == null || Vars.netServer.clientCommands == null) return;
            var handler = Vars.netServer.clientCommands;
            registerOne(handler, "content-showcase-menu", "Open the content showcase menu.", showDialog);
            registerOne(handler, "content-showcase-turrets", "Spawn modded turrets.", function () {
                generate("turrets");
            });
            registerOne(handler, "content-showcase-factories", "Spawn modded factories.", function () {
                generate("factories");
            });
            registerOne(handler, "content-showcase-units", "Spawn modded units.", function () {
                generate("units");
            });
            registerOne(handler, "content-showcase-buildings", "Spawn other modded buildings.", function () {
                generate("buildings");
            });
            registerOne(handler, "content-showcase-clear", "Clear generated showcases.", clearAll);
        }

        function registerHotkeys() {
            var trigger = Packages.mindustry.game.EventType.Trigger;
            var keyCode = Packages.arc.input.KeyCode;
            Events.run(trigger.update, run(function () {
                if (Vars.headless || Vars.net.active() || Vars.state == null || !Vars.state.isGame()) return;
                if (Vars.ui == null || Vars.ui.chatfrag == null || Vars.ui.chatfrag.shown()) return;
                if (Vars.ui.consolefrag != null && Vars.ui.consolefrag.shown()) return;
                if (Core.scene.getKeyboardFocus() != null) return;
                if (Core.input.keyTap(keyCode.f4)) showDialog();
                if (Core.input.keyTap(keyCode.f7)) generate("turrets");
                if (Core.input.keyTap(keyCode.f9)) generate("factories");
                if (Core.input.keyTap(keyCode.f2)) generate("units");
                if (Core.input.keyTap(keyCode.f3)) generate("buildings");
                if (Core.input.keyTap(keyCode.f10)) clearAll();
            }));
        }

        function registerFeeder() {
            var trigger = Packages.mindustry.game.EventType.Trigger;
            Events.run(trigger.update, run(function () {
                if (Vars.headless || Vars.net.active() || Vars.state == null || !Vars.state.isGame() || Vars.state.isPaused()) return;
                var tick = Math.floor(Vars.state.tick);
                for (var i = 0; i < kinds.length; i++) {
                    var show = showcases[kinds[i].key];
                    if (show != null) refillInfra(show);
                }
                if (showcases.units != null && tick - lastUnitTagTick >= 30) {
                    lastUnitTagTick = tick;
                    saveUnitTag();
                }
                if (tick - lastFeedTick < config.feedInterval) return;
                lastFeedTick = tick;
                for (var i = 0; i < kinds.length; i++) {
                    var show = showcases[kinds[i].key];
                    if (show == null) continue;
                    for (var j = 0; j < show.tracked.length; j++) {
                        var pos = show.tracked[j];
                        var build = buildAt(pos);
                        if (build == null || !matchesName(build, pos)) continue;
                        safeFeed(build);
                    }
                }
            }));
        }

        function install() {
            if (installed) return;
            installed = true;
            if (Vars.headless) {
                try {
                    Log.info("[ContentShowcase] UI is unavailable on headless servers.");
                } catch (err) {
                }
                return;
            }
            try {
                buildHud();
            } catch (err) {
                reportOnce("hud", err);
            }
            try {
                registerCommands();
            } catch (err) {
                reportOnce("commands", err);
            }
            try {
                registerHotkeys();
            } catch (err) {
                reportOnce("hotkeys", err);
            }
            try {
                registerFeeder();
            } catch (err) {
                reportOnce("feeder", err);
            }
            try {
                var worldLoad = Packages.mindustry.game.EventType.WorldLoadEvent;
                Events.on(worldLoad, cons(function (event) {
                    showcases = {turrets: null, factories: null, units: null, buildings: null};
                    lastFeedTick = -999;
                    lastUnitTagTick = -999;
                    Core.app.post(run(function () {
                        restoreAll();
                    }));
                }));
            } catch (err) {
                reportOnce("worldload", err);
            }
            try {
                if (Vars.ui.consolefrag != null) {
                    Vars.ui.consolefrag.addMessage("[accent]Content Showcase ready. F4 menu, F7 turrets, F9 factories, F2 units, F3 buildings, F10 clear.");
                    if (Vars.state != null && Vars.state.isGame()) Vars.ui.consolefrag.hide();
                }
            } catch (err) {
            }
            try {
                if (Vars.state != null && Vars.state.isGame()) restoreAll();
            } catch (err) {
                reportOnce("restore-install", err);
            }
        }

        return {
            install: install,
            open: showDialog,
            generate: generate,
            clear: clearAll,
            config: config
        };
    })();
    __CONTENT_SHOWCASE__.install();
    if (__CONTENT_SHOWCASE__.config.autoOpen) __CONTENT_SHOWCASE__.open();
    "Content showcase loaded.";
} else {
    if (__CONTENT_SHOWCASE__.config.autoOpen) __CONTENT_SHOWCASE__.open();
    "Content showcase already loaded.";
}
