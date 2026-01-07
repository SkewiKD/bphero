package backpackhero.ui;

import java.awt.Color;
import com.github.forax.zen.Application;
import com.github.forax.zen.ApplicationContext;

import backpackhero.model.HallOfFame;

import backpackhero.ui.menu.MainMenuView;
import backpackhero.ui.menu.GameOverView;
import backpackhero.ui.menu.VictoryView;
import backpackhero.ui.menu.HallOfFameView;

/**
 * Main application class for the Backpack Hero game.
 * Initializes the game and handles the main loop.
 */
public class App {

    /** Background images for all room types and menus */
    private static final BackgroundLoader BACKGROUNDS = new BackgroundLoader();

    /**
     * Application entry point.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        Application.run(Color.BLACK, App::floorGame);
    }

    /**
     * Gets the background loader for accessing room background images.
     *
     * @return background loader instance
     */
    public static BackgroundLoader getBackgrounds() {
        return BACKGROUNDS;
    }

    private static void floorGame(ApplicationContext context) {
        var screenInfo = context.getScreenInfo();
        var margin = 50;
        var availW = screenInfo.width() - 2 * margin;
        var availH = screenInfo.height() - 2 * margin;

        // Main menu loop
        while (true) {
            var menuResult = MainMenuView.show(context);
            if (menuResult == Result.QUIT) {
                context.dispose();
                return;
            }
            if (menuResult == Result.HALL_OF_FAME) {
                HallOfFameView.show(context);
                continue; // Return to menu after viewing Hall of Fame
            }

            // Start a new game
            var gameResult = GameController.runGame(context, margin, availW, availH);

            // Save score to Hall of Fame
            if (gameResult.result() == Result.VICTORY || gameResult.result() == Result.HERO_DIED) {
                var hallOfFame = HallOfFame.load();
                hallOfFame.addScore(gameResult.score());
                hallOfFame.save();
            }

            // Handle game result
            switch (gameResult.result()) {
                case VICTORY -> {
                    var victoryResult = VictoryView.show(context, gameResult.score());
                    if (victoryResult == Result.QUIT) {
                        context.dispose();
                        return;
                    }
                    // Otherwise return to menu
                }
                case HERO_DIED -> {
                    var gameOverResult = GameOverView.show(context, gameResult.score());
                    if (gameOverResult == Result.QUIT) {
                        context.dispose();
                        return;
                    }
                    // Otherwise return to menu
                }
                case QUIT -> {
                    context.dispose();
                    return;
                }
                default -> {
                    /* continue to menu */ }
            }
        }
    }

}
