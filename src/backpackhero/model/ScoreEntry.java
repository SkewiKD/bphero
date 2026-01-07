package backpackhero.model;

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
        if (line == null || line.isBlank()) {
            return null;
        }
        try {
            int score = Integer.parseInt(line.trim());
            return new ScoreEntry(score);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
