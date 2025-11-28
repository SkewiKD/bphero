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

public class CombatView {
    private static final Color BG_COLOR = Color.GRAY;
    private static final Color TEXT_COLOR = Color.BLACK;
    private static final Color BUTTON_COLOR = Color.LIGHT_GRAY;

    private static final int FONT_SIZE = 12;
    private static final Font MAIN_FONT = new Font("Monospaced", Font.PLAIN, FONT_SIZE);

    public static boolean combatLoop(ApplicationContext context, Combat combat) {
        var screenInfo = context.getScreenInfo();
        int width = screenInfo.width();
        int height = screenInfo.height();

        if (combat.hero().backpack() == null)
            return true;

        int bpSize = 300;
        int bpX = 50;
        int bpY = 300;
        BackpackView bpView = BackpackView.initBackpackGraphics(bpX, bpY, bpSize, combat.hero().backpack());

        Rectangle2D.Float endTurnBtn = createEndTurnButton(width, height);

        while (!combat.finished()) {
            renderCombat(context, combat, bpView, endTurnBtn, width, height);
            if (!handleInput(context, combat, bpView, endTurnBtn, bpX, bpY)) {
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

            drawHUD(g, combat, w);
            bpView.draw(g, combat.hero().backpack());
            drawButton(g, btn);
        });
    }

    private static void drawButton(Graphics2D g, Rectangle2D.Float btn) {
        g.setColor(BUTTON_COLOR);
        g.fill(btn);
        g.setColor(Color.BLACK);
        g.draw(btn);
        g.drawString("End Turn", (int) btn.x + 10, (int) btn.y + 20);
    }

    private static boolean handleInput(ApplicationContext context, Combat combat, BackpackView bpView,
            Rectangle2D.Float btn, int bpX, int bpY) {
        var event = context.pollOrWaitEvent(10);
        if (event == null)
            return true;

        if (event instanceof KeyboardEvent ke) {
            if (ke.action() == KeyboardEvent.Action.KEY_PRESSED && ke.key() == KeyboardEvent.Key.Q) {
                return false;
            }
        }
        if (event instanceof PointerEvent pe && pe.action() == PointerEvent.Action.POINTER_DOWN) {
            handlePointer(combat, bpView, btn, pe, bpX, bpY);
        }
        return true;
    }

    private static void handlePointer(Combat combat, BackpackView bpView, Rectangle2D.Float btn, PointerEvent pe,
            int bpX, int bpY) {
        float x = pe.location().x();
        float y = pe.location().y();

        if (btn.contains(x, y)) {
            combat.endHeroTurnAndPlayEnemy();
            return;
        }
        handleBackpackClick(combat, bpView, x, y, bpX, bpY);
    }

    private static void handleBackpackClick(Combat combat, BackpackView bpView, float x, float y, int bpX, int bpY) {
        try {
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

    private static void drawHUD(Graphics2D g, Combat combat, int w) {
        g.setFont(MAIN_FONT);
        g.setColor(TEXT_COLOR);
        drawHeroStats(g, combat.hero());
        drawEnemyStats(g, combat.enemy(), w);
    }

    private static void drawHeroStats(Graphics2D g, Hero hero) {
        int x = 50;
        int y = 50;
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

    private static void drawEnemyStats(Graphics2D g, Enemy enemy, int w) {
        int x = 300;
        int y = 50;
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
                case SPECIAL -> "Special";
            };
            g.drawString(intent, x, y);
        } else {
            g.drawString("???", x, y);
        }
    }
}