package runhistoryplus.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.screens.runHistory.RunHistoryScreen;
import com.megacrit.cardcrawl.screens.runHistory.TinyCard;
import com.megacrit.cardcrawl.screens.stats.RunData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public class DeckSortOrderRunHistoryPatch {
    @SpirePatch(clz = RunHistoryScreen.class, method = "reloadCards")
    public static class SortDeckByAcquisitionPatch {
        @SpirePostfixPatch
        public static void sortByAcquisition(RunHistoryScreen __instance, RunData runData, ArrayList<TinyCard> ___cards) {
            Map<String, Integer> acquisitionOrder = new HashMap<>();
            for (int i = 0; i < runData.master_deck.size(); i++) {
                String key = cardKey(__instance, runData, runData.master_deck.get(i));
                if (!acquisitionOrder.containsKey(key)) {
                    acquisitionOrder.put(key, i);
                }
            }
            ___cards.sort(Comparator.comparingInt(tc -> {
                Integer order = acquisitionOrder.get(tc.card.cardID + "*" + tc.card.timesUpgraded);
                return order != null ? order : Integer.MAX_VALUE;
            }));
        }

        // Must mirror the name parsing in RunHistoryScreen.cardForName so that entries in
        // runData.master_deck can be matched back to the cards it produced.
        private static String cardKey(RunHistoryScreen screen, RunData runData, String cardID) {
            String name = cardID;
            int upgrades = 0;
            if (name.endsWith("+")) {
                name = name.substring(0, name.length() - 1);
                upgrades = 1;
            }
            if (name.equals("Defend") || name.equals("Strike")) {
                name = name + screen.baseCardSuffixForCharacter(runData.character_chosen);
            }
            if (CardLibrary.getCard(name) == null && name.contains("+")) {
                String[] split = name.split("\\+", -1);
                try {
                    upgrades = Integer.parseInt(split[1]);
                    name = split[0];
                } catch (NumberFormatException ignored) {
                }
            }
            return name + "*" + upgrades;
        }
    }
}
