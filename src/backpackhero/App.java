package backpackhero;

import backpackhero.model.*;
import backpackhero.model.enemy.*;
import backpackhero.model.item.*;

public final class App {
    public static void main(String[] args) {
        Randoms.setSeed(42L);
        IO.println("=== Backpack Hero - Test Suite ===\n");

        testPlacementAndCombat();
        testCurseMechanics();
    }

    private static void testPlacementAndCombat() {
        IO.println("--- Test 1: Placement & Combat ---");
        var hero = new Hero();
        var backpack = new Backpack();
        hero.setBackpack(backpack);

        // 1. Placement
        var sword = new Equipment(new Sword(6), new Position(0, 0), 0); // 1x3 vertical
        var shield = new Equipment(new Shield(8), new Position(0, 1), 0); // 2x2
        var mana = new Equipment(new ManaStone(3), new Position(2, 1), 0); // 1x1

        IO.println("Add Sword (0,0): " + backpack.addEquipment(sword, 0, 0));
        IO.println("Add Shield (0,1): " + backpack.addEquipment(shield, 0, 1));
        IO.println("Add ManaStone (2,1): " + backpack.addEquipment(mana, 2, 1));

        backpack.applyPassivesTo(hero);
        hero.gainMana(10); // Fill mana
        IO.println("Hero Stats: HP=" + hero.hp() + " Energy=" + hero.energy() + " Mana=" + hero.mana() + "/"
                + hero.maxMana());

        // 2. Combat
        var enemy = SmallRatwolf.spawn();
        var combat = new Combat(hero, enemy);
        IO.println("\nStarting Combat vs " + enemy.getName() + " (" + enemy.hp() + " HP)");
        IO.println("XP Before: " + hero.experience() + " | Level: " + hero.level());

        // Loop until combat is finished
        int turn = 1;
        while (!combat.finished()) {
            IO.println("--- Turn " + turn + " ---");
            // Attack with Sword (6 dmg)
            boolean usedSword = useItem(backpack, combat, hero, Sword.class);
            IO.println("Used Sword: " + usedSword);

            // If enemy still alive and we have energy, defend or attack again
            if (enemy.isAlive() && hero.energy() > 0) {
                boolean usedShield = useItem(backpack, combat, hero, Shield.class);
                IO.println("Used Shield: " + usedShield);
            }

            // If enemy still alive and we have energy, attack again (to kill it faster)
            if (enemy.isAlive() && hero.energy() > 0) {
                boolean usedSwordAgain = useItem(backpack, combat, hero, Sword.class);
                IO.println("Used Sword again: " + usedSwordAgain);
            }

            combat.endHeroTurnAndPlayEnemy();
            IO.println("End Turn " + turn + ". Hero HP: " + hero.hp() + " Enemy HP: " + enemy.hp());
            turn++;
        }

        IO.println("Combat Finished. Winner: " + (hero.isAlive() ? "Hero" : "Enemy"));
        IO.println("XP After Combat 1: " + hero.experience() + " | Level: " + hero.level());

        if (hero.isAlive()) {
            IO.println("\n--- Combat 2 (Level Up Test) ---");
            var enemy2 = SmallRatwolf.spawn();
            var combat2 = new Combat(hero, enemy2);
            IO.println("Starting Combat 2 vs " + enemy2.getName() + " (" + enemy2.hp() + " HP)");

            // Reset hero turn just in case (though combat constructor does it)

            while (!combat2.finished()) {
                // Simple strategy: Attack
                useItem(backpack, combat2, hero, Sword.class);
                if (enemy2.isAlive() && hero.energy() > 0)
                    useItem(backpack, combat2, hero, Sword.class);
                if (enemy2.isAlive() && hero.energy() > 0)
                    useItem(backpack, combat2, hero, Sword.class);

                combat2.endHeroTurnAndPlayEnemy();

            }
            IO.println("Combat 2 Finished. Winner: " + (hero.isAlive() ? "Hero" : "Enemy"));
            IO.println("XP After Combat 2: " + hero.experience() + " | Level: " + hero.level());
            IO.println("Backpack Size: " + backpack.getRows() + "x" + backpack.getCols());
        }
        IO.println("------------------------------------------------");
    }

    private static void testCurseMechanics() {
        IO.println("\n--- Test 2: Curse Mechanics (Destruction) ---");
        var hero = new Hero();
        var backpack = new Backpack();
        hero.setBackpack(backpack);

        // Setup: Fill the backpack (3x3)
        // Sword at (0,0) -> takes (0,0), (1,0), (2,0)
        var sword = new Equipment(new Sword(10), new Position(0, 0), 0);
        backpack.addEquipment(sword, 0, 0);

        // Fill the rest with ManaStones
        // (0,1), (1,1), (2,1), (0,2), (1,2), (2,2)
        IO.println("Filling the rest with ManaStones...");
        for (int r = 0; r < 3; r++) {
            for (int c = 1; c < 3; c++) {
                backpack.addEquipment(new Equipment(new ManaStone(1), new Position(0, 0), 0), r, c);
            }
        }

        IO.println("Backpack filled. Items count: " + backpack.getEquipments().size());
        boolean hasSwordBefore = backpack.getEquipments().stream().anyMatch(e -> e.item() instanceof Sword);
        IO.println("\nHas Sword before curse? " + hasSwordBefore);

        // Insert Curse at (0,0) - Should destroy Sword
        // Note: insertCurse scans from (0,0). Since (0,0) is occupied by Sword, it
        // should destroy it.
        var curse = new Curse(0, 0, new Shape(1, 1, new boolean[][] { { true } }));
        IO.println("Inserting Curse...");
        boolean placed = backpack.insertCurse(curse);

        IO.println("Curse placed: " + placed);

        boolean hasSwordAfter = backpack.getEquipments().stream().anyMatch(e -> e.item() instanceof Sword);
        boolean hasCurse = backpack.getEquipments().stream().anyMatch(e -> e.item() instanceof Curse);

        IO.println("Has Sword after curse? " + hasSwordAfter + " (Should be false)");
        IO.println("Has Curse? " + hasCurse + " (Should be true)");
        IO.println("------------------------------------------------");
    }

    private static boolean useItem(Backpack bp, Combat combat, Hero hero, Class<? extends Item> type) {
        for (var eq : bp.getEquipments()) {
            if (type.isInstance(eq.item())) {
                return eq.item().use(combat, hero);
            }
        }
        return false;
    }
}
