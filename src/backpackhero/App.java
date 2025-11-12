package backpackhero;

import backpackhero.model.*;
import backpackhero.model.enemy.*;
import backpackhero.model.item.*;

public final class App {
	  public static void main(String[] args) {
	    Randoms.setSeed(42L);

	    var hero = new Hero();
	    var backpack = new Backpack();
	    hero.setBackpack(backpack);

	    // === Placements init (3x3) ===
	    var ms    = new Equipment(new ManaStone(3), new Position(0, 0), 0); // 1x1
	    var sword = new Equipment(new Sword(6),     new Position(0, 2), 0); // 1x3 vertical (col=2)
	    var shld  = new Equipment(new Shield(8),    new Position(1, 0), 0); // 2x2 (coin bas-gauche)

	    IO.println("=== Placement (3x3 actif) ===");
	    IO.println("Add ManaStone @ (0,0): " + backpack.addEquipment(ms, 0, 0));
	    IO.println("Add Sword    @ (0,2): " + backpack.addEquipment(sword, 0, 2));
	    IO.println("Add Shield   @ (1,0): " + backpack.addEquipment(shld, 1, 0));
	    // collision volontaire : Dart 1x2 à (2,2) dépasse -> false
	    var dart = new Equipment(new Dart(3), new Position(2, 2), 0);
	    IO.println("Add Dart     @ (2,2): " + backpack.addEquipment(dart, 2, 2));

	    // Recalcule des passifs
	    backpack.applyPassivesTo(hero);
	    hero.gainMana(3);
	    IO.println("Mana: " + hero.mana() + "/" + hero.maxMana());

	    // === Test rotation/collision simple (doit être false) ===
	    // Dart pivoté 90° (2x1) à (0,1) -> collision avec Shield à (1,1)
	    var dartR = new Equipment(new Dart(3), new Position(0, 1), 1);
	    IO.println("Can place rotated Dart @ (0,1) ? " + backpack.canPlaceEquipment(dartR, 0, 1));

	    // === Combat 1 ===
	    Enemy e1 = SmallRatwolf.spawn();
	    Combat combat1 = new Combat(hero, e1);
	    IO.println("\n=== Combat 1 vs " + e1.getName() + " (" + e1.getCurrentHp() + "/" + e1.getMaxHp() + ") ===");

	    // Énergie insuffisante : 3 usages max par tour (épée 1 + bouclier 1 + épée 1 OK, 4e KO)
	    while (!combat1.finished()) {
	      use(backpack, combat1, hero, Sword.class);   // -6 (cost 1)
	      use(backpack, combat1, hero, Shield.class);  // +8 (cost 1)
	      IO.println("Extra sword (3e action du tour): " + use(backpack, combat1, hero, Sword.class));
	      IO.println("Extra sword (4e, doit être false): " + use(backpack, combat1, hero, Sword.class));

	      combat1.endHeroTurnAndPlayEnemy();
	      IO.println("Hero HP=" + hero.hp()
	          + " | Enemy " + e1.getCurrentHp() + "/" + e1.getMaxHp()
	          + " | Intent=" + e1.getPlannedAction()
	          + " | Energy=" + hero.energy() + " Mana=" + hero.mana());
	    }
	    IO.println("Résultat combat 1: " + (e1.isAlive() ? "Défaite" : "Victoire")
	        + " | XP=" + hero.experience() + " | LVL=" + hero.level()
	        + " | Backpack=" + backpack.getRows() + "x" + backpack.getCols());

	    // === Test item mana (MagicStuff) AVANT de retirer la pierre ===
	    var wand = new MagicStuff(7, 0, 0, 0, 0, 0); // att=7, coût mana=2 (défini dans Item)
	    Enemy eW   = SmallRatwolf.spawn();
	    Combat cW  = new Combat(hero, eW);
	    IO.println("\n=== Test Magic Staff (consomme 2 mana, 0 énergie) ===");
	    IO.println("Use Magic Staff: " + wand.use(cW, hero));
	    IO.println("Enemy HP after staff: " + eW.getCurrentHp() + "/" + eW.getMaxHp());
	    IO.println("Mana après staff: " + hero.mana() + "/" + hero.maxMana());

	    // === Combat 2 — fait passer niveau 2 (5 XP restants) ===
	    Enemy e2 = SmallRatwolf.spawn();
	    Combat combat2 = new Combat(hero, e2);
	    IO.println("\n=== Combat 2 vs " + e2.getName() + " (" + e2.getCurrentHp() + "/" + e2.getMaxHp() + ") ===");

	    while (!combat2.finished()) {
	      use(backpack, combat2, hero, Sword.class);
	      combat2.endHeroTurnAndPlayEnemy();
	      IO.println("Hero HP=" + hero.hp()
	          + " | Enemy " + e2.getCurrentHp() + "/" + e2.getMaxHp()
	          + " | Intent=" + e2.getPlannedAction()
	          + " | Energy=" + hero.energy() + " Mana=" + hero.mana());
	    }
	    IO.println("Résultat combat 2: " + (e2.isAlive() ? "Défaite" : "Victoire")
	        + " | XP=" + hero.experience() + " | LVL=" + hero.level()
	        + " | Backpack=" + backpack.getRows() + "x" + backpack.getCols());

	    // === Retrait de la ManaStone et re-calc passifs ===
	    IO.println("\n=== Retrait ManaStone ===");
	    backpack.removeEquipment(ms);
	    backpack.applyPassivesTo(hero);
	    IO.println("Mana après retrait: " + hero.mana() + "/" + hero.maxMana());
	  }

	  private static boolean use(Backpack bp, Combat combat, Hero hero, Class<? extends Item> type) {
	    for (var eq : bp.getEquipments()) {
	      var it = eq.item();
	      if (type.isInstance(it)) {
	        boolean ok = it.use(combat, hero);
	        IO.println("Use " + it.getName() + ": " + ok);
	        return ok;
	      }
	    }
	    IO.println("Use " + type.getSimpleName() + ": not found");
	    return false;
	  }
	}

