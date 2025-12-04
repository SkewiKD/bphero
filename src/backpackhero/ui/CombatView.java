package backpackhero.ui;

import java.awt.Color;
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
        if (combat.hero().backpack() == null)
            return true;

        BackpackView bpView = createBackpackView(screenInfo.width(), screenInfo.height(), combat.hero());
        Rectangle2D.Float endTurnBtn = createEndTurnButton(screenInfo.width(), screenInfo.height());

        while (!combat.finished()) {
            renderCombat(context, combat, bpView, endTurnBtn, screenInfo.width(), screenInfo.height());
            if (!handleInput(context, combat, bpView, endTurnBtn)) {
                return false;
            }
        }
        return true;
    }

    private static BackpackView createBackpackView(int width, int height, Hero hero) {
        int bpHeight = (int) (Math.min(width, height) * 0.5);
        int bpWidth = BackpackView.initBackpackGraphics(0, 0, bpHeight, hero.backpack()).width();
        int bpX = (width - bpWidth) / 2;
        int bpY = height - bpHeight - 50;
        return BackpackView.initBackpackGraphics(bpX, bpY, bpHeight, hero.backpack());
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

    private static Rectangle2D.Float getAcceptButton(int width, int height) {
        int centerX = width / 2;
        return new Rectangle2D.Float(centerX - 150, 130, 140, 40);
    }

    private static Rectangle2D.Float getRefuseButton(int width, int height) {
        int centerX = width / 2;
        return new Rectangle2D.Float(centerX + 10, 130, 140, 40);
    }

    private static boolean handleCurseResolution(ApplicationContext context, Combat combat, BackpackView bpView,
            Curse curse) {
        var screen = context.getScreenInfo();
        var acceptBtn = getAcceptButton(screen.width(), screen.height());
        var refuseBtn = getRefuseButton(screen.width(), screen.height());

        while (true) {
            renderCurseChoice(context, combat.hero(), bpView);
            var event = context.pollOrWaitEvent(10);

            if (event instanceof KeyboardEvent ke && ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
                if (ke.key() == KeyboardEvent.Key.Q)
                    return false;
            }

            if (event instanceof PointerEvent pe && pe.action() == PointerEvent.Action.POINTER_DOWN) {
                int x = pe.location().x();
                int y = pe.location().y();

                if (acceptBtn.contains(x, y)) {
                    return handleCursePlacement(context, combat, bpView, curse);
                }
                if (refuseBtn.contains(x, y)) {
                    combat.hero().refuseCurse();
                    return true;
                }
            }
        }
    }

    private static void renderCurseChoice(ApplicationContext context, Hero hero, BackpackView bpView) {
        var screen = context.getScreenInfo();
        int centerX = screen.width() / 2;
        var acceptBtn = getAcceptButton(screen.width(), screen.height());
        var refuseBtn = getRefuseButton(screen.width(), screen.height());

        context.renderFrame(g -> {
            g.setColor(Color.RED);
            String title = "CURSE INCOMING!";
            int titleWidth = g.getFontMetrics().stringWidth(title);
            g.drawString(title, centerX - titleWidth / 2, 100);

            // Draw Accept Button
            g.setColor(Color.GREEN.darker());
            g.fill(acceptBtn);
            g.setColor(Color.BLACK);
            g.draw(acceptBtn);
            g.setColor(Color.WHITE);
            String msg1 = "Accept (Place)";
            int msg1Width = g.getFontMetrics().stringWidth(msg1);
            g.drawString(msg1, acceptBtn.x + (acceptBtn.width - msg1Width) / 2, acceptBtn.y + 25);

            // Draw Refuse Button
            g.setColor(Color.RED.darker());
            g.fill(refuseBtn);
            g.setColor(Color.BLACK);
            g.draw(refuseBtn);
            g.setColor(Color.WHITE);
            String msg2 = "Refuse (Damage)";
            int msg2Width = g.getFontMetrics().stringWidth(msg2);
            g.drawString(msg2, refuseBtn.x + (refuseBtn.width - msg2Width) / 2, refuseBtn.y + 25);

            bpView.draw(g, hero.backpack());
        });
    }

    private static boolean handleCursePlacement(ApplicationContext context, Combat combat, BackpackView bpView,
            Curse curse) {
        while (true) {
            renderCursePlacement(context, combat.hero(), bpView);
            var event = context.pollOrWaitEvent(10);
            if (event instanceof KeyboardEvent ke && ke.key() == KeyboardEvent.Key.Q)
                return false;

            if (event instanceof PointerEvent pe && pe.action() == PointerEvent.Action.POINTER_DOWN) {
                if (tryPlaceCurse(combat.hero(), bpView, pe, curse)) {
                    return true;
                }
            }
        }
    }

    private static void renderCursePlacement(ApplicationContext context, Hero hero, BackpackView bpView) {
        var screen = context.getScreenInfo();
        int centerX = screen.width() / 2;
        context.renderFrame(g -> {
            g.setColor(Color.WHITE);
            String msg = "Click to place the Curse!";
            int msgWidth = g.getFontMetrics().stringWidth(msg);
            g.drawString(msg, centerX - msgWidth / 2, 50);
            bpView.draw(g, hero.backpack());
        });
    }

    private static boolean tryPlaceCurse(Hero hero, BackpackView bpView, PointerEvent pe, Curse curse) {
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
        return false;
    }
}