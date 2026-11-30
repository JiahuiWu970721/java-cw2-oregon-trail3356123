import edu.soe104.oregon.api.*;

public final class CattleDrive implements PartyStrategy, Resolver {
    private final HerdAccount account = new HerdAccount();
    private boolean cover;
    private CrewDuty crew;
    private int leanDays;
    private int lowestHealth;
    static final int HOME_RANGE = 140;

    public void muster(Member[] members) {
        crew = new CrewDuty(members, this);
    }

    public int leanDays() {
        return leanDays;
    }

    public int lowestHealth() {
        return lowestHealth;
    }

    public boolean coverNeeded() {
        return cover;
    }

    public Action.Type assignment(Situation snapshot, int station) {
        return crew.answer(snapshot, station);
    }

    @Override
    public Directive decide(PartyState state) {
        int miles = state.getTotalDistance() - state.getDistanceSoFar();
        int turn = state.getTurn();
        account.inspect(state.getResources(), miles);
        cover = false;
        lowestHealth = crew.checkHealth(turn);

        boolean earlyMarket = account.cash() > 200 && turn <= 4;
        boolean canLoiter = (121 - turn) * 12 > miles + 25;
        boolean restApproach = lowestHealth < 99 && miles < 125 && canLoiter;
        Directive.Pace pace = earlyMarket || restApproach ? Directive.Pace.SLOW : Directive.Pace.NORMAL;

        int grain = account.grain();
        boolean light = grain < 9 || (miles >= HOME_RANGE && leanDays < 2 && grain > account.cattle() + 5);
        if (light) {
            leanDays++;
            return new Directive(pace, Directive.Ration.BARE);
        }
        if (leanDays > 0) {
            leanDays--;
        }
        // When a large herd would eat the remainder, a full meal also helps wounded people.
        boolean supper = grain >= 18 && ((miles < HOME_RANGE && lowestHealth < 100)
                || (lowestHealth < 99 && grain <= account.cattle() + 18));
        Directive.Ration meal = supper ? Directive.Ration.FULL : Directive.Ration.MEAGER;
        return new Directive(pace, meal);
    }

    @Override
    public Resolution resolve(Event event) {
        if (event.isMarket()) {
            return account.bid(event);
        }
        int miles = account.milesToTown();
        String trouble = event.kind();
        int severity = event.severity();
        boolean near = miles < CattleDrive.HOME_RANGE;
        Resolution.Choice choice = Resolution.Choice.AVOID;
        if ("BREAKDOWN".equals(trouble) || "BAD_TRAIL".equals(trouble)) {
            choice = Resolution.Choice.SAFE;
        } else if ("HUNT_OPP".equals(trouble)) {
            cover = severity <= 3 && miles > CattleDrive.HOME_RANGE && account.grain() < 470;
            choice = cover ? Resolution.Choice.RISKY : Resolution.Choice.SAFE;
        } else if ("ILLNESS".equals(trouble)) {
            if (near || severity > 7 || account.grain() > 36) {
                choice = Resolution.Choice.SAFE;
            } else {
                cover = true;
            }
        } else if ("STORM".equals(trouble) && !near && severity <= 4) {
            cover = true;
            choice = Resolution.Choice.SAFE;
        } else if ("THEFT".equals(trouble) && account.cash() > 32 && account.grain() > 22) {
            choice = Resolution.Choice.SAFE;
        }
        return Resolution.of(choice);
    }
}
