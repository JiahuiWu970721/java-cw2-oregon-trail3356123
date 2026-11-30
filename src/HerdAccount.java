import edu.soe104.oregon.api.*;

public final class HerdAccount {
    private int cash;
    private int rounds;
    private int grain;
    private int cattle;
    private int miles;
    private int openBids;

    public void inspect(Inventory wagon, int miles) {
        this.miles = miles;
        cash = wagon.amountOf(ResourceType.MONEY);
        rounds = wagon.amountOf(ResourceType.AMMO);
        grain = wagon.amountOf(ResourceType.FOOD);
        int newHerd = wagon.amountOf(ResourceType.OXEN);
        if (newHerd > cattle) {
            openBids = 0;
        }
        cattle = newHerd;
    }

    public int grain() {
        return grain;
    }

    public int cattle() {
        return cattle;
    }

    public int cash() {
        return cash;
    }

    public int milesToTown() {
        return miles;
    }

    public Resolution bid(Event market) {
        // The market allows only one transaction. Sell surplus cattle early enough
        // to spend the proceeds at a later stop if hunting supplies are running low.
        int daysToTown = (miles + 17) / 18;
        int shortfall = 3 * daysToTown + 16 - rounds - grain / 4;
        if (daysToTown > 3 && shortfall > 0) {
            int cartridgePrice = market.buyPrice(ResourceType.AMMO);
            if (cash >= 12 * cartridgePrice && (rounds < 75 || cattle >= 12)) {
                return Resolution.buy(ResourceType.AMMO, 50);
            }
            if (miles > 240 && cash < 12 * cartridgePrice && cattle > 8) {
                int salePrice = market.sellPrice(ResourceType.OXEN);
                if (salePrice > 0) {
                    int order = shortfall < 50 ? shortfall : 50;
                    int head = (order * cartridgePrice + salePrice - 1) / salePrice;
                    return Resolution.sell(ResourceType.OXEN, head < cattle - 4 ? head : cattle - 4);
                }
            }
        }
        if (cash < 1) {
            return Resolution.decline();
        }
        int missingCattle = 19 - cattle;
        if (missingCattle <= 0) {
            return Resolution.buy(ResourceType.AMMO, 50);
        }
        int askingPrice = market.buyPrice(ResourceType.OXEN);
        // One cartridge produces about three food at the conservative hunting yield.
        if (3 * rounds + grain < miles * 53 / 100 && miles > 150) {
            if (askingPrice <= 56 || rounds <= 16) {
                return Resolution.buy(ResourceType.AMMO, 50);
            }
            return Resolution.haggleBuy(ResourceType.AMMO, 50);
        }
        if (cash < askingPrice * 7 / 10) {
            return Resolution.buy(ResourceType.AMMO, 50);
        }
        // Near town there may be no second chance to turn cash into freight.
        if (askingPrice <= 56 || miles <= 360 || (openBids >= 2 && miles <= 1200)) {
            return Resolution.buy(ResourceType.OXEN, missingCattle);
        }
        openBids++;
        return Resolution.haggleBuy(ResourceType.OXEN, missingCattle);
    }
}
