package backpackhero.ui;

import java.awt.Color;

import com.github.forax.zen.Application;
import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.KeyboardEvent;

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
   *
   * @param context  contexte graphique
   * @param backpack modèle (pas utilisé pour l'instant, mais prêt pour plus tard)
   * @param view     vue du backpack
   * @return true si on continue, false si on doit quitter
   */
  private static boolean gameLoop(ApplicationContext context, Backpack backpack, BackpackView view) {
    var event = context.pollOrWaitEvent(10);
    switch (event) {
      case null:
        return true;
      case KeyboardEvent ke:
        // même convention que SimpleGameController : Q pour quitter
        return ke.key() != KeyboardEvent.Key.Q;
      default:
        // pour l'instant on ignore les autres événements (souris, etc.)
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
    var curse = new Curse(1, 2,
        new Shape(2, 2, new boolean[][] {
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

    // boucle principale
    while (true) {
      if (!gameLoop(context, backpack, view)) {
        System.out.println("Thank you for quitting!");
        context.dispose();
        return;
      }
      // pour l’instant, le modèle ne change pas, donc pas besoin de redessiner
      // si tu ajoutes des interactions (clic, déplacement d’item, etc.),
      // tu rappelleras simplement : BackpackView.draw(context, backpack, view);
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
