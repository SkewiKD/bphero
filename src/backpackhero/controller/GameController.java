package backpackhero.controller;

import backpackhero.model.Game;
import backpackhero.view.GameView;

/**
 * Game controller managing game loop and user input.
 */
public class GameController {
    private Game game;
    private GameView view;
    private boolean running;
    
    public GameController(Game game, GameView view) {
        this.game = game;
        this.view = view;
        this.running = false;
    }
    
    public void startGame() {
        running = true;
        
        while (running) {
            view.displayGame(game);
            
            if (game.isGameOver()) {
                view.displayMessage("Game Over!");
                break;
            }
            
            if (game.isGameWon()) {
                view.displayMessage("You won!");
                break;
            }
            
            String input = view.readInput();
            handleInput(input);
        }
    }
    
    public void handleInput(String input) {
        if (input == null || input.trim().isEmpty()) {
            return;
        }
        
        input = input.trim().toLowerCase();
        
        switch (game.getState()) {
            case EXPLORATION -> handleExplorationInput(input);
            case COMBAT -> handleCombatInput(input);
            case MERCHANT -> handleMerchantInput(input);
            case HEALER -> handleHealerInput(input);
            case BACKPACK_VIEW -> handleBackpackInput(input);
        }
    }
    
    private void handleExplorationInput(String input) {
        String[] parts = input.split("\\s+");
        
        switch (parts[0]) {
            case "move", "go" -> {
                if (parts.length >= 3) {
                    try {
                        int row = Integer.parseInt(parts[1]);
                        int col = Integer.parseInt(parts[2]);
                        game.getDungeon().getCurrentFloor().moveToRoom(row, col);
                    } catch (NumberFormatException e) {
                        view.displayMessage("Invalid coordinates");
                    }
                }
            }
            case "backpack", "bag" -> game.openBackpack();
            case "map" -> view.displayMap(game);
            case "quit", "exit" -> running = false;
        }
    }
    
    private void handleCombatInput(String input) {
        // Combat action handling
        if (input.equals("end turn")) {
            if (game.getCurrentCombat() != null) {
                game.getCurrentCombat().endHeroTurn();
                
                if (game.getCurrentCombat().isCombatEnded()) {
                    game.endCombat();
                }
            }
        }
    }
    
    private void handleMerchantInput(String input) {
        if (input.equals("leave")) {
            game.closeBackpack();
        }
    }
    
    private void handleHealerInput(String input) {
        if (input.equals("leave")) {
            game.closeBackpack();
        }
    }
    
    private void handleBackpackInput(String input) {
        if (input.equals("close")) {
            game.closeBackpack();
        }
    }
    
    public void stopGame() {
        running = false;
    }
}
