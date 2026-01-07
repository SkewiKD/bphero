package backpackhero.ui;

import java.awt.Color;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Hero;
import backpackhero.ui.inventory.BackpackView;

public class LevelUpScreen {

    public static Result run(ApplicationContext context, Hero hero) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(hero, "hero");
        var screenInfo = context.getScreenInfo();
        var bpView = ViewUtils.createCenteredBackpackView(
                screenInfo.width(), screenInfo.height(), hero.backpack(), 0.5, 50);

        while (hero.getExpansionPoints() > 0) {
            renderLevelUp(context, hero, bpView);
            if (!processLevelUpEvents(context, hero, bpView)) {
                return Result.QUIT;
            }
        }
        return Result.CONTINUE;
    }

    private static boolean processLevelUpEvents(ApplicationContext context, Hero hero, BackpackView bpView) {
        var event = context.pollOrWaitEvent(10);

        switch (event) {
            case null -> {
                return true;
            }
            case KeyboardEvent ke -> {
                if (ke.key() == KeyboardEvent.Key.Q) {
                    return false;
                }
                return true;
            }
            case PointerEvent pe -> {
                if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
                    handleLevelUpClick(pe, hero, bpView);
                }
                return true;
            }
            default -> {
                return true;
            }
        }
    }

    private static void renderLevelUp(ApplicationContext context, Hero hero, BackpackView bpView) {
        context.renderFrame(g -> {
            var screen = context.getScreenInfo();
            // Use enemy background for level-up screen
            var background = App.getBackgrounds().image(BackgroundType.ENEMY);
            ViewUtils.drawBackground(g, background, screen.width(), screen.height());

            g.setColor(Color.WHITE);
            var msg = "LEVEL UP! Choose " + hero.getExpansionPoints() + " cells to unlock.";
            var textX = (screen.width() / 2) - (msg.length() * 3);
            g.drawString(msg, textX, 100);

            bpView.draw(g, hero.backpack());
        });
    }

    private static void handleLevelUpClick(PointerEvent pe, Hero hero, BackpackView bpView) {
        try {
            var row = bpView.rowFromY(pe.location().y());
            var col = bpView.columnFromX(pe.location().x());
            tryActivateCell(hero, row, col);
        } catch (IllegalArgumentException e) {
            // ignore
        }
    }

    private static void tryActivateCell(Hero hero, int row, int col) {
        var bp = hero.backpack();
        if (bp.isActiveCell(row, col))
            return;

        if (bp.isAdjacentToActive(row, col)) {
            if (hero.spendExpansionPoint()) {
                bp.activateCell(row, col);
            }
        }
    }
}
