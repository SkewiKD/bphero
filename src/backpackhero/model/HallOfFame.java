package backpackhero.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Manages the Hall of Fame - a persistent leaderboard of top scores.
 * Stores up to 3 entries, sorted by score (descending).
 * Uses java.nio.file for I/O operations.
 */
public final class HallOfFame {

    private static final int MAX_ENTRIES = 10;
    private static final Path DEFAULT_PATH = Path.of("halloffame.txt");

    private final List<ScoreEntry> entries;

    private static final Comparator<ScoreEntry> ORDER = (a, b) -> Integer.compare(b.score(), a.score());

    private HallOfFame(List<ScoreEntry> entries) {
        this.entries = new ArrayList<>(entries);
        this.entries.sort(ORDER);
        trimToMax();
    }

    /**
     * Creates an empty Hall of Fame.
     */
    public HallOfFame() {
        this.entries = new ArrayList<>();
    }

    /**
     * Loads the Hall of Fame from the default file.
     * Returns empty HallOfFame if file doesn't exist or is unreadable.
     *
     * @return loaded HallOfFame
     */
    public static HallOfFame load() {
        return load(DEFAULT_PATH);
    }

    /**
     * Loads the Hall of Fame from the specified file.
     * Returns empty HallOfFame if file doesn't exist or is unreadable.
     *
     * @param path file path to load from
     * @return loaded HallOfFame
     */
    public static HallOfFame load(Path path) {
        Objects.requireNonNull(path, "path");
        if (!Files.exists(path)) {
            return new HallOfFame();
        }
        try {
            var lines = Files.readAllLines(path);
            var entries = new ArrayList<ScoreEntry>();
            for (var line : lines) {
                if (line.isBlank())
                    continue;
                var entry = ScoreEntry.fromCSV(line);
                if (entry != null) {
                    entries.add(entry);
                }
            }
            return new HallOfFame(entries);
        } catch (IOException e) {
            return new HallOfFame();
        }
    }

    /**
     * Saves the Hall of Fame to the default file.
     */
    public void save() {
        save(DEFAULT_PATH);
    }

    /**
     * Saves the Hall of Fame to the specified file.
     *
     * @param path file path to save to
     */
    public void save(Path path) {
        Objects.requireNonNull(path, "path");
        try {
            var lines = new ArrayList<String>();
            for (var entry : entries) {
                lines.add(entry.toCSV());
            }
            Files.write(path, lines);
        } catch (IOException e) {
            // Silently fail - file writing is best-effort
        }
    }

    /**
     * Adds a new score to the Hall of Fame.
     * The entry is inserted in sorted order and the list is trimmed to MAX_ENTRIES.
     *
     * @param score the score to add
     */
    public void addScore(int score) {
        entries.add(new ScoreEntry(score));
        entries.sort(ORDER);
        trimToMax();
    }

    /**
     * Returns the top N entries.
     *
     * @param n number of entries to return
     * @return list of top N entries (may be fewer if not enough entries)
     */
    public List<ScoreEntry> top(int n) {
        int count = Math.min(n, entries.size());
        return List.copyOf(entries.subList(0, count));
    }

    /**
     * Returns all entries.
     *
     * @return unmodifiable list of all entries
     */
    public List<ScoreEntry> getEntries() {
        return List.copyOf(entries);
    }

    /**
     * Checks if a score would make it into the top 10.
     *
     * @param score the score to check
     * @return true if the score qualifies for the Hall of Fame
     */
    public boolean qualifies(int score) {
        if (entries.size() < MAX_ENTRIES) {
            return true;
        }
        return score > entries.get(entries.size() - 1).score();
    }

    private void trimToMax() {
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(entries.size() - 1);
        }
    }
}
