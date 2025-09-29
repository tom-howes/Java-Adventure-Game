package GameEngine.Model;

/**
 * Enumeration to represent player energy status based on health points.
 * Maps health ranges to descriptive statuses for display in the game.
 */
public enum HealthStatus {
    HEALTHY(75, 100, "You are wide awake."),  // Status for health between 75 and 100
    GOOD(50, 74, "You feel ok."),            // Status for health between 50 and 74
    TIRED(25, 49, "You are tired."),         // Status for health between 25 and 49
    EXHAUSTED(1, 24, "You are exhausted."),  // Status for health between 1 and 24
    ASLEEP(-100, 0, "You have passed out."); // Status for health 0 or below

    // --- Fields ---
    private final String text; // Textual description of the health status
    private final int min;    // Minimum health threshold for this status
    private final int max;    // Maximum health threshold for this status

    /**
     * Constructor for player health status.
     * Defines the health range and description for each status.
     *
     * @param min  The minimum health threshold for this status
     * @param max  The maximum health threshold for this status
     * @param text The text description to be displayed for this health status
     */
    HealthStatus(int min, int max, String text) {
        this.text = text; // Set the description text
        this.min = min;   // Set the minimum health threshold
        this.max = max;   // Set the maximum health threshold
    }

    /**
     * Calculates and returns the player's current health status based on their health points.
     * Returns the ASLEEP status if health is outside defined ranges (e.g., negative values).
     *
     * @param health The player's current health points
     * @return The corresponding HealthStatus enum value for the given health
     */
    public static HealthStatus statusFromHealth(int health) {
        // Iterate through all health statuses
        for (HealthStatus healthStatus : HealthStatus.values()) {
            // Check if the player's health falls within the status range
            if (healthStatus.min <= health && healthStatus.max >= health) {
                return healthStatus; // Return the matching status
            }
        }
        return ASLEEP; // Default to ASLEEP for health <= 0 or out of range
    }

    /**
     * Retrieves the textual description of the health status.
     *
     * @return The text description of the health status
     */
    public String getText() {
        return text; // Return the description of the health status
    }
}