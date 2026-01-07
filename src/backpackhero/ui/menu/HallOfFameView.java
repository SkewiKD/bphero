package backpackhero.ui.menu;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.HallOfFame;
import backpackhero.ui.App;
import backpackhero.ui.BackgroundType;
import backpackhero.ui.Result;
import backpackhero.ui.ViewUtils;

/**
 * Hall of Fame display screen.
 * Shows the top scores achieved in the game.
 */
public final class HallOfFameView {

    private static final Color GOLD = new Color(255, 215, 0);

    /**
     * Displays the Hall of Fame screen.
     *
     * @param context Zen5 application context
     * @return Result.CONTINUE to return to menu
     */
    public static Result show(ApplicationContext context) {
        Objects.requireNonNull(context, "context");
        var screenInfo = context.getScreenInfo();
        int w = screenInfo.width();
        int h = screenInfo.height();

        var hallOfFame = HallOfFame.load();

        while (true) {
            render(context, hallOfFame, w, h);
            var result = handleInput(context, w, h);
            if (result != null) {
                return result;
            }
        }
    }

    private static Rectangle2D.Float getBackButton(int w, int h) {
        return new Rectangle2D.Float(w / 2 - 100, h - 100, 200, 50);
    }

    private static Result handleInput(ApplicationContext context, int w, int h) {
        var event = context.pollOrWaitEvent(10);

        switch (event) {
            case null -> {
                return null;
            }
            case KeyboardEvent ke -> {
                if (ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
                    if (ke.key() == KeyboardEvent.Key.ESCAPE ||
                            ke.key() == KeyboardEvent.Key.SPACE ||
                            ke.key() == KeyboardEvent.Key.Q) {
                        return Result.CONTINUE;
                    }
                }
                return null;
            }
            case PointerEvent pe -> {
                if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
                    int x = pe.location().x();
                    int y = pe.location().y();
                    if (getBackButton(w, h).contains(x, y)) {
                        return Result.CONTINUE;
                    }
                }
                return null;
            }
            default -> {
                return null;
            }
        }
    }

    private static void render(ApplicationContext context, HallOfFame hallOfFame, int w, int h) {
        context.renderFrame(g -> {
            ViewUtils.drawBackground(g, App.getBackgrounds().image(BackgroundType.MAIN_MENU), w, h);
            drawTitle(g, w);
            drawScores(g, hallOfFame, w, h);
            drawBackButton(g, w, h);
        });
    }

    private static void drawTitle(Graphics2D g, int w) {
        g.setFont(new Font("Arial", Font.BOLD, 48));
        g.setColor(GOLD);
        ViewUtils.drawCenteredString(g, "HALL OF FAME", w / 2, 80);
    }

    private static void drawScores(Graphics2D g, HallOfFame hallOfFame, int w, int h) {
        var entries = hallOfFame.top(3);

        int startY = 150;
        int lineHeight = 45;

        g.setFont(new Font("Arial", Font.BOLD, 28));

        if (entries.isEmpty()) {
            g.setColor(Color.GRAY);
            ViewUtils.drawCenteredString(g, "No scores yet!", w / 2, h / 2);
            return;
        }

        for (int i = 0; i < entries.size(); i++) {
            var entry = entries.get(i);
            int y = startY + i * lineHeight;

            // Rank color (gold, silver, bronze for top 3)
            if (i == 0) {
                g.setColor(GOLD);
            } else if (i == 1) {
                g.setColor(new Color(192, 192, 192)); // Silver
            } else if (i == 2) {
                g.setColor(new Color(205, 127, 50)); // Bronze
            } else {
                g.setColor(Color.WHITE);
            }

            String text = (i + 1) + " - " + entry.score() + " pts";
            ViewUtils.drawCenteredString(g, text, w / 2, y);
        }
    }

    private static void drawBackButton(Graphics2D g, int w, int h) {
        ViewUtils.drawButton(g, getBackButton(w, h), new Color(60, 60, 80), "Back");
    }
}
