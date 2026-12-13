package rushhour.model;

/**
 * The fixed axis along which a vehicle can slide.
 */
public enum Orientation {
    HORIZONTAL,
    VERTICAL;

    /**
     * Converts the editor notation (H or V) to an orientation.
     *
     * @param text "H" or "V", case-insensitive
     * @return the matching orientation
     * @throws IllegalArgumentException if the text is neither H nor V
     */
    public static Orientation fromString(String text) {
        return switch (text.toUpperCase()) {
            case "H" -> HORIZONTAL;
            case "V" -> VERTICAL;
            default -> throw new IllegalArgumentException("Orientation must be H or V: " + text);
        };
    }
}
