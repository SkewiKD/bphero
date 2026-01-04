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
import backpackhero.ui.Result;
import backpackhero.ui.ViewUtils;

/**
 * Main menu screen displayed at game start.
 * Shows title and Start/Quit buttons.
 */
public final class MainMenuView {

    /**
     * Displays the main menu and waits for user input.
     *
     * @param context Zen5 application context
     * @return Result.CONTINUE to start game, Result.QUIT to exit
     */
    public static Result show(ApplicationContext context) {
        Objects.requireNonNull(context, "context");
        var screenInfo = context.getScreenInfo();
        int w = screenInfo.width();
        int h = screenInfo.height();

        while (true) {
            render(context, w, h);
            var result = handleInput(context, w, h);
            if (result != null) {
                return result;
            }
        }
    }

    private static Rectangle2D.Float getStartButton(int w, int h) {
        return new Rectangle2D.Float(w / 2f - 100, h / 2f, 200, 50);
    }

    private static Rectangle2D.Float getQuitButton(int w, int h) {
        return new Rectangle2D.Float(w / 2f - 100, h / 2f + 70, 200, 50);
    }

    private static Result handleInput(ApplicationContext context, int w, int h) {
        var event = context.pollOrWaitEvent(10);

        switch (event) {
            case null -> {
                return null;
            }
            case KeyboardEvent ke -> {
                if (ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
                    if (ke.key() == KeyboardEvent.Key.Q) {
                        return Result.QUIT;
                    }
                    if (ke.key() == KeyboardEvent.Key.SPACE) {
                        return Result.CONTINUE;
                    }
                }
                return null;
            }
            case PointerEvent pe -> {
                if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
                    int x = pe.location().x();
                    int y = pe.location().y();

                    if (getStartButton(w, h).contains(x, y)) {
                        return Result.CONTINUE;
                    }
                    if (getQuitButton(w, h).contains(x, y)) {
                        return Result.QUIT;
                    }
                }
                return null;
            }
            default -> {
                return null;
            }
        }
    }

    private static void render(ApplicationContext context, int w, int h) {
        context.renderFrame(g -> {
            drawBackground(g, w, h);
            drawTitle(g, w, h);
            drawButtons(g, w, h);
        });
    }

    private static void drawBackground(Graphics2D g, int w, int h) {
        var background = App.getBackgrounds().image(5); // MAIN_MENU
        ViewUtils.drawBackground(g, background, w, h);
    }

    private static void drawTitle(Graphics2D g, int w, int h) {
        g.setFont(new Font("Arial", Font.BOLD, 48));
        g.setColor(Color.WHITE);
        ViewUtils.drawCenteredString(g, "BACKPACK HERO", w / 2, h / 4);
    }

    private static void drawButtons(Graphics2D g, int w, int h) {
        drawButton(g, getStartButton(w, h), new Color(60, 120, 60), "Start Game");
        drawButton(g, getQuitButton(w, h), new Color(120, 60, 60), "Quit");
    }

    private static void drawButton(Graphics2D g, Rectangle2D.Float btn, Color color, String text) {
        g.setColor(color);
        g.fill(btn);
        g.setColor(Color.WHITE);
        g.draw(btn);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        ViewUtils.drawCenteredString(g, text, (int) btn.getCenterX(), (int) btn.getCenterY() + 7);
    }
}
