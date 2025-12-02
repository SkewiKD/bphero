package backpackhero.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.enemy.Enemy;
import backpackhero.model.item.Equipment;
import backpackhero.model.item.Curse;

public class CombatView {
    private static final Color BG_COLOR = Color.GRAY;
    private static final Color TEXT_COLOR = Color.BLACK;
    private static final Color BUTTON_COLOR = Color.LIGHT_GRAY;

    public static boolean combatLoop(ApplicationContext context, Combat combat) {
        var screenInfo = context.getScreenInfo();
        int width = screenInfo.width();
        int height = screenInfo.height();

        if (combat.hero().backpack() == null)
            return true;

        // Calculate backpack size and position
        // We want it to be roughly 50% of the screen height
        int bpHeight = (int) (Math.min(width, height) * 0.5);

        // Create a temporary view to get the width
        var tempView = BackpackView.initBackpackGraphics(0, 0, bpHeight, combat.hero().backpack());
        int bpWidth = tempView.width();

        // Center horizontally, place at bottom with some padding
        int bpX = (width - bpWidth) / 2;
        int bpY = height - bpHeight - 50;

        BackpackView bpView = BackpackView.initBackpackGraphics(bpX, bpY, bpHeight, combat.hero().backpack());

        Rectangle2D.Float endTurnBtn = createEndTurnButton(width, height);

        while (!combat.finished()) {
            renderCombat(context, combat, bpView, endTurnBtn, width, height);
            if (!handleInput(context, combat, bpView, endTurnBtn)) {
                return false;
            }
        }
        return true;
    }

    private static Rectangle2D.Float createEndTurnButton(int width, int height) {
        return new Rectangle2D.Float(width - 150, height - 50, 100, 30);
    }

    private static void renderCombat(ApplicationContext context, Combat combat, BackpackView bpView,
            Rectangle2D.Float btn, int w, int h) {
        context.renderFrame(g -> {
            g.setColor(BG_COLOR);
            g.fill(new Rectangle2D.Float(0, 0, w, h));

            drawHUD(g, combat, w, h);
            bpView.draw(g, combat.hero().backpack());
            drawButton(g, btn);
        });
    }

    private static void drawButton(Graphics2D g, Rectangle2D.Float btn) {
        g.setColor(BUTTON_COLOR);
        g.fill(btn);
        g.setColor(Color.BLACK);
        g.draw(btn);
        g.drawString("End Turn", btn.x + 10, btn.y + 20);
    }

    private static boolean handleInput(ApplicationContext context, Combat combat, BackpackView bpView,
            Rectangle2D.Float btn) {
        var event = context.pollOrWaitEvent(10);
        if (event == null)
            return true;

        if (event instanceof KeyboardEvent ke) {
            if (ke.action() == KeyboardEvent.Action.KEY_PRESSED && ke.key() == KeyboardEvent.Key.Q) {
                return false;
            }
        }
        if (event instanceof PointerEvent pe && pe.action() == PointerEvent.Action.POINTER_DOWN) {
            return handlePointer(context, combat, bpView, btn, pe);
        }
        return true;
    }

    private static boolean handlePointer(ApplicationContext context, Combat combat, BackpackView bpView,
            Rectangle2D.Float btn, PointerEvent pe) {
        int x = pe.location().x();
        int y = pe.location().y();

        if (btn.contains(x, y)) {
            var curse = combat.endHeroTurnAndPlayEnemy();
            if (curse != null) {
                return handleCurseResolution(context, combat, bpView, curse);
            }
            return true;
        }
        handleBackpackClick(combat, bpView, x, y);
        return true;
    }

    private static void handleBackpackClick(Combat combat, BackpackView bpView, int x, int y) {
        try {
            // Use bpView's origin and dimensions for bounds check
            int bpX = bpView.xOrigin();
            int bpY = bpView.yOrigin();

            if (x >= bpX && x < bpX + bpView.width() && y >= bpY && y < bpY + bpView.height()) {
                int col = bpView.columnFromX(x);
                int row = bpView.rowFromY(y);
                Equipment eq = combat.hero().backpack().equipmentAt(row, col);
                if (eq != null) {
                    eq.item().use(combat, combat.hero());
                }
            }
        } catch (IllegalArgumentException e) {
            // Ignore
        }
    }

    private static void drawHUD(Graphics2D g, Combat combat, int w, int h) {
        g.setColor(TEXT_COLOR);

        // Calculate positions for stats
        // Hero on the left (25% width), Enemy on the right (75% width)
        int heroX = (int) (w * 0.25) - 50;
        int enemyX = (int) (w * 0.75) - 50;
        int startY = 50;

        drawHeroStats(g, combat.hero(), heroX, startY);
        drawEnemyStats(g, combat.enemy(), enemyX, startY);
    }

    private static void drawHeroStats(Graphics2D g, Hero hero, int x, int y) {
        g.drawString("Hero Stats:", x, y);
        y += 20;
        g.drawString("HP: " + hero.hp() + "/" + Hero.MAX_HP, x, y);
        y += 20;
        g.drawString("Mana: " + hero.mana() + "/" + hero.maxMana(), x, y);
        y += 20;
        g.drawString("Energy: " + hero.energy() + "/3", x, y);
        y += 20;
        g.drawString("Block: " + hero.protection(), x, y);
        y += 20;
        g.drawString("XP: " + hero.experience() + "/" + (hero.level() * 10), x, y);
    }

    private static void drawEnemyStats(Graphics2D g, Enemy enemy, int x, int y) {
        g.drawString("Enemy: " + enemy.getName(), x, y);
        y += 20;
        g.drawString("HP: " + enemy.hp() + "/" + enemy.maxHp(), x, y);
        y += 20;
        g.drawString("Block: " + enemy.protection(), x, y);
        drawTelegraph(g, enemy, x, y + 40);
    }

    private static void drawTelegraph(Graphics2D g, Enemy enemy, int x, int y) {
        g.setColor(Color.BLACK);
        g.drawString("Next Action:", x, y);
        y += 20;
        if (enemy.getPlannedAction() != null) {
            String intent = switch (enemy.getPlannedAction()) {
                case ATTACK -> "Attack " + enemy.getAttackDamage();
                case DEFEND -> "Defend " + enemy.getDefendBlock();
                case CURSE -> "Curse";
            };
            g.drawString(intent, x, y);
        } else {
            g.drawString("???", x, y);
        }
    }

    private static boolean handleCurseResolution(ApplicationContext context, Combat combat, BackpackView bpView,
            Curse curse) {
        Hero hero = combat.hero();
        var screen = context.getScreenInfo();
        int centerX = screen.width() / 2;

        while (true) {
            // Render choice
            context.renderFrame(g -> {

                g.setColor(Color.RED);
                // Top center position
                String title = "CURSE INCOMING!";
                int titleWidth = g.getFontMetrics().stringWidth(title);
                g.drawString(title, centerX - titleWidth / 2, 100);

                g.setColor(Color.WHITE);
                String msg1 = "Press [A] to Accept (Place in Bag)";
                String msg2 = "Press [R] to Refuse (Take Damage)";
                int msg1Width = g.getFontMetrics().stringWidth(msg1);
                int msg2Width = g.getFontMetrics().stringWidth(msg2);

                g.drawString(msg1, centerX - msg1Width / 2, 130);
                g.drawString(msg2, centerX - msg2Width / 2, 150);

                bpView.draw(g, hero.backpack());
            });

            var event = context.pollOrWaitEvent(10);
            if (event instanceof KeyboardEvent ke && ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
                if (ke.key() == KeyboardEvent.Key.Q)
                    return false;

                if (ke.key() == KeyboardEvent.Key.R) {
                    hero.refuseCurse();
                    return true;
                }

                if (ke.key() == KeyboardEvent.Key.A) {
                    return handleCursePlacement(context, combat, bpView, curse);
                }
            }
        }
    }

    private static boolean handleCursePlacement(ApplicationContext context, Combat combat, BackpackView bpView,
            Curse curse) {
        Hero hero = combat.hero();
        var screen = context.getScreenInfo();
        int centerX = screen.width() / 2;

        while (true) {
            context.renderFrame(g -> {

                g.setColor(Color.WHITE);
                String msg = "Click to place the Curse!";
                int msgWidth = g.getFontMetrics().stringWidth(msg);
                g.drawString(msg, centerX - msgWidth / 2, 50);

                bpView.draw(g, hero.backpack());
            });

            var event = context.pollOrWaitEvent(10);
            if (event instanceof KeyboardEvent ke && ke.key() == KeyboardEvent.Key.Q)
                return false;

            if (event instanceof PointerEvent pe && pe.action() == PointerEvent.Action.POINTER_DOWN) {
                try {
                    int row = bpView.rowFromY(pe.location().y());
                    int col = bpView.columnFromX(pe.location().x());

                    if (hero.backpack().insertCurse(curse, row, col)) {
                        hero.backpack().applyPassivesTo(hero);
                        return true;
                    }
                } catch (IllegalArgumentException e) {
                    // ignore
                }
            }
        }
    }
}