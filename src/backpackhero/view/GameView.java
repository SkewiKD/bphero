package backpackhero.view;

import backpackhero.model.Game;

/**
 * Interface defining display methods and user input reading.
 */
public interface GameView {
    
    /**
     * Displays the current game state.
     */
    void displayGame(Game game);
    
    /**
     * Displays the dungeon map.
     */
    void displayMap(Game game);
    
    /**
     * Displays combat information.
     */
    void displayCombat(Game game);
    
    /**
     * Displays the hero's backpack.
     */
    void displayBackpack(Game game);
    
    /**
     * Displays the merchant shop.
     */
    void displayMerchant(Game game);
    
    /**
     * Displays the healer.
     */
    void displayHealer(Game game);
    
    /**
     * Reads user input.
     * @return user command
     */
    String readInput();
    
    /**
     * Displays a message to the user.
     */
    void displayMessage(String message);
}
