import edu.soe104.oregon.api.*;

public final class StockHunter extends Hunter {
    private final CattleDrive drive;
    private final int station;

    public StockHunter(String name, CattleDrive drive, int station) {
        super(name);
        this.drive = drive;
        this.station = station;
    }

    @Override
    public Action act(Situation situation) {
        int miles = situation.getTotalDistance() - situation.getDistanceSoFar();
        int health = getHealth();
        if (miles <= 0) {
            if (health <= 97 && situation.getFoodLevel() >= 13) {
                return Action.of(Action.Type.HEAL);
            }
            boolean canDressGame = health == 100 && situation.getAmmoLevel() >= 2
                    && situation.getFoodLevel() <= 484;
            return Action.of(canDressGame ? Action.Type.HUNT : Action.Type.REST);
        }

        Action.Type task = drive.assignment(situation, station);
        if (task == null) {
            if (health < 100) {
                task = Action.Type.REST;
            } else {
                task = miles <= 48 ? Action.Type.SCOUT : Action.Type.MOVE;
            }
        }
        return Action.of(task);
    }
}
