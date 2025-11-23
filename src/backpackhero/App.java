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

        // --- Test Level Up & Expansion ---
        IO.println("\n--- Test Level Up & Expansion ---");
        IO.println("Current Level: " + hero.level() + " XP: " + hero.experience());
        IO.println("Adding 100 XP...");
        hero.addExperience(100);
        IO.println("New Level: " + hero.level());
        IO.println("Expansion Points: " + hero.getExpansionPoints());

        if (hero.getExpansionPoints() >= 3) {
            IO.println("Simulating player choosing to expand width (activating column 3)...");
            for (int r = 0; r < 3; r++) {
                if (hero.spendExpansionPoint()) {
                    backpack.activateCell(r, 3);
                    IO.println("Activated cell (" + r + ", 3)");
                }
            }
        }
        IO.println("Remaining Expansion Points: " + hero.getExpansionPoints());
        IO.println("-----------------------------------\n");

        // 1. Placement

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
            IO.println("XP After Combat 2: " + hero.experience() + " | Level: " + hero.level());
            IO.println("Expansion Points: " + hero.getExpansionPoints());

            // Simulate Player Choice: Expand width (add column 3)
            if (hero.getExpansionPoints() >= 3) {
                IO.println("Expanding backpack (activating column 3)...");
                for (int r = 0; r < 3; r++) {
                    if (hero.spendExpansionPoint()) {
                        backpack.activateCell(r, 3);
                    }
                }
            }
            IO.println("Remaining Expansion Points: " + hero.getExpansionPoints());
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
        var sword = new Equipment(new Sword(10), 0);
        backpack.addEquipment(sword, 0, 0);

        // Fill the rest with ManaStones
        // (0,1), (1,1), (2,1), (0,2), (1,2), (2,2)
        IO.println("Filling the rest with ManaStones...");
        for (int r = 0; r < 3; r++) {
            for (int c = 1; c < 3; c++) {
                backpack.addEquipment(new Equipment(new ManaStone(1), 0), r, c);
            }
        }

        IO.println("Backpack filled. Items count: " + backpack.getEquipments().size());
        boolean hasSwordBefore = backpack.getEquipments().stream().anyMatch(e -> e.item() instanceof Sword);
        IO.println("\nHas Sword before curse? " + hasSwordBefore);

        // Simulate Enemy Action: Add TWO pending curses
        var curse1 = new Curse(new Shape(1, 1, new boolean[][] { { true } }));
        var curse2 = new Curse(new Shape(1, 1, new boolean[][] { { true } }));

        IO.println("Enemy casts 2 Curses (adds to pending)...");
        hero.addPendingCurse(curse1);
        hero.addPendingCurse(curse2);

        IO.println("Pending curses count: " + hero.getPendingCurses().size());

        // Post-Combat Resolution
        IO.println("Resolving pending curses...");
        var pending = hero.getPendingCurses();

        // Curse 1: ACCEPT (Place at 0,0)
        IO.println("Curse 1: Player chooses ACCEPT at (0,0)");
        boolean placed = backpack.insertCurse(pending.get(0), 0, 0);
        IO.println("Curse 1 placed: " + placed);

        // Curse 2: REFUSE (Take damage)
        IO.println("Curse 2: Player chooses REFUSE");
        hero.refuseCurse();
        IO.println("Hero took damage from refusal. HP: " + hero.hp());

        hero.clearPendingCurses();

        boolean hasSwordAfter = backpack.getEquipments().stream().anyMatch(e -> e.item() instanceof Sword);
        boolean hasCurse = backpack.getEquipments().stream().anyMatch(e -> e.item() instanceof Curse);

        IO.println("Has Sword after curse 1? " + hasSwordAfter + " (Should be false)");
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
