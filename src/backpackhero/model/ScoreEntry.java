package backpackhero.model;

import java.util.Objects;

/**
 * Represents one score entry in the Hall of Fame.
 *
 * @param score score achieved
 */
public record ScoreEntry(int score) {

    public ScoreEntry {
        if (score < 0) {
            throw new IllegalArgumentException("score must be >= 0");
        }
    }

    public String toCSV() {
        return String.valueOf(score);
    }

    public static ScoreEntry fromCSV(String line) {
        Objects.requireNonNull(line, "line");
        if (line.isBlank()) {
            return null;
        }
        try {
            var parsedScore = Integer.parseInt(line.trim());
            return new ScoreEntry(parsedScore);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
