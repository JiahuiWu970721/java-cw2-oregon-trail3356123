import edu.soe104.oregon.api.*;

public final class WagonSmith extends Mechanic {
    private final CattleDrive drive;

    public WagonSmith(CattleDrive drive) {
        super("Faye");
        this.drive = drive;
    }

    @Override
    public Action act(Situation situation) {
        int miles = situation.getTotalDistance() - situation.getDistanceSoFar();
        if (miles <= 0) {
            if (getHealth() <= 97 && situation.getFoodLevel() >= 13) {
                return Action.of(Action.Type.HEAL);
            }
            return Action.of(Action.Type.REST);
        }
        Action.Type task = drive.assignment(situation, 2);
        if (task != null) {
            return Action.of(task);
        }
        if (getHealth() < 100) {
            return Action.of(Action.Type.REST);
        }
        return Action.of(miles <= 48 ? Action.Type.SCOUT : Action.Type.MOVE);
    }
}
