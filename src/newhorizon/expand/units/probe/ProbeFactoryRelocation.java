package newhorizon.expand.units.probe;

import arc.math.Mathf;
import arc.struct.Seq;
import mindustry.world.Tile;
import newhorizon.expand.units.advanced.AncientAdvancedAttackFramework;
import newhorizon.expand.units.ai.ProbeAI;
import newhorizon.expand.units.unitEntity.ProbeEntity;
import newhorizon.expand.units.unitEntity.SynapticClusterEntity;

import java.util.Comparator;

import static mindustry.Vars.tilesize;
import static mindustry.Vars.world;

final class ProbeFactoryRelocation {
    private static final int ANCHOR_STEP = 4;
    private static final int PLANS_PER_SEARCH = 32;

    private ProbeFactoryRelocation() {
    }

    static boolean arrange(ProbeEntity factory, float radius, Seq<ProbeEntity> probes) {
        if (!(factory.controller() instanceof ProbeAI)) return false;
        int networkId = AncientAdvancedAttackFramework.networkId(factory);
        SynapticClusterEntity node = AncientAdvancedAttackFramework.nearestNode(networkId, factory.x, factory.y);
        if (node == null) return false;

        Seq<Site> occupied = new Seq<>();
        for (ProbeEntity other : probes) {
            if (other == factory || !other.isValid() || (!other.factory && !other.factoryCandidate)) continue;
            boolean sameNetwork = other.team == factory.team && AncientAdvancedAttackFramework.networkId(other) == networkId;
            Tile target = other.miningTarget();
            if (target != null && sameNetwork && other.factory) return false;
            if (target == null && (!other.factory || ProbeFactoryLayout.moving(other))) continue;
            boolean canYield = sameNetwork && target == null && other.controller() instanceof ProbeAI
                    && productionValue(other) < productionValue(factory);
            occupied.add(new Site(other, target == null ? other.x : target.worldx(),
                    target == null ? other.y : target.worldy(), other.factoryRadius, canYield));
        }

        Seq<Tile> anchors = searchAnchors(node, factory.tileOn());
        Seq<Proposal> proposals = new Seq<>();
        for (Tile anchor : anchors) {
            float x = anchor.worldx();
            float y = anchor.worldy();
            if (!ProbeFactoryLayout.canBuildAt(factory, radius, x, y)) continue;
            Site expansion = new Site(factory, x, y, radius, false);
            Seq<Site> blockers = new Seq<>();
            float value = 0f;
            boolean possible = true;
            for (Site site : occupied) {
                if (!expansion.overlaps(site)) continue;
                if (!site.canYield) {
                    possible = false;
                    break;
                }
                blockers.add(site);
                value += productionValue(site.factory);
            }
            if (possible) proposals.add(new Proposal(expansion, blockers, value, factory.dst2(anchor)));
        }
        proposals.sort(Comparator.comparingDouble(Proposal::value).thenComparingInt(p -> p.blockers.size)
                .thenComparingDouble(Proposal::distance));

        for (int index = 0; index < Math.min(PLANS_PER_SEARCH, proposals.size); index++) {
            Seq<Site> moves = planMoves(proposals.get(index), occupied, anchors);
            if (moves == null) continue;
            for (Site site : moves) {
                site.factory.factoryRadius = site.radius;
                site.factory.miningTargetTile = world.tileWorld(site.x, site.y).array();
                if (site.factory.controller() instanceof ProbeAI colony) colony.clearCommands();
            }
            return true;
        }
        return false;
    }

    private static Seq<Tile> searchAnchors(SynapticClusterEntity node, Tile current) {
        int range = AncientAdvancedAttackFramework.NODE_OPERATION_RADIUS_TILES;
        int centerX = Mathf.round(node.x / tilesize);
        int centerY = Mathf.round(node.y / tilesize);
        Seq<Tile> anchors = new Seq<>();
        if (current != null) anchors.add(current);
        for (int x = Math.max(1, centerX - range); x <= Math.min(world.width() - 1, centerX + range); x += ANCHOR_STEP) {
            for (int y = Math.max(1, centerY - range); y <= Math.min(world.height() - 1, centerY + range); y += ANCHOR_STEP) {
                Tile tile = world.tile(x, y);
                if (tile != null && tile != current) anchors.add(tile);
            }
        }
        return anchors;
    }

    private static Seq<Site> planMoves(Proposal proposal, Seq<Site> occupied, Seq<Tile> anchors) {
        Seq<Site> reserved = occupied.select(site -> !proposal.blockers.contains(site, true));
        Seq<Site> moves = Seq.with(proposal.expansion);
        reserved.add(proposal.expansion);
        if (!hasExit(proposal.expansion, reserved)) return null;

        proposal.blockers.sort(Comparator.comparingDouble((Site site) -> requiredRadius(site.factory)).reversed());
        for (Site blocker : proposal.blockers) {
            Site destination = findDestination(blocker.factory, anchors, reserved, moves);
            if (destination == null) return null;
            reserved.add(destination);
            moves.add(destination);
        }
        return moves;
    }

    private static Site findDestination(ProbeEntity factory, Seq<Tile> anchors, Seq<Site> reserved, Seq<Site> moves) {
        float radius = requiredRadius(factory);
        float distance = Float.POSITIVE_INFINITY;
        Site nearest = null;
        for (Tile anchor : anchors) {
            float candidateDistance = factory.dst2(anchor);
            if (candidateDistance >= distance || !ProbeFactoryLayout.canBuildAt(factory, radius, anchor.worldx(), anchor.worldy())) continue;
            Site candidate = new Site(factory, anchor.worldx(), anchor.worldy(), radius, false);
            if (reserved.contains(candidate::overlaps)) continue;
            reserved.add(candidate);
            boolean exitsClear = hasExit(candidate, reserved) && !moves.contains(site -> !hasExit(site, reserved));
            reserved.pop();
            if (exitsClear) {
                nearest = candidate;
                distance = candidateDistance;
            }
        }
        return nearest;
    }

    private static boolean hasExit(Site site, Seq<Site> occupied) {
        if (site.factory.selectedProduction == null) return true;
        return ProbeFactoryExitAI.hasExit(site.factory, site.factory.selectedProduction, site.radius, site.x, site.y, (x, y, margin) -> {
            for (Site other : occupied) {
                if (other != site && ProbeFactoryLayout.blocksExit(x, y, margin, other.radius, other.x, other.y)) return false;
            }
            return true;
        });
    }

    private static float productionValue(ProbeEntity factory) {
        return factory.selectedProduction == null ? 0f : factory.productionRequirement;
    }

    private static float requiredRadius(ProbeEntity factory) {
        return factory.selectedProduction == null ? Math.min(factory.factoryRadius, ProbeProductionPlan.factoryRadius(null))
                : ProbeProductionPlan.factoryRadius(factory.selectedProduction);
    }

    private record Site(ProbeEntity factory, float x, float y, float radius, boolean canYield) {
        boolean overlaps(Site other) {
            return ProbeFactoryLayout.overlaps(radius, x, y, other.radius, other.x, other.y);
        }
    }

    private record Proposal(Site expansion, Seq<Site> blockers, float value, float distance) {
    }
}
