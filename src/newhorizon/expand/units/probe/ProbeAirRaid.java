package newhorizon.expand.units.probe;

import arc.util.Time;
import mindustry.game.Team;
import mindustry.gen.Building;
import newhorizon.expand.game.DefaultRaid;

import static mindustry.Vars.net;
import static mindustry.Vars.state;

public final class ProbeAirRaid {
    private ProbeAirRaid() {
    }

    public static void launch(ProbeScannerEntity scanner, Building target) {
        if (scanner == null || target == null || !target.isValid() || net.client()) return;

        Team friendly = state == null || state.rules == null ? null : state.rules.defaultTeam;
        Team threatTeam = scanner.team == friendly ? scanner.team : target.team;
        DefaultRaid.launchProbeRaid(scanner.team, threatTeam, scanner.x, scanner.y, target,
                (int) (Time.time + scanner.id() * 31L));
    }
}
