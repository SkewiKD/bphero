package backpackhero.ui.room;

import backpackhero.ui.App;
import backpackhero.ui.BackgroundType;
import backpackhero.ui.inventory.BackpackView;
import backpackhero.ui.ViewUtils;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.Objects;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.enemy.Enemy;
import backpackhero.model.StatusInstance;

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
            var background = App.getBackgrounds().image(BackgroundType.ENEMY);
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
        var count = aliveEnemies.size();
        if (count == 0)
            return;

        // Calculate positions based on enemy count
        var startX = (int) (w * 0.55) + (w / 4 - count * CARD_WIDTH / 2);
        var spacing = CARD_WIDTH + 30;
        var totalWidth = count * CARD_WIDTH + (count - 1) * 30;
        startX = (int) (w * 0.55) + (w / 4 - totalWidth / 2);

        var y = 30;
        for (var i = 0; i < count; i++) {
            var enemy = aliveEnemies.get(i);
            var x = startX + i * spacing;
            var isSelected = (enemy == combat.selectedTarget());
            drawEnemyCard(g, enemy, x, y, isSelected);
        }
    }

    private static void drawEnemyCard(Graphics2D g, Enemy enemy, int x, int y, boolean isSelected) {
        var effects = enemy.getStatusEffects();
        var bgColor = isSelected ? new Color(80, 80, 0, 180) : new Color(40, 40, 40, 180);
        var borderColor = isSelected ? Color.YELLOW : Color.GRAY;

        var lines = java.util.List.of(
                enemy.getName(),
                "HP: " + enemy.hp() + "/" + enemy.maxHp(),
                "Block: " + enemy.protection());

        var textY = drawStatCard(g, x, y, lines, effects, bgColor, borderColor);
        textY += 15;
        drawTelegraph(g, enemy, x + 10, textY);
    }

    private static int drawStatCard(Graphics2D g, int x, int y,
            List<String> lines,
            List<StatusInstance> effects,
            Color bgColor, Color borderColor) {
        var effectsCount = effects.size();
        var cardHeight = CARD_HEIGHT + (effectsCount > 0 ? effectsCount * 8 : 0);

        g.setColor(bgColor);
        g.fillRoundRect(x, y, CARD_WIDTH, cardHeight, 10, 10);
        g.setColor(borderColor);
        g.drawRoundRect(x, y, CARD_WIDTH, cardHeight, 10, 10);

        g.setColor(TEXT_COLOR);
        var textX = x + 10;
        var textY = y + 20;
        for (var line : lines) {
            g.drawString(line, textX, textY);
            textY += 18;
        }

        if (!effects.isEmpty()) {
            textY += 3;
            g.setColor(Color.GREEN);
            for (var instance : effects) {
                g.drawString(instance.effect() + ": " + instance.power() + " (" + instance.duration() + " Turns)",
                        textX, textY);
                textY += 12;
            }
            g.setColor(TEXT_COLOR);
        }
        return textY;
    }

    // Returns the enemy card bounds for click detection
    private static Rectangle2D.Float getEnemyCardBounds(Combat combat, int enemyIndex, int w, int h) {
        var aliveEnemies = combat.aliveEnemies();
        var count = aliveEnemies.size();
        if (enemyIndex >= count)
            return null;

        var spacing = CARD_WIDTH + 30;
        var totalWidth = count * CARD_WIDTH + (count - 1) * 30;
        var startX = (int) (w * 0.55) + (w / 4 - totalWidth / 2);

        var x = startX + enemyIndex * spacing;
        var y = 30;
        return new Rectangle2D.Float(x, y, CARD_WIDTH, CARD_HEIGHT);
    }

    // Check if click is on any enemy card and return the enemy
    private static Enemy getClickedEnemy(Combat combat, int clickX, int clickY, int w, int h) {
        var aliveEnemies = combat.aliveEnemies();
        for (var i = 0; i < aliveEnemies.size(); i++) {
            var bounds = getEnemyCardBounds(combat, i, w, h);
            if (bounds != null && bounds.contains(clickX, clickY)) {
                return aliveEnemies.get(i);
            }
        }
        return null;
    }

    private static void drawHeroStats(Graphics2D g, Hero hero, int x, int y) {
        var effects = hero.getStatusEffects();
        var bgColor = new Color(40, 40, 40, 180);
        var borderColor = Color.WHITE;

        var lines = java.util.List.of(
                "Hero Stats:",
                "HP: " + hero.hp() + "/" + Hero.MAX_HP,
                "Mana: " + hero.mana() + "/" + hero.maxMana(),
                "Energy: " + hero.energy() + "/" + Hero.BASE_ENERGY,
                "Block: " + hero.protection(),
                "XP: " + hero.experience() + "/" + (hero.level() * 10));

        drawStatCard(g, x - 10, y - 15, lines, effects, bgColor, borderColor);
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
        var w = screen.width();
        var h = screen.height();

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

        // Clic sur un ennemi pour le sÃ©lectionner comme cible
        var clickedEnemy = getClickedEnemy(combat, x, y, w, h);
        if (clickedEnemy != null) {
            combat.setSelectedTarget(clickedEnemy);
            return true;
        }

        // Clic sur un Ã©quipement dans le sac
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

    private static void drawColoredButton(Graphics2D g, Rectangle2D.Float btn, Color fillColor, String text) {
        g.setColor(fillColor);
        g.fill(btn);
        g.setColor(Color.WHITE);
        g.draw(btn);
        ViewUtils.drawCenteredString(g, text, (int) btn.getCenterX(), (int) btn.getCenterY() + 5);
    }

    private static void drawAcceptButton(Graphics2D g, Rectangle2D.Float btn) {
        drawColoredButton(g, btn, Color.GREEN.darker(), "Accept (Place)");
    }

    private static void drawRefuseButton(Graphics2D g, Rectangle2D.Float btn) {
        drawColoredButton(g, btn, Color.RED.darker(), "Refuse (Damage)");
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
