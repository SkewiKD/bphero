package backpackhero.ui;

import java.awt.Color;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

import com.github.forax.zen.Application;
import com.github.forax.zen.Event;
import com.github.forax.zen.KeyboardEvent;

import backpackhero.model.Backpack;
import backpackhero.model.Hero;
import backpackhero.model.Shape;
import backpackhero.model.item.Equipment;

import backpackhero.model.item.ManaStone;
import backpackhero.model.item.Sword;
import backpackhero.model.item.Shield;

public final class BackpackDemoApp {
  public static void main(String[] args) {
    // Modèle (réutilise ton code existant)
    var hero = new Hero();
    var backpack = new Backpack();
    hero.setBackpack(backpack);

    // 1. Placement (Copied from App.java)
    var sword = new Equipment(new Sword(6), 0); // 1x3 vertical
    var shield = new Equipment(new Shield(8), 0); // 2x2
    var mana = new Equipment(new ManaStone(3), 0); // 1x1

    backpack.addEquipment(sword, 0, 0);
    backpack.addEquipment(shield, 0, 1);
    backpack.addEquipment(mana, 2, 1);

    backpack.applyPassivesTo(hero);

    // Pour tester la malédiction (décommente pour tester)

    // var curse = new backpackhero.model.item.Curse(0, 0,
    // new Shape(2, 2, new boolean[][] {
    // { true, true },
    // { true, true }
    // }));
    // backpack.insertCurse(curse);
    // backpack.applyPassivesTo(hero);

    Application.run(Color.DARK_GRAY, context -> {
      var screen = context.getScreenInfo();
      float W = screen.width();
      float H = screen.height();

      var view = new BackpackView(); // juste du rendu
      var cell = view.computeCellSize(W, H, backpack.maxCols(), backpack.maxRows());
      var origin = view.computeOrigin(W, H, backpack.maxCols(), backpack.maxRows(), cell);

      while (true) {
        // Rendu
        context.renderFrame(graphics -> {
          Graphics2D g = graphics;
          g.setColor(Color.DARK_GRAY);
          g.fill(new Rectangle2D.Float(0, 0, W, H));

          view.drawGrid(g, origin, cell, backpack);
          view.drawItems(g, origin, cell, backpack);

        });

        // Événements
        Event event = context.pollOrWaitEvent(10);
        if (event == null)
          continue;

        switch (event) {
          case KeyboardEvent ke -> {
            if (ke.action() == KeyboardEvent.Action.KEY_PRESSED && ke.key() == KeyboardEvent.Key.Q) {
              System.exit(0); // Force exit
            }
          }
          default -> {
          }
        }
      }
    });
  }
}
