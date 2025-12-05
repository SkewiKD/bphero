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
import backpackhero.model.item.HealthPotion;

public class CombatView {
    private static final Color BG_COLOR = Color.GRAY;
    private static final Color TEXT_COLOR = Color.BLACK;

    // ---------------------------------------------------------------------------
    // Boucle principale
    // ---------------------------------------------------------------------------

    public static boolean combatLoop(ApplicationContext context, Combat combat) {
        var screenInfo = context.getScreenInfo();
        int width = screenInfo.width();
        int height = screenInfo.height();

        if (combat.hero().backpack() == null) {
            return true;
        }

        // Sac centré via ViewUtils (même logique partout)
        BackpackView bpView = ViewUtils.createCenteredBackpackView(
                width, height, combat.hero().backpack(), 0.5, 50);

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

    // ---------------------------------------------------------------------------
    // Rendu combat
    // ---------------------------------------------------------------------------

    private static void renderCombat(ApplicationContext context, Combat combat,
            BackpackView bpView, Rectangle2D.Float btn,
            int w, int h) {
        context.renderFrame(g -> {
            g.setColor(BG_COLOR);
            g.fill(new Rectangle2D.Float(0, 0, w, h));

            drawHUD(g, combat, w, h);
            bpView.draw(g, combat.hero().backpack());
            ViewUtils.drawButton(g, btn, "End Turn");
        });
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
        g.drawString("Energy: " + hero.energy() + "/" + Hero.BASE_ENERGY, x, y);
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

    // ---------------------------------------------------------------------------
    // Input général
    // ---------------------------------------------------------------------------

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
        int x = pe.location().x();
        int y = pe.location().y();

        // Bouton End Turn
        if (btn.contains(x, y)) {
            var curse = combat.endHeroTurnAndPlayEnemy();
            if (curse != null) {
                return handleCurseResolution(context, combat, bpView, curse);
            }
            return true;
        }

        // Clic sur un équipement dans le sac
        handleBackpackClick(combat, bpView, x, y);
        return true;
    }

    private static void handleBackpackClick(Combat combat, BackpackView bpView,
            int x, int y) {
        try {
            int bpX = bpView.xOrigin();
            int bpY = bpView.yOrigin();

            if (x >= bpX && x < bpX + bpView.width()
                    && y >= bpY && y < bpY + bpView.height()) {
                int col = bpView.columnFromX(x);
                int row = bpView.rowFromY(y);
                Equipment eq = combat.hero().backpack().equipmentAt(row, col);
                if (eq != null) {
                    eq.item().use(combat, combat.hero());
                    // Si c'est une potion, la retirer après utilisation
                    switch (eq.item()) {
                        case HealthPotion _ ->
                            combat.hero().backpack().removeEquipment(eq);
                        default -> {
                        }
                    }
                }
            }
        } catch (IllegalArgumentException e) {
            // hors sac
        }
    }

    // ---------------------------------------------------------------------------
    // Gestion des malédictions
    // ---------------------------------------------------------------------------

    private static Rectangle2D.Float getAcceptButton(int width, int height) {
        int centerX = width / 2;
        return new Rectangle2D.Float(centerX - 150, 130, 140, 40);
    }

    private static Rectangle2D.Float getRefuseButton(int width, int height) {
        int centerX = width / 2;
        return new Rectangle2D.Float(centerX + 10, 130, 140, 40);
    }

    private static boolean handleCurseResolution(ApplicationContext context,
            Combat combat, BackpackView bpView,
            Curse curse) {
        var screen = context.getScreenInfo();
        var acceptBtn = getAcceptButton(screen.width(), screen.height());
        var refuseBtn = getRefuseButton(screen.width(), screen.height());

        while (true) {
            renderCurseChoice(context, combat.hero(), bpView, acceptBtn, refuseBtn);
            Boolean res = processCurseEvent(context, combat, bpView,
                    curse, acceptBtn, refuseBtn);
            if (res != null) {
                return res;
            }
        }
    }

    private static Boolean processCurseEvent(ApplicationContext context,
            Combat combat, BackpackView bpView,
            Curse curse,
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
                    if (handleCurseClick(context, combat, bpView,
                            curse, acceptBtn, refuseBtn, pe)) {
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
            Curse curse,
            Rectangle2D.Float acceptBtn,
            Rectangle2D.Float refuseBtn,
            PointerEvent pe) {
        int x = pe.location().x();
        int y = pe.location().y();

        if (acceptBtn.contains(x, y)) {
            return handleCursePlacement(context, combat, bpView, curse);
        }
        if (refuseBtn.contains(x, y)) {
            combat.hero().refuseCurse();
            return true;
        }
        return false;
    }

    private static void renderCurseChoice(ApplicationContext context, Hero hero,
            BackpackView bpView,
            Rectangle2D.Float acceptBtn,
            Rectangle2D.Float refuseBtn) {
        var screen = context.getScreenInfo();
        int centerX = screen.width() / 2;

        context.renderFrame(g -> {
            // Fond "gris combat" déjà dessiné, on n'efface pas tout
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
        g.setColor(Color.BLACK);
        g.draw(btn);
        g.setColor(Color.WHITE);
        ViewUtils.drawCenteredString(g, "Accept (Place)",
                (int) btn.getCenterX(), (int) btn.getCenterY() + 5);
    }

    private static void drawRefuseButton(Graphics2D g, Rectangle2D.Float btn) {
        g.setColor(Color.RED.darker());
        g.fill(btn);
        g.setColor(Color.BLACK);
        g.draw(btn);
        g.setColor(Color.WHITE);
        ViewUtils.drawCenteredString(g, "Refuse (Damage)",
                (int) btn.getCenterX(), (int) btn.getCenterY() + 5);
    }

    private static boolean handleCursePlacement(ApplicationContext context,
            Combat combat, BackpackView bpView,
            Curse curse) {
        Hero hero = combat.hero();
        var screen = context.getScreenInfo();
        int centerX = screen.width() / 2;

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
                        if (tryPlaceCurse(hero, bpView, pe, curse)) {
                            return true;
                        }
                    }
                }
                default -> {
                    // ignore
                }
            }
        }
    }

    private static boolean tryPlaceCurse(Hero hero, BackpackView bpView,
            PointerEvent pe, Curse curse) {
        try {
            int row = bpView.rowFromY(pe.location().y());
            int col = bpView.columnFromX(pe.location().x());

            if (hero.backpack().insertCurse(curse, row, col)) {
                hero.backpack().applyPassivesTo(hero);
                return true;
            }
        } catch (IllegalArgumentException e) {
            // hors sac
        }
        return false;
    }
}
