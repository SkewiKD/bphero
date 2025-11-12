package backpackhero.model;

/**
 * Model's central class: contains the hero, the backpack, the dungeon 
 * and current state (exploration/combat/buy/heal/looking backpack).
 */
public class Game {
    private Hero hero;
    private Dungeon dungeon;
    private Combat currentCombat;
    private GameState state;
    
    public Game() {
        this.hero = new Hero();
        this.dungeon = new Dungeon(3); // 3 floors for Phase 1
        this.state = GameState.EXPLORATION;
    }
    
    public void startCombat(Room room) {
        if (room.getEnemies().isEmpty()) {
            return;
        }
        
        currentCombat = new Combat(hero, room.getEnemies());
        currentCombat.startCombat();
        state = GameState.COMBAT;
    }
    
    public void endCombat() {
        if (currentCombat != null && currentCombat.isVictory()) {
            // Award XP
            for (var enemy : currentCombat.getEnemies()) {
                hero.addExperience(enemy.getXpReward());
            }
            // Award treasure (to be implemented)
        }
        
        currentCombat = null;
        state = GameState.EXPLORATION;
    }
    
    public void enterMerchant() {
        state = GameState.MERCHANT;
    }
    
    public void enterHealer() {
        state = GameState.HEALER;
    }
    
    public void openBackpack() {
        state = GameState.BACKPACK_VIEW;
    }
    
    public void closeBackpack() {
        state = GameState.EXPLORATION;
    }
    
    public boolean goToNextFloor() {
        if (dungeon.goToNextFloor()) {
            state = GameState.EXPLORATION;
            return true;
        }
        return false;
    }
    
    public boolean isGameOver() {
        return !hero.isAlive();
    }
    
    public boolean isGameWon() {
        return dungeon.isLastFloor() && 
               dungeon.getCurrentFloor().getCurrentRoom().getType() == RoomType.EXIT;
    }
    
    public Hero getHero() {
        return hero;
    }
    
    public Dungeon getDungeon() {
        return dungeon;
    }
    
    public Combat getCurrentCombat() {
        return currentCombat;
    }
    
    public GameState getState() {
        return state;
    }
}
