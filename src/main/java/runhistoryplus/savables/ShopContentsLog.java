package runhistoryplus.savables;

import basemod.abstracts.CustomSavable;

import java.util.ArrayList;
import java.util.List;

public class ShopContentsLog implements CustomSavable<List<ShopContentsLog>> {
    public static final String SaveKey = "ShopContentsLog";
    public static List<ShopContentsLog> shopContentsLog;

    public int floor;
    public List<String> relics = new ArrayList<>();
    public List<String> cards = new ArrayList<>();
    public List<String> potions = new ArrayList<>();
    public List<Integer> relic_prices;
    public List<Integer> card_prices;
    public List<Integer> potion_prices;
    public List<String> purchased_items = new ArrayList<>();
    public List<Integer> purchased_prices = new ArrayList<>();
    public transient Integer gold_on_entry;

    public static ShopContentsLog forFloor(int floor) {
        for (ShopContentsLog log : shopContentsLog) {
            if (log.floor == floor) {
                return log;
            }
        }
        ShopContentsLog log = new ShopContentsLog();
        log.floor = floor;
        shopContentsLog.add(log);
        return log;
    }

    public static void recordPurchase(int floor, String id, int price) {
        if (shopContentsLog == null) {
            return;
        }
        ShopContentsLog log = forFloor(floor);
        log.purchased_items.add(id);
        log.purchased_prices.add(price);
    }

    @Override
    public List<ShopContentsLog> onSave() {
        return ShopContentsLog.shopContentsLog;
    }

    @Override
    public void onLoad(List<ShopContentsLog> shopContentsLogs) {
        ShopContentsLog.shopContentsLog = shopContentsLogs;
    }
}
