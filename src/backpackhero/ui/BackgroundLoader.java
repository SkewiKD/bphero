package backpackhero.ui;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Objects;

import javax.imageio.ImageIO;

/**
 * Loads and caches background images for different room types and menus.
 * Images are loaded once at initialization and reused throughout the game.
 */
public final class BackgroundLoader {

    private static final String DIR = "src/resources/images/background/";

    private final EnumMap<BackgroundType, BufferedImage> images = new EnumMap<>(BackgroundType.class);

    /**
     * Creates a new BackgroundLoader that loads all background images.
     */
    public BackgroundLoader() {
        images.put(BackgroundType.CORRIDOR, load("corridor.jpg"));
        images.put(BackgroundType.ENEMY, load("enemy.jpg"));
        images.put(BackgroundType.TREASURE, load("treasure.jpg"));
        images.put(BackgroundType.MERCHANT, load("shop.jpg"));
        images.put(BackgroundType.HEALER, load("healer.jpg"));
        images.put(BackgroundType.MAIN_MENU, load("main_menu.jpg"));
        images.put(BackgroundType.DEFEAT, load("defeat.jpg"));
        images.put(BackgroundType.VICTORY, load("victory.jpg"));

    }

    private BufferedImage load(String filename) {
        var path = Path.of(DIR + filename);
        try (var input = Files.newInputStream(path)) {
            return ImageIO.read(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load background: " + path, e);
        }
    }

    /**
     * Gets the background image for specified type.
     * 
     * @param type The background type
     * @return Background image for this type
     */
    public BufferedImage image(BackgroundType type) {
        Objects.requireNonNull(type, "type");
        var img = images.get(type);
        if (img == null) {
            throw new IllegalStateException("Missing background: " + type);
        }
        return img;
    }
}
