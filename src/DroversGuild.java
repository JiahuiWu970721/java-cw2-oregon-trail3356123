import edu.soe104.oregon.api.*;
import java.util.List;

public final class DroversGuild implements PartyFactory {
    private final CattleDrive drive = new CattleDrive();

    @Override
    public List<Member> createMembers() {
        Member finch = new StockHunter("Finch", drive, 0);
        Member reed = new StockHunter("Reed", drive, 1);
        Member faye = new WagonSmith(drive);
        drive.muster(new Member[] {finch, reed, faye});
        return List.of(finch, reed, faye);
    }

    @Override
    public List<Purchase> buySupplies() {
        return List.of(new Purchase(ResourceType.FOOD, 8), new Purchase(ResourceType.AMMO, 272),
                new Purchase(ResourceType.OXEN, 4));
    }

    @Override
    public PartyStrategy strategy() {
        return drive;
    }

    @Override
    public Resolver resolver() {
        return drive;
    }
}
