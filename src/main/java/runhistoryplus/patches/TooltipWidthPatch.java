package runhistoryplus.patches;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.TipHelper;
import com.megacrit.cardcrawl.screens.runHistory.RunPathElement;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.FieldAccess;
import javassist.expr.MethodCall;

// Widens the floor tooltip on the run history path, which vanilla renders through
// TipHelper's fixed-width generic tip (BOX_W = 320, BODY_TEXT_WIDTH = 280).
public class TooltipWidthPatch {
    private static final float EXTRA_WIDTH = 64.0F;
    private static final float VANILLA_BOX_W = 320.0F;
    private static boolean widenTip;

    public static void queueWideTip() {
        widenTip = true;
    }

    public static float adjustWidth(float width) {
        return widenTip ? width + EXTRA_WIDTH * Settings.scale : width;
    }

    // Vanilla does not clamp the generic tip position; with the extra width the
    // rightmost floors would render offscreen without this.
    public static float clampTipX(float x) {
        float boxW = (VANILLA_BOX_W + EXTRA_WIDTH) * Settings.scale;
        return Math.min(x, Settings.WIDTH - boxW - 20.0F * Settings.scale);
    }

    @SpirePatch(clz = RunPathElement.class, method = "update")
    public static class FlagRunHistoryTooltip {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override
                public void edit(MethodCall m) throws CannotCompileException {
                    if (m.getClassName().equals(TipHelper.class.getName()) && m.getMethodName().equals("renderGenericTip")) {
                        m.replace("{ runhistoryplus.patches.TooltipWidthPatch.queueWideTip();" +
                                "$1 = runhistoryplus.patches.TooltipWidthPatch.clampTipX($1);" +
                                "$proceed($$); }");
                    }
                }
            };
        }
    }

    @SpirePatch(clz = TipHelper.class, method = "render")
    public static class WidenQueuedTip {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return widthAdjustingEditor();
        }

        @SpirePostfixPatch
        public static void clearFlag(SpriteBatch sb) {
            widenTip = false;
        }
    }

    @SpirePatch(clz = TipHelper.class, method = "renderTipBox")
    public static class WidenTipBox {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return widthAdjustingEditor();
        }
    }

    private static ExprEditor widthAdjustingEditor() {
        return new ExprEditor() {
            @Override
            public void edit(FieldAccess f) throws CannotCompileException {
                if (f.isReader() && f.getClassName().equals(TipHelper.class.getName())
                        && (f.getFieldName().equals("BOX_W") || f.getFieldName().equals("BODY_TEXT_WIDTH"))) {
                    f.replace("$_ = runhistoryplus.patches.TooltipWidthPatch.adjustWidth($proceed());");
                }
            }
        };
    }
}
