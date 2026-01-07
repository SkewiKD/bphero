package backpackhero.model.item;

import backpackhero.model.Combat;
import backpackhero.model.Hero;
import backpackhero.model.Shape;

public record Key() implements Item {

    @Override
    public boolean isUsable() {
        return false;
    }

    @Override
    public Shape getShape() {
        return new Shape(1, 1, new boolean[][] {
                { true }
        });
    }

    @Override
    public int getEnergyCost() {
        return 0;
    }

    @Override
    public String getName() {
        return "Key";
    }

    @Override
    public boolean execute(Combat combat, Hero hero) {
        return false;
    }

    @Override
    public boolean canRotate() {
        return false;
    }

    @Override
    public boolean isKey() {
        return true;
    }

    @Override
    public String getShortStats() {
        return "";
    }

    @Override
    public int getSellPrice() {
        return 0;
    }
}
