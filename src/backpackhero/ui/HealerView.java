package backpackhero.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Hero;

public class HealerView {
    private static final Color BG_COLOR = new Color(50, 100, 50); // dark green
    private static final int HEAL_COST = 5;
    private static final int HEAL_AMOUNT = 10;

    public static Result healerLoop(ApplicationContext context, Hero hero) {
        // main loop for the healer interface
        var screenInfo = context.getScreenInfo();
        int width = screenInfo.width();
        int height = screenInfo.height();

        while (true) {
            renderHealer(context, hero, width, height);
            Result res = handleInput(context, hero, width, height);
            if (res != null)
                return res;
        }
    }

    private static Rectangle2D.Float getHealButton(int width, int height) {
        return new Rectangle2D.Float(width / 2 - 100, height / 2 + 30, 200, 40);
    }

    private static Rectangle2D.Float getLeaveButton(int width, int height) {
        return new Rectangle2D.Float(width / 2 - 50, height / 2 + 80, 100, 40);
    }

    private static Result handleInput(ApplicationContext context, Hero hero, int width, int height) {
        // handles user input (keyboard and pointer)
        var event = context.pollOrWaitEvent(10);
        if (event == null)
            return null;

        if (event instanceof KeyboardEvent ke) {
            if (ke.action() == KeyboardEvent.Action.KEY_PRESSED && ke.key() == KeyboardEvent.Key.Q)
                return Result.QUIT;
        }

        if (event instanceof PointerEvent pe) {
            return handlePointer(hero, width, height, pe);
        }
        return null;
    }

    private static Result handlePointer(Hero hero, int width, int height, PointerEvent pe) {
        // handles mouse clicks on buttons
        if (pe.action() != PointerEvent.Action.POINTER_DOWN)
            return null;
        int x = pe.location().x();
        int y = pe.location().y();

        if (getLeaveButton(width, height).contains(x, y)) {
            return Result.CONTINUE;
        }
        if (getHealButton(width, height).contains(x, y)) {
            tryHeal(hero);
        }
        return null;
    }

    private static void tryHeal(Hero hero) {
        // attempts to heal the hero if they have enough gold and aren't full hp
        if (hero.hp() < Hero.MAX_HP && hero.backpack().payGold(HEAL_COST)) {
            hero.heal(HEAL_AMOUNT);
        }
    }

    private static void renderHealer(ApplicationContext context, Hero hero, int w, int h) {
        context.renderFrame(g -> {
            drawBackground(g, w, h);
            drawInfo(g, hero, w, h);
            drawHealOption(g, hero, w, h);
            drawLeaveButton(g, w, h);
        });
    }

    private static void drawBackground(Graphics2D g, int w, int h) {
        g.setColor(BG_COLOR);
        g.fill(new Rectangle2D.Float(0, 0, w, h));
    }

    private static void drawInfo(Graphics2D g, Hero hero, int w, int h) {
        g.setColor(Color.WHITE);
        drawCenteredString(g, "THE HEALER", w / 2, h / 3);
        drawCenteredString(g, "Your HP: " + hero.hp() + "/" + Hero.MAX_HP, w / 2, h / 2 - 20);
        drawCenteredString(g, "Your Gold: " + hero.backpack().getGoldAmount(), w / 2, h / 2);
    }

    private static void drawLeaveButton(Graphics2D g, int w, int h) {
        var leaveBtn = getLeaveButton(w, h);
        g.setColor(Color.LIGHT_GRAY);
        g.fill(leaveBtn);
        g.setColor(Color.BLACK);
        g.draw(leaveBtn);
        drawCenteredString(g, "Leave", (int) leaveBtn.getCenterX(), (int) leaveBtn.getCenterY() + 5);
    }

    private static void drawHealOption(Graphics2D g, Hero hero, int w, int h) {
        var btn = getHealButton(w, h);
        if (hero.hp() >= Hero.MAX_HP) {
            drawButton(g, btn, Color.GREEN.darker(), "Fully Healed!");
        } else if (hero.backpack().getGoldAmount() >= HEAL_COST) {
            drawButton(g, btn, Color.GREEN, "Heal " + HEAL_AMOUNT + " HP (" + HEAL_COST + " Gold)");
        } else {
            drawButton(g, btn, Color.RED.darker(), "Not enough gold (" + HEAL_COST + ")");
        }
    }

    private static void drawButton(Graphics2D g, Rectangle2D.Float btn, Color color, String text) {
        g.setColor(color);
        g.fill(btn);
        g.setColor(Color.BLACK);
        g.draw(btn);
        g.setColor(Color.WHITE);
        if (color == Color.GREEN)
            g.setColor(Color.BLACK);
        drawCenteredString(g, text, (int) btn.getCenterX(), (int) btn.getCenterY() + 5);
    }

    private static void drawCenteredString(Graphics2D g, String text, int x, int y) {
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, x - width / 2, y);
    }
}
