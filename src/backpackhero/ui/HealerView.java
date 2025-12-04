package backpackhero.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Hero;

public class HealerView {
    private static final Color BG_COLOR = new Color(50, 100, 50); // Dark green
    private static final int HEAL_COST = 5;
    private static final int HEAL_AMOUNT = 10;

    public static Result healerLoop(ApplicationContext context, Hero hero) {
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
        var event = context.pollOrWaitEvent(10);
        if (event == null)
            return null;

        if (event instanceof KeyboardEvent ke && ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
            if (ke.key() == KeyboardEvent.Key.Q)
                return Result.QUIT;
        }

        if (event instanceof PointerEvent pe && pe.action() == PointerEvent.Action.POINTER_DOWN) {
            int x = pe.location().x();
            int y = pe.location().y();

            if (getLeaveButton(width, height).contains(x, y)) {
                return Result.CONTINUE;
            }

            if (getHealButton(width, height).contains(x, y)) {
                tryHeal(hero);
            }
        }
        return null;
    }

    private static void tryHeal(Hero hero) {
        if (hero.hp() < Hero.MAX_HP && hero.backpack().payGold(HEAL_COST)) {
            hero.heal(HEAL_AMOUNT);
        }
    }

    private static void renderHealer(ApplicationContext context, Hero hero, int w, int h) {
        context.renderFrame(g -> {
            g.setColor(BG_COLOR);
            g.fill(new Rectangle2D.Float(0, 0, w, h));

            g.setColor(Color.WHITE);
            drawCenteredString(g, "THE HEALER", w / 2, h / 3);
            drawCenteredString(g, "Your HP: " + hero.hp() + "/" + Hero.MAX_HP, w / 2, h / 2 - 20);
            drawCenteredString(g, "Your Gold: " + hero.backpack().getGoldAmount(), w / 2, h / 2);

            drawHealOption(g, hero, w, h);

            // Draw Leave Button
            var leaveBtn = getLeaveButton(w, h);
            g.setColor(Color.LIGHT_GRAY);
            g.fill(leaveBtn);
            g.setColor(Color.BLACK);
            g.draw(leaveBtn);
            drawCenteredString(g, "Leave", (int) leaveBtn.getCenterX(), (int) leaveBtn.getCenterY() + 5);
        });
    }

    private static void drawHealOption(Graphics2D g, Hero hero, int w, int h) {
        var btn = getHealButton(w, h);

        if (hero.hp() >= Hero.MAX_HP) {
            g.setColor(Color.GREEN.darker());
            g.fill(btn);
            g.setColor(Color.BLACK);
            g.draw(btn);
            g.setColor(Color.WHITE);
            drawCenteredString(g, "Fully Healed!", (int) btn.getCenterX(), (int) btn.getCenterY() + 5);
        } else if (hero.backpack().getGoldAmount() >= HEAL_COST) {
            g.setColor(Color.GREEN);
            g.fill(btn);
            g.setColor(Color.BLACK);
            g.draw(btn);
            drawCenteredString(g, "Heal " + HEAL_AMOUNT + " HP (" + HEAL_COST + " Gold)", (int) btn.getCenterX(),
                    (int) btn.getCenterY() + 5);
        } else {
            g.setColor(Color.RED.darker());
            g.fill(btn);
            g.setColor(Color.BLACK);
            g.draw(btn);
            g.setColor(Color.WHITE);
            drawCenteredString(g, "Not enough gold (" + HEAL_COST + ")", (int) btn.getCenterX(),
                    (int) btn.getCenterY() + 5);
        }
    }

    private static void drawCenteredString(Graphics2D g, String text, int x, int y) {
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, x - width / 2, y);
    }
}
