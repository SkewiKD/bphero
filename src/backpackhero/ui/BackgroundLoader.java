package backpackhero.ui;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import javax.imageio.ImageIO;

/**
 * Loads and caches background images for different room types.
 * Images are loaded once at initialization and reused throughout the game.
 */
public final class BackgroundLoader {

    private final BufferedImage[] backgrounds;

    /**
     * Creates a new BackgroundLoader that will retrieve images from files.
     * Order must follow RoomType enum: CORRIDOR, ENEMY, TREASURE, MERCHANT, HEALER
     * 
     * @param dir  Directory name where the files are located.
     * @param pics File names for the backgrounds in RoomType order.
     */
    public BackgroundLoader(String dir, String... pics) {
        Objects.requireNonNull(pics);

        backgrounds = new BufferedImage[pics.length];
        for (int i = 0; i < pics.length; i++) {
            setImage(i, dir, pics[i]);
        }
    }

    /**
     * Retrieve a new image from a file and stores it into dedicated array.
     * 
     * @param index     Position in the array.
     * @param dirPath   Directory name.
     * @param imagePath File name.
     */
    private void setImage(int index, String dirPath, String imagePath) {
        Objects.requireNonNull(dirPath);
        Objects.requireNonNull(imagePath);
        var path = Path.of(dirPath + "/" + imagePath);
        try (var input = Files.newInputStream(path)) {
            backgrounds[index] = ImageIO.read(input);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Gets the background image at specified index.
     * 
     * @param i Index of the background (corresponds to RoomType.ordinal())
     * @return Background image at this index.
     */
    public BufferedImage image(int i) {
        Objects.checkIndex(i, backgrounds.length);
        return backgrounds[i];
    }
}
