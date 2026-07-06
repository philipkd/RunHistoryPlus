package runhistoryplus.ui;

import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.helpers.PotionHelper;
import com.megacrit.cardcrawl.helpers.RelicLibrary;
import com.megacrit.cardcrawl.screens.runHistory.RunPathElement;
import runhistoryplus.patches.ShopContentsRunHistoryPatch;
import runhistoryplus.savables.ShopContentsLog;

import java.util.List;

public class ShopContentsTooltip {
    private static final String[] TOOLTIP_TEXT = CardCrawlGame.languagePack.getUIString("RunHistoryPathNodes").TEXT;
    private static final String TEXT_SKIP_HEADER = TOOLTIP_TEXT[19];
    private static final String TEXT_OBTAIN_TYPE_CARD = TOOLTIP_TEXT[22];
    private static final String TEXT_OBTAIN_TYPE_RELIC = TOOLTIP_TEXT[23];
    private static final String TEXT_OBTAIN_TYPE_POTION = TOOLTIP_TEXT[24];

    public static void build(RunPathElement element, StringBuilder sb) {
        ShopContentsLog shopContents = ShopContentsRunHistoryPatch.ShopContentsField.shopContents.get(element);
        if (shopContents != null && (!shopContents.cards.isEmpty() || !shopContents.relics.isEmpty() || !shopContents.potions.isEmpty())) {
            if (sb.length() > 0) {
                sb.append(" NL ");
            }
            sb.append(TEXT_SKIP_HEADER);
            for (int i = 0; i < shopContents.relics.size(); i++) {
                String name = RelicLibrary.getRelic(shopContents.relics.get(i)).name;
                appendItem(sb, TEXT_OBTAIN_TYPE_RELIC, name, shopContents.relic_prices, i, shopContents.gold_on_entry);
            }
            for (int i = 0; i < shopContents.cards.size(); i++) {
                String name = CardLibrary.getCardNameFromMetricID(shopContents.cards.get(i));
                appendItem(sb, TEXT_OBTAIN_TYPE_CARD, name, shopContents.card_prices, i, shopContents.gold_on_entry);
            }
            for (int i = 0; i < shopContents.potions.size(); i++) {
                String name = PotionHelper.getPotion(shopContents.potions.get(i)).name;
                appendItem(sb, TEXT_OBTAIN_TYPE_POTION, name, shopContents.potion_prices, i, shopContents.gold_on_entry);
            }
        }
    }

    private static void appendItem(StringBuilder sb, String typePrefix, String name, List<Integer> prices, int i, Integer goldOnEntry) {
        Integer price = prices != null && i < prices.size() ? prices.get(i) : null;
        sb.append(" NL ").append(" TAB ").append(typePrefix).append(name);
        if (price != null) {
            boolean unaffordable = goldOnEntry != null && price > goldOnEntry;
            sb.append(" - ");
            if (!unaffordable) {
                sb.append("#y");
            }
            sb.append(price);
        }
    }
}
