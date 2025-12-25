package backpackhero.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Hero;

public class HealerView {
    /** Gold cost per heal. */
    private static final int HEAL_COST = 5;
    /** HP restored per heal. */
    private static final int HEAL_AMOUNT = 10;
    /** Gold cost to remove a curse. */
    private static final int CURSE_COST = 15;

    /**
     * Runs the healer room interaction loop.
     *
     * @param context Zen5 application context
     * @param hero    the hero
     * @return Result indicating navigation intent
     */
    public static Result healerLoop(ApplicationContext context, Hero hero) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(hero, "hero");
        var screenInfo = context.getScreenInfo();
        int width = screenInfo.width();
        int height = screenInfo.height();

        while (true) {
            renderHealer(context, hero, width, height);
            Result res = handleInput(context, hero, width, height);
            if (res != null) {
                return res;
            }
        }
    }

    private static Rectangle2D.Float getHealButton(int width, int height) {
        return new Rectangle2D.Float(width / 2f - 100, height / 2f + 30, 200, 40);
    }

    private static Rectangle2D.Float getCurseButton(int width, int height) {
        return new Rectangle2D.Float(width / 2f - 100, height / 2f + 80, 200, 40);
    }

    private static Rectangle2D.Float getLeaveButton(int width, int height) {
        return new Rectangle2D.Float(width / 2f - 50, height / 2f + 130, 100, 40);
    }

    private static Result handleInput(ApplicationContext context, Hero hero, int width, int height) {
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
                }
                return null;
            }
            case PointerEvent pe -> {
                return handlePointer(context, hero, width, height, pe);
            }
            default -> {
                return null;
            }
        }
    }

    private static Result handlePointer(ApplicationContext context, Hero hero, int width, int height, PointerEvent pe) {
        if (pe.action() != PointerEvent.Action.POINTER_DOWN) {
            return null;
        }
        int x = pe.location().x();
        int y = pe.location().y();

        if (getLeaveButton(width, height).contains(x, y)) {
            return Result.CONTINUE;
        }
        if (getHealButton(width, height).contains(x, y)) {
            tryHeal(hero);
        }
        if (getCurseButton(width, height).contains(x, y)) {
            if (hero.backpack().getGoldAmount() >= CURSE_COST) {
                InventoryView.openCurseRemovalMode(context, hero, CURSE_COST);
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
            drawBackground(g, w, h);
            drawInfo(g, hero, w, h);
            drawHealOption(g, hero, w, h);
            drawCurseOption(g, hero, w, h);
            drawLeaveButton(g, w, h);
        });
    }

    private static void drawBackground(Graphics2D g, int w, int h) {
        var background = App.getBackgrounds().image(backpackhero.model.RoomType.HEALER.ordinal());
        ViewUtils.drawBackground(g, background, w, h);
    }

    private static void drawInfo(Graphics2D g, Hero hero, int w, int h) {
        g.setColor(Color.WHITE);
        ViewUtils.drawCenteredString(g, "THE HEALER", w / 2, h / 3);
        ViewUtils.drawCenteredString(g, "Your HP: " + hero.hp() + "/" + Hero.MAX_HP,
                w / 2, h / 2 - 20);
        ViewUtils.drawCenteredString(g, "Your Gold: " + hero.backpack().getGoldAmount(),
                w / 2, h / 2);
    }

    private static void drawLeaveButton(Graphics2D g, int w, int h) {
        var leaveBtn = getLeaveButton(w, h);
        g.setColor(Color.LIGHT_GRAY);
        g.fill(leaveBtn);
        g.setColor(Color.BLACK);
        g.draw(leaveBtn);
        ViewUtils.drawCenteredString(g, "Leave",
                (int) leaveBtn.getCenterX(), (int) leaveBtn.getCenterY() + 5);
    }

    private static void drawHealOption(Graphics2D g, Hero hero, int w, int h) {
        var btn = getHealButton(w, h);

        Color fill;
        String text;

        if (hero.hp() >= Hero.MAX_HP) {
            fill = Color.GREEN.darker();
            text = "Fully Healed!";
        } else if (hero.backpack().getGoldAmount() >= HEAL_COST) {
            fill = Color.GREEN;
            text = "Heal " + HEAL_AMOUNT + " HP (" + HEAL_COST + " Gold)";
        } else {
            fill = Color.RED.darker();
            text = "Not enough gold (" + HEAL_COST + ")";
        }

        drawButton(g, btn, fill, text);
    }

    private static void drawCurseOption(Graphics2D g, Hero hero, int w, int h) {
        var btn = getCurseButton(w, h);

        Color fill;
        String text;

        if (hero.backpack().getGoldAmount() >= CURSE_COST) {
            fill = Color.MAGENTA;
            text = "Remove Curse (" + CURSE_COST + " Gold)";
        } else {
            fill = Color.RED.darker();
            text = "Not enough gold (" + CURSE_COST + ")";
        }

        drawButton(g, btn, fill, text);
    }

    private static void drawButton(Graphics2D g, Rectangle2D.Float btn, Color color, String text) {
        g.setColor(color);
        g.fill(btn);
        g.setColor(Color.BLACK);
        g.draw(btn);
        g.setColor(Color.WHITE);
        if (color == Color.GREEN) {
            g.setColor(Color.BLACK);
        }
        ViewUtils.drawCenteredString(g, text,
                (int) btn.getCenterX(), (int) btn.getCenterY() + 5);
    }
}
