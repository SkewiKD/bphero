package backpackhero.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.RoomType;
import backpackhero.model.enemy.Enemy;

/**
 * Manages the combat screen UI, including backpack display, HUD, and input
 * handling.
 * Handles item usage, end-turn logic, and curse resolution flow.
 */
public class CombatView {
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final int CARD_WIDTH = 150;
    private static final int CARD_HEIGHT = 140;

    /**
     * Runs the main combat loop until the encounter ends.
     *
     * @param context Zen5 application context
     * @param combat  the combat model
     * @return {@code true} if combat concluded normally, {@code false} if quit
     */
    public static boolean combatLoop(ApplicationContext context, Combat combat) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(combat, "combat");
        var screenInfo = context.getScreenInfo();
        var width = screenInfo.width();
        var height = screenInfo.height();
        var bpView = ViewUtils.createCenteredBackpackView(
                width, height, combat.hero().backpack(), 0.5, 50);

        var endTurnBtn = createEndTurnButton(width, height);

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

    private static void renderCombat(ApplicationContext context, Combat combat,
            BackpackView bpView, Rectangle2D.Float btn,
            int w, int h) {
        context.renderFrame(g -> {
            var background = App.getBackgrounds().image(RoomType.ENEMY.ordinal());
            ViewUtils.drawBackground(g, background, w, h);

            drawHUD(g, combat, w, h);
            bpView.draw(g, combat.hero().backpack());
            ViewUtils.drawButton(g, btn, "End Turn");
        });
    }

    private static void drawHUD(Graphics2D g, Combat combat, int w, int h) {
        g.setColor(TEXT_COLOR);

        var heroX = (int) (w * 0.15) - 50;
        var startY = 50;

        drawHeroStats(g, combat.hero(), heroX, startY);
        drawAllEnemies(g, combat, w, h);
    }

    private static void drawAllEnemies(Graphics2D g, Combat combat, int w, int h) {
        var aliveEnemies = combat.aliveEnemies();
        int count = aliveEnemies.size();
        if (count == 0)
            return;

        // Calculate positions based on enemy count
        int startX;
        int spacing = CARD_WIDTH + 30;
        int totalWidth = count * CARD_WIDTH + (count - 1) * 30;
        startX = (int) (w * 0.55) + (w / 4 - totalWidth / 2);

        int y = 30;
        for (int i = 0; i < count; i++) {
            var enemy = aliveEnemies.get(i);
            int x = startX + i * spacing;
            boolean isSelected = (enemy == combat.selectedTarget());
            drawEnemyCard(g, enemy, x, y, isSelected);
        }
    }

    private static void drawEnemyCard(Graphics2D g, Enemy enemy, int x, int y, boolean isSelected) {
        // Calculate dynamic height based on effects count
        int effectsCount = enemy.getStatusEffects().size();
        int cardHeight = CARD_HEIGHT + (effectsCount > 0 ? effectsCount * 8 : 0);

        // Draw card background
        if (isSelected) {
            g.setColor(new Color(80, 80, 0, 180));
        } else {
            g.setColor(new Color(40, 40, 40, 180));
        }
        g.fillRoundRect(x, y, CARD_WIDTH, cardHeight, 10, 10);

        // Draw border
        g.setColor(isSelected ? Color.YELLOW : Color.GRAY);
        g.drawRoundRect(x, y, CARD_WIDTH, cardHeight, 10, 10);

        // Draw stats
        g.setColor(TEXT_COLOR);
        int textX = x + 10;
        int textY = y + 20;
        g.drawString(enemy.getName(), textX, textY);
        textY += 18;
        g.drawString("HP: " + enemy.hp() + "/" + enemy.maxHp(), textX, textY);
        textY += 18;
        g.drawString("Block: " + enemy.protection(), textX, textY);

        // Show active effects (Poison, etc.)
        var effects = enemy.getStatusEffects();
        if (!effects.isEmpty()) {
            textY += 15;
            g.setColor(Color.GREEN);
            for (var instance : effects) {
                g.drawString(instance.effect() + ": " + instance.power() + " (" + instance.duration() + " Turns)",
                        textX,
                        textY);
                textY += 12;
            }
            g.setColor(TEXT_COLOR); // Reset color
        }

        textY += 15;
        drawTelegraph(g, enemy, textX, textY);
    }

    // Returns the enemy card bounds for click detection
    private static Rectangle2D.Float getEnemyCardBounds(Combat combat, int enemyIndex, int w, int h) {
        var aliveEnemies = combat.aliveEnemies();
        int count = aliveEnemies.size();
        if (enemyIndex >= count)
            return null;

        int spacing = CARD_WIDTH + 30;
        int totalWidth = count * CARD_WIDTH + (count - 1) * 30;
        int startX = (int) (w * 0.55) + (w / 4 - totalWidth / 2);

        int x = startX + enemyIndex * spacing;
        int y = 30;
        return new Rectangle2D.Float(x, y, CARD_WIDTH, CARD_HEIGHT);
    }

    // Check if click is on any enemy card and return the enemy
    private static Enemy getClickedEnemy(Combat combat, int clickX, int clickY, int w, int h) {
        var aliveEnemies = combat.aliveEnemies();
        for (int i = 0; i < aliveEnemies.size(); i++) {
            var bounds = getEnemyCardBounds(combat, i, w, h);
            if (bounds != null && bounds.contains(clickX, clickY)) {
                return aliveEnemies.get(i);
            }
        }
        return null;
    }

    private static void drawHeroStats(Graphics2D g, Hero hero, int x, int y) {
        // Calculate dynamic height based on effects count
        int effectsCount = hero.getStatusEffects().size();
        int cardHeight = CARD_HEIGHT + (effectsCount > 0 ? effectsCount * 8 : 0);

        // Draw card background
        g.setColor(new Color(40, 40, 40, 180));
        g.fillRoundRect(x - 10, y - 15, CARD_WIDTH, cardHeight, 10, 10);

        // Draw white border
        g.setColor(Color.WHITE);
        g.drawRoundRect(x - 10, y - 15, CARD_WIDTH, cardHeight, 10, 10);

        // Draw stats
        g.setColor(TEXT_COLOR);
        g.drawString("Hero Stats:", x, y);
        y += 20;
        g.drawString("HP: " + hero.hp() + "/" + Hero.MAX_HP, x, y);
        y += 20;
        g.drawString("Mana: " + hero.mana() + "/" + hero.maxMana(), x, y);
        y += 20;
        g.drawString("Energy: " + hero.energy() + "/" + Hero.BASE_ENERGY, x, y);
        y += 20;
        g.drawString("Block: " + hero.protection(), x, y);
        y += 20;
        g.drawString("XP: " + hero.experience() + "/" + (hero.level() * 10), x, y);

        // Show active effects
        var effects = hero.getStatusEffects();
        if (!effects.isEmpty()) {
            y += 15;
            g.setColor(Color.GREEN);
            for (var instance : effects) {
                g.drawString(instance.effect() + ": " + instance.power() + " (" + instance.duration() + " Turns)",
                        x, y);
                y += 15;
            }
        }
    }

    private static void drawTelegraph(Graphics2D g, Enemy enemy, int x, int y) {
        g.setColor(Color.WHITE);
        g.drawString("Next Action:", x, y);
        y += 20;
        if (enemy.getPlannedAction() != null) {
            var intent = switch (enemy.getPlannedAction()) {
                case ATTACK -> "Attack " + enemy.getAttackDamage();
                case DEFEND -> "Defend " + enemy.getDefendBlock();
                case CURSE -> "Curse";
                case POISON -> "Poison 2";
                case RAGE -> "Rage 2";
                case WEAK -> "Weak 2";
            };
            g.drawString(intent, x, y);
        } else {
            g.drawString("???", x, y);
        }
    }

    private static boolean handleInput(ApplicationContext context, Combat combat,
            BackpackView bpView, Rectangle2D.Float btn) {
        var event = context.pollOrWaitEvent(10);

        switch (event) {
            case null -> {
                return true;
            }
            case KeyboardEvent ke -> {
                if (ke.action() == KeyboardEvent.Action.KEY_PRESSED
                        && ke.key() == KeyboardEvent.Key.Q) {
                    return false;
                }
                return true;
            }
            case PointerEvent pe -> {
                if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
                    return handlePointer(context, combat, bpView, btn, pe);
                }
                return true;
            }
            default -> {
                return true;
            }
        }
    }

    private static boolean handlePointer(ApplicationContext context, Combat combat,
            BackpackView bpView, Rectangle2D.Float btn,
            PointerEvent pe) {
        var x = pe.location().x();
        var y = pe.location().y();
        var screen = context.getScreenInfo();
        int w = screen.width();
        int h = screen.height();

        // Bouton End Turn
        if (btn.contains(x, y)) {
            combat.endHeroTurnAndPlayEnemy();
            // Handle all pending curses
            while (combat.hasPendingCurse()) {
                if (!handleCurseResolution(context, combat, bpView)) {
                    return false;
                }
            }
            return true;
        }

        // Clic sur un ennemi pour le sélectionner comme cible
        var clickedEnemy = getClickedEnemy(combat, x, y, w, h);
        if (clickedEnemy != null) {
            combat.setSelectedTarget(clickedEnemy);
            return true;
        }

        // Clic sur un équipement dans le sac
        handleBackpackClick(combat, bpView, x, y);
        return true;
    }

    private static void handleBackpackClick(Combat combat, BackpackView bpView,
            int x, int y) {
        try {
            var bpX = bpView.xOrigin();
            var bpY = bpView.yOrigin();

            if (x >= bpX && x < bpX + bpView.width()
                    && y >= bpY && y < bpY + bpView.height()) {
                var col = bpView.columnFromX(x);
                var row = bpView.rowFromY(y);
                var eq = combat.hero().backpack().equipmentAt(row, col);
                if (eq != null) {
                    if (eq.item().use(combat, combat.hero(), eq) && eq.item().shouldConsumeAfterUse()) {
                        combat.hero().backpack().removeEquipment(eq);
                    }
                }
            }
        } catch (IllegalArgumentException e) {

        }
    }

    private static Rectangle2D.Float getAcceptButton(int width, int height) {
        var centerX = width / 2;
        return new Rectangle2D.Float(centerX - 150, 130, 140, 40);
    }

    private static Rectangle2D.Float getRefuseButton(int width, int height) {
        var centerX = width / 2;
        return new Rectangle2D.Float(centerX + 10, 130, 140, 40);
    }

    private static boolean handleCurseResolution(ApplicationContext context,
            Combat combat, BackpackView bpView) {
        var screen = context.getScreenInfo();
        var acceptBtn = getAcceptButton(screen.width(), screen.height());
        var refuseBtn = getRefuseButton(screen.width(), screen.height());

        while (combat.hasPendingCurse()) {
            renderCurseChoice(context, combat.hero(), bpView, acceptBtn, refuseBtn);
            var res = processCurseEvent(context, combat, bpView, acceptBtn, refuseBtn);
            if (res == null) {
                continue;
            }
            if (!res) {
                return false;
            }
        }
        return true;
    }

    private static Boolean processCurseEvent(ApplicationContext context,
            Combat combat, BackpackView bpView,
            Rectangle2D.Float acceptBtn,
            Rectangle2D.Float refuseBtn) {
        var event = context.pollOrWaitEvent(10);

        switch (event) {
            case null -> {
                return null;
            }
            case KeyboardEvent ke -> {
                if (ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
                    if (ke.key() == KeyboardEvent.Key.Q) {
                        return false;
                    }
                }
                return null;
            }
            case PointerEvent pe -> {
                if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
                    if (handleCurseClick(context, combat, bpView, acceptBtn, refuseBtn, pe)) {
                        return true;
                    }
                }
                return null;
            }
            default -> {
                return null;
            }
        }
    }

    private static boolean handleCurseClick(ApplicationContext context,
            Combat combat, BackpackView bpView,
            Rectangle2D.Float acceptBtn,
            Rectangle2D.Float refuseBtn,
            PointerEvent pe) {
        var x = pe.location().x();
        var y = pe.location().y();

        if (acceptBtn.contains(x, y)) {
            return handleCursePlacement(context, combat, bpView);
        }
        if (refuseBtn.contains(x, y)) {
            combat.refusePendingCurse();
            return true;
        }
        return false;
    }

    private static void renderCurseChoice(ApplicationContext context, Hero hero,
            BackpackView bpView,
            Rectangle2D.Float acceptBtn,
            Rectangle2D.Float refuseBtn) {
        var screen = context.getScreenInfo();
        var centerX = screen.width() / 2;

        context.renderFrame(g -> {
            g.setColor(Color.RED);
            ViewUtils.drawCenteredString(g, "CURSE INCOMING!", centerX, 100);

            drawAcceptButton(g, acceptBtn);
            drawRefuseButton(g, refuseBtn);

            bpView.draw(g, hero.backpack());
        });
    }

    private static void drawAcceptButton(Graphics2D g, Rectangle2D.Float btn) {
        g.setColor(Color.GREEN.darker());
        g.fill(btn);
        g.setColor(Color.WHITE);
        g.draw(btn);
        g.setColor(Color.WHITE);
        ViewUtils.drawCenteredString(g, "Accept (Place)",
                (int) btn.getCenterX(), (int) btn.getCenterY() + 5);
    }

    private static void drawRefuseButton(Graphics2D g, Rectangle2D.Float btn) {
        g.setColor(Color.RED.darker());
        g.fill(btn);
        g.setColor(Color.WHITE);
        g.draw(btn);
        g.setColor(Color.WHITE);
        ViewUtils.drawCenteredString(g, "Refuse (Damage)",
                (int) btn.getCenterX(), (int) btn.getCenterY() + 5);
    }

    private static boolean handleCursePlacement(ApplicationContext context,
            Combat combat, BackpackView bpView) {
        var hero = combat.hero();
        var screen = context.getScreenInfo();
        var centerX = screen.width() / 2;

        while (true) {
            context.renderFrame(g -> {
                g.setColor(Color.WHITE);
                ViewUtils.drawCenteredString(g, "Click to place the Curse!",
                        centerX, 50);
                bpView.draw(g, hero.backpack());
            });

            var event = context.pollOrWaitEvent(10);

            switch (event) {
                case null -> {
                }
                case KeyboardEvent ke -> {
                    if (ke.key() == KeyboardEvent.Key.Q) {
                        return false;
                    }
                }
                case PointerEvent pe -> {
                    if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
                        if (tryPlaceCurse(combat, bpView, pe)) {
                            return true;
                        }
                    }
                }
                default -> {
                }
            }
        }
    }

    private static boolean tryPlaceCurse(Combat combat, BackpackView bpView,
            PointerEvent pe) {
        try {
            var row = bpView.rowFromY(pe.location().y());
            var col = bpView.columnFromX(pe.location().x());
            return combat.placePendingCurse(row, col);
        } catch (IllegalArgumentException e) {
        }
        return false;
    }
}
