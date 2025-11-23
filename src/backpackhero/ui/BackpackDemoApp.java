package backpackhero.ui;

import java.awt.Color;

import com.github.forax.zen.Application;
import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;
import com.github.forax.zen.PointerEvent;

import backpackhero.model.Backpack;
import backpackhero.model.Hero;
import backpackhero.model.Shape;
import backpackhero.model.item.Curse;
import backpackhero.model.item.Equipment;
import backpackhero.model.item.ManaStone;
import backpackhero.model.item.Shield;
import backpackhero.model.item.Sword;

/**
 * Simple controller demo that shows a backpack and lets the player
 * expand it by clicking on adjacent inactive cells.
 *
 * Style very close to SimpleGameController.
 */
public class BackpackDemoApp {
  /**
   * Default constructor, which does basically nothing.
   */
  public BackpackDemoApp() {
    // nothing
  }

  /**
   * Goes once in the game loop, which consists in retrieving user actions,
   * transmitting them to the Data and View, and dealing with time events.
   *
   * @param context ApplicationContext of the game.
   * @param data    SimpleBackpackData storing the game state.
   * @param view    BackpackView of the game.
   * @return true if the game must continue, false otherwise.
   */
  private static boolean gameLoop(ApplicationContext context, SimpleBackpackData data, BackpackView view) {
    var event = context.pollOrWaitEvent(10);
    switch (event) {
      case null:
        return true;
      case KeyboardEvent ke:
        if (ke.key() == KeyboardEvent.Key.Q) {
          return false;
        }
        if (ke.key() == KeyboardEvent.Key.L && ke.action() == KeyboardEvent.Action.KEY_PRESSED) {
          System.out.println("Simulating Level Up...");
          data.simulateLevelUp();
          var hero = data.hero();
          System.out.println("New Level: " + hero.level()
              + " | Expansion Points: " + hero.getExpansionPoints());
          System.out.println("Click on adjacent inactive cells (dark grey) to unlock them!");
        }
        return true;
      case PointerEvent pe:
        if (pe.action() != PointerEvent.Action.POINTER_DOWN) {
          return true;
        }
        var location = pe.location();
        try {
          var row = view.rowFromY(location.y());
          var col = view.columnFromX(location.x());
          data.clickOnCell(row, col);

          if (data.lastActivationHappened()) {
            System.out.println("Activated cell (" + data.lastActivatedRow()
                + ", " + data.lastActivatedCol() + "). Remaining points: "
                + data.hero().getExpansionPoints());
          } else if (data.lastMoveInvalid()) {
            System.out.println("Invalid move: Cell must be adjacent to an active cell.");
          }

          BackpackView.draw(context, data.backpack(), view);
        } catch (IllegalArgumentException e) {
          // click outside the backpack area, ignore
        }
        return true;
    }
  }

  /**
   * Sets up the demo, then launches the game loop.
   *
   * @param context ApplicationContext of the demo.
   */
  private static void backpackGame(ApplicationContext context) {
    var screenInfo = context.getScreenInfo();
    var width = screenInfo.width();
    var height = screenInfo.height();
    var margin = 50;

    // --- model ---
    var hero = new Hero();
    var backpack = new Backpack();
    hero.setBackpack(backpack);

    var sword = new Equipment(new Sword(6), 0); // 1x3 vertical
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

    var data = new SimpleBackpackData(hero, backpack);

    // --- view ---
    var length = (int) Math.min(width, height) - 2 * margin;
    var view = BackpackView.initBackpackGraphics(margin, margin, length, backpack);
    BackpackView.draw(context, data.backpack(), view);

    System.out.println("Press 'Q' to quit.");
    System.out.println("Press 'L' to simulate Level Up and Expansion.");

    while (true) {
      if (!gameLoop(context, data, view)) {
        System.out.println("Thank you for quitting!");
        context.dispose();
        return;
      }
    }
  }

  /**
   * Executable program.
   *
   * @param args Spurious arguments.
   */
  public static void main(String[] args) {
    Application.run(Color.DARK_GRAY, BackpackDemoApp::backpackGame);
  }
}
