package backpackhero.ui;

import java.awt.Color;

import com.github.forax.zen.Application;
import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Backpack;
import backpackhero.model.Hero;
import backpackhero.model.item.Equipment;
import backpackhero.model.item.ManaStone;
import backpackhero.model.item.Shield;
import backpackhero.model.item.Sword;
import backpackhero.model.Shape;
import backpackhero.model.item.Curse;

/**
 * Petite appli de démo qui affiche un backpack rempli de quelques items.
 * 
 * Style calqué sur SimpleGameController.
 */
public final class BackpackDemoApp {

  private BackpackDemoApp() {
    // no instance
  }

  /**
   * Une "étape" de la boucle de jeu : récupère un évènement et décide si on
   * continue ou on s'arrête.
   */
  private static boolean gameLoop(ApplicationContext context, Backpack backpack, BackpackView view, Hero hero) {
    var event = context.pollOrWaitEvent(10);
    switch (event) {
      case null:
        return true;
      case PointerEvent pe:
        if (pe.action() == PointerEvent.Action.POINTER_DOWN) {
          try {
            int r = view.rowFromY(pe.location().y());
            int c = view.columnFromX(pe.location().x());

            // Check if cell is inactive, adjacent to active, and we have points
            if (!backpack.isActiveCell(r, c) &&
                backpack.isAdjacentToActive(r, c) &&
                hero.getExpansionPoints() > 0) {

              if (hero.spendExpansionPoint()) {
                backpack.activateCell(r, c);
                System.out
                    .println("Activated cell (" + r + ", " + c + "). Remaining points: " + hero.getExpansionPoints());
              }
            } else if (hero.getExpansionPoints() > 0 && !backpack.isActiveCell(r, c)
                && !backpack.isAdjacentToActive(r, c)) {
              System.out.println("Invalid move: Cell must be adjacent to an active cell.");
            }
          } catch (IllegalArgumentException e) {
            // Click outside grid, ignore
          }
        }
        return true;
      case KeyboardEvent ke:
        if (ke.key() == KeyboardEvent.Key.Q) {
          return false;
        }
        if (ke.key() == KeyboardEvent.Key.L && ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
          System.out.println("Simulating Level Up...");
          hero.addExperience(10);
          System.out.println("New Level: " + hero.level() + " | Expansion Points: " + hero.getExpansionPoints());
          System.out.println("Click on adjacent inactive cells (dark grey) to unlock them!");
        }
        return true;
      default:
        return true;
    }
  }

  /**
   * Setup du modèle + vue, puis boucle de jeu.
   *
   * @param context contexte Zen
   */
  private static void backpackDemo(ApplicationContext context) {
    var screenInfo = context.getScreenInfo();
    var width = screenInfo.width();
    var height = screenInfo.height();
    var margin = 50;

    // --- modèle ---
    var hero = new Hero();
    var backpack = new Backpack();
    hero.setBackpack(backpack);

    var sword = new Equipment(new Sword(6), 0); // 1x3 vertical (selon ton Shape)
    var shield = new Equipment(new Shield(8), 0); // 2x2
    var mana = new Equipment(new ManaStone(3), 0); // 1x1

    backpack.addEquipment(sword, 0, 0);
    backpack.addEquipment(shield, 0, 1);
    backpack.addEquipment(mana, 2, 1);
    var curse = new Curse(new Shape(2, 2,
        new boolean[][] {
            { true, true },
            { true, true }
        }));
    backpack.insertCurse(curse, 1, 1);
    backpack.applyPassivesTo(hero);

    // --- vue ---
    var length = (int) Math.min(width, height) - 2 * margin;
    var view = BackpackView.initBackpackGraphics(margin, margin, length, backpack);

    // premier dessin
    BackpackView.draw(context, backpack, view);

    System.out.println("Press 'Q' to quit.");
    System.out.println("Press 'L' to simulate Level Up and Expansion.");

    // boucle principale
    while (true) {
      if (!gameLoop(context, backpack, view, hero)) {
        System.out.println("Thank you for quitting!");
        context.dispose();
        return;
      }
      // Redessiner à chaque tour pour voir les changements (activations)
      BackpackView.draw(context, backpack, view);
    }
  }

  /**
   * Point d'entrée.
   *
   * @param args ignored
   */
  public static void main(String[] args) {
    Application.run(Color.DARK_GRAY, BackpackDemoApp::backpackDemo);
  }
}
