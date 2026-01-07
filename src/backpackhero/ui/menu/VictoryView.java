package backpackhero.ui.menu;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.ui.App;
import backpackhero.ui.BackgroundType;
import backpackhero.ui.Result;
import backpackhero.ui.ViewUtils;

/**
 * Victory screen displayed when the player wins the game.
 * Shows victory message and Return to Menu/Quit buttons.
 */
public final class VictoryView {

    private static final Color GOLD = new Color(255, 215, 0);

    /**
     * Displays the victory screen and waits for user input.
     *
     * @param context Zen5 application context
     * @return Result.CONTINUE to return to menu, Result.QUIT to exit
     */
    public static Result show(ApplicationContext context, int score) {
        Objects.requireNonNull(context, "context");
        var screenInfo = context.getScreenInfo();
        int w = screenInfo.width();
        int h = screenInfo.height();

        while (true) {
            render(context, w, h, score);
            var result = handleInput(context, w, h);
            if (result != null) {
                return result;
            }
        }
    }

    private static Rectangle2D.Float getMenuButton(int w, int h) {
        return new Rectangle2D.Float(w / 2 - 100, h / 2 + 50, 200, 50);
    }

    private static Rectangle2D.Float getQuitButton(int w, int h) {
        return new Rectangle2D.Float(w / 2 - 100, h / 2 + 120, 200, 50);
    }

    private static Result handleInput(ApplicationContext context, int w, int h) {
        var event = context.pollOrWaitEvent(10);

        switch (event) {
            case null -> {
                return null;
            }
            case KeyboardEvent ke -> {
                if (ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
                    if (ke.key() == KeyboardEvent.Key.Q)
                        return Result.QUIT;
                    if (ke.key() == KeyboardEvent.Key.SPACE)
                        return Result.CONTINUE;
                }
                return null;
            }
            case PointerEvent pe -> {
                if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
                    int x = pe.location().x();
                    int y = pe.location().y();
                    if (getMenuButton(w, h).contains(x, y))
                        return Result.CONTINUE;
                    if (getQuitButton(w, h).contains(x, y))
                        return Result.QUIT;
                }
                return null;
            }
            default -> {
                return null;
            }
        }
    }

    private static void render(ApplicationContext context, int w, int h, int score) {
        context.renderFrame(g -> {
            ViewUtils.drawBackground(g, App.getBackgrounds().image(BackgroundType.VICTORY), w, h);
            drawTitle(g, w, h, score);
            drawButtons(g, w, h);
        });
    }

    private static void drawTitle(Graphics2D g, int w, int h, int score) {
        g.setFont(new Font("Arial", Font.BOLD, 64));
        g.setColor(GOLD);
        ViewUtils.drawCenteredString(g, "VICTORY!", w / 2, h / 3);

        g.setFont(new Font("Arial", Font.PLAIN, 24));
        g.setColor(Color.WHITE);
        ViewUtils.drawCenteredString(g, "You have conquered the dungeon!", w / 2, h / 3 + 50);

        g.setFont(new Font("Arial", Font.BOLD, 32));
        g.setColor(GOLD);
        ViewUtils.drawCenteredString(g, "Score: " + score, w / 2, h / 3 + 100);
    }

    private static void drawButtons(Graphics2D g, int w, int h) {
        ViewUtils.drawButton(g, getMenuButton(w, h), new Color(40, 80, 40), "Return to Menu");
        ViewUtils.drawButton(g, getQuitButton(w, h), new Color(30, 60, 30), "Quit");
    }
}
