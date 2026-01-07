package backpackhero.ui.room;

import com.github.forax.zen.ApplicationContext;

import backpackhero.model.Combat;
import backpackhero.model.Floor;
import backpackhero.model.Hero;
import backpackhero.ui.Result;
import backpackhero.ui.GameController;
import java.util.Objects;

public class RoomHandler {
    public static Result handleLockedGate(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(floor, "floor");
        Objects.requireNonNull(view, "view");
        Objects.requireNonNull(hero, "hero");
        if (hero.hasKey()) {
            hero.consumeKey();
            floor.unlockGate();
            FloorView.draw(context, floor, view);
        }
        return Result.CONTINUE;
    }

    public static Result handleTreasure(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(floor, "floor");
        Objects.requireNonNull(view, "view");
        Objects.requireNonNull(hero, "hero");
        var res = TreasureView.treasureLoop(context, hero, floor.getCurrentRoom());
        if (res == Result.QUIT) {
            return Result.QUIT;
        }
        FloorView.draw(context, floor, view);
        return Result.CONTINUE;
    }

    public static Result handleMerchant(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(floor, "floor");
        Objects.requireNonNull(view, "view");
        Objects.requireNonNull(hero, "hero");
        var res = MerchantView.merchantLoop(context, hero, floor.getCurrentRoom());
        if (res == Result.QUIT) {
            return Result.QUIT;
        }
        FloorView.draw(context, floor, view);
        return Result.CONTINUE;
    }

    public static Result handleHealer(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(floor, "floor");
        Objects.requireNonNull(view, "view");
        Objects.requireNonNull(hero, "hero");
        var res = HealerView.healerLoop(context, hero);
        if (res == Result.QUIT) {
            return Result.QUIT;
        }
        FloorView.draw(context, floor, view);
        return Result.CONTINUE;
    }

    public static Result handleCombat(ApplicationContext context, Floor floor, FloorView view, Hero hero) {
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(floor, "floor");
        Objects.requireNonNull(view, "view");
        Objects.requireNonNull(hero, "hero");
        // Spawn enemies based on floor level
        var enemies = GameController.spawnEnemiesForFloor(floor.getFloorNumber());
        var combat = new Combat(hero, enemies);

        if (!CombatView.combatLoop(context, combat)) {
            return Result.QUIT;
        }

        if (!hero.isAlive()) {
            return Result.HERO_DIED;
        }

        hero.clearStatusEffects();
        return GameController.handlePostCombat(context, floor, view, hero);
    }
}
