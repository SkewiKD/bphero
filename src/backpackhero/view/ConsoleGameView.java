package backpackhero.view;

import backpackhero.model.Game;
import java.util.Scanner;

/**
 * Console implementation of GameView.
 */
public class ConsoleGameView implements GameView {
    private Scanner scanner;
    
    public ConsoleGameView() {
        this.scanner = new Scanner(System.in);
    }
    
    @Override
    public void displayGame(Game game) {
        System.out.println("=== Backpack Hero ===");
        System.out.println("State: " + game.getState());
        System.out.println("HP: " + game.getHero().getCurrentHp() + "/" + game.getHero().getMaxHp());
        System.out.println("Level: " + game.getHero().getLevel());
        System.out.println("Gold: " + game.getHero().getGold());
    }
    
    @Override
    public void displayMap(Game game) {
        System.out.println("=== Dungeon Map ===");
        // Display map implementation
    }
    
    @Override
    public void displayCombat(Game game) {
        System.out.println("=== Combat ===");
        // Display combat implementation
    }
    
    @Override
    public void displayBackpack(Game game) {
        System.out.println("=== Backpack ===");
        // Display backpack implementation
    }
    
    @Override
    public void displayMerchant(Game game) {
        System.out.println("=== Merchant ===");
    }
    
    @Override
    public void displayHealer(Game game) {
        System.out.println("=== Healer ===");
    }
    
    @Override
    public String readInput() {
        System.out.print("> ");
        return scanner.nextLine();
    }
    
    @Override
    public void displayMessage(String message) {
        System.out.println(message);
    }
}
