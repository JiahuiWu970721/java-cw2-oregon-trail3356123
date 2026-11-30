import edu.soe104.oregon.api.*;

public final class CrewDuty {
    private final Member[] members;
    private final CattleDrive drive;
    private final Action.Type[] roster = new Action.Type[3];
    private final int[] dutyOrder = {0, 1, 2};
    private int leadHunter;
    private int dayPosted = -1;

    public CrewDuty(Member[] members, CattleDrive drive) {
        this.members = members;
        this.drive = drive;
    }

    public int checkHealth(int turn) {
        int finch = members[0].getHealth();
        int reed = members[1].getHealth();
        int faye = members[2].getHealth();
        leadHunter = finch == reed ? turn % 2 : (finch > reed ? 0 : 1);
        int lower = finch < reed ? finch : reed;
        return lower < faye ? lower : faye;
    }

    public Action.Type answer(Situation snapshot, int station) {
        if (dayPosted != snapshot.getTurn()) {
            setDuties(snapshot);
            dayPosted = snapshot.getTurn();
        }
        return roster[station];
    }

    private void setDuties(Situation snapshot) {
        int gap = snapshot.getTotalDistance() - snapshot.getDistanceSoFar();
        int rounds = snapshot.getAmmoLevel();
        int pantry = snapshot.getFoodLevel();
        boolean cover = drive.coverNeeded();
        if (gap > 0 && gap < 160 && rounds >= 4 && drive.lowestHealth() < 100 && !cover) {
            nurseCrew(pantry, rounds);
            return;
        }

        dutyOrder[0] = leadHunter;
        dutyOrder[1] = 1 - leadHunter;
        dutyOrder[2] = 2;
        boolean near = gap < CattleDrive.HOME_RANGE;
        int target = near ? 33 : 3;
        int meal = drive.leanDays() >= 2 || near ? 9 : 3;
        int days = (gap + 25) / 22;
        boolean spareAmmo = rounds > 3 * days + 14 && gap < 280;

        for (int position = 0; position < dutyOrder.length; position++) {
            int station = dutyOrder[position];
            if (!members[station].isAlive()) {
                continue;
            }
            int health = members[station].getHealth();
            boolean guard = station == 2 && cover && gap > 0;
            boolean needMeat = pantry < meal && (position == 0 || pantry < 8 || drive.leanDays() > 1 || near);
            boolean regular = position == 0 && pantry < target && (health >= 99 || pantry < 7);
            boolean canStock = spareAmmo && pantry < target && health >= 99;
            if (gap > 0 && !guard && rounds >= 2 && (needMeat || regular || canStock) && (station < 2 || pantry < 3)) {
                roster[station] = Action.Type.HUNT;
                rounds -= 2;
                pantry += station == 2 ? 4 : 6;
            } else if (guard) {
                roster[station] = Action.Type.DEFEND;
            } else if (near && health < 97 && pantry >= 13) {
                roster[station] = Action.Type.HEAL;
                pantry -= 3;
            } else {
                // No shared food, medical or guard duty; the member handles personal travel.
                roster[station] = null;
            }
        }
    }

    private void nurseCrew(int pantry, int rounds) {
        // Put a healthier mechanic on the hunt if that gives a wounded hunter the day off.
        int strong = leadHunter;
        int weak = 1 - strong;
        int mechanicHealth = members[2].getHealth();
        if (mechanicHealth > members[strong].getHealth() + 2) {
            dutyOrder[0] = 2;
            dutyOrder[1] = strong;
            dutyOrder[2] = weak;
        } else {
            dutyOrder[0] = strong;
            dutyOrder[1] = mechanicHealth > members[weak].getHealth() ? 2 : weak;
            dutyOrder[2] = dutyOrder[1] == 2 ? weak : 2;
        }
        for (int station : dutyOrder) {
            if (!members[station].isAlive()) {
                continue;
            }
            if (pantry < 9 && rounds >= 2) {
                roster[station] = Action.Type.HUNT;
                rounds -= 2;
                pantry += station == 2 ? 4 : 6;
            } else {
                roster[station] = members[station].getHealth() < 100 ? Action.Type.REST : Action.Type.SCOUT;
            }
        }
    }
}
