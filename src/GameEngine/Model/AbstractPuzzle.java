package GameEngine.Model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Abstract class for shared functionality between monsters and puzzle-based obstacles.
 * Provides common behavior for puzzles, including their effects, solutions, and impact on the game state.
 *
 * @param <T> The type of object representing the puzzle's solution (e.g., Item or String)
 */
public abstract class AbstractPuzzle<T> implements IGameObject {

    // --- Fields ---
    @JsonProperty("target")
    final String targetName;          // Name of the room that the puzzle affects
    @JsonProperty("name")
    private final String name;        // Unique identifier of the puzzle
    private final int value;          // Point value awarded upon solving the puzzle
    private final String description; // Detailed description of the puzzle for the player
    @JsonProperty("affects_target")
    private final boolean affectsTarget; // Indicates if the puzzle alters the room state
    @JsonProperty("affects_player")
    private final boolean affectsPlayer; // Indicates if the puzzle alters player stats (e.g., health)
    private final String effects;     // Message displayed when the puzzle is active
    private final String picture;     // Path to the graphical representation of the puzzle
    @JsonProperty("active")
    private boolean isActive;         // Indicates if the puzzle is currently unsolved (active)
    @JsonProperty("solution")
    private String solutionName;      // Name of the solution to the puzzle (e.g., item name or password)

    /**
     * Main constructor with all parameters explicitly included, uses JSON-parsed information.
     * Initializes the puzzle with all necessary attributes for gameplay.
     *
     * @param name          The unique name of the puzzle
     * @param description   The detailed description of the puzzle to be shown to the player
     * @param affectsTarget Boolean indicating if the puzzle alters the room state
     * @param affectsPlayer Boolean indicating if the puzzle alters player stats (e.g., health)
     * @param value         The point value awarded upon solving the puzzle
     * @param active        Boolean indicating if the puzzle is currently unsolved (active)
     * @param effects       The message returned when the puzzle is active
     * @param targetName    The name of the room that the puzzle affects
     * @param solutionName  The textual representation of the puzzle's solution
     * @param picture       The path to the graphical representation of the puzzle
     */
    public AbstractPuzzle(String name, String description, boolean affectsTarget,
                          boolean affectsPlayer, int value, boolean active, String effects,
                          String targetName, String solutionName, String picture) {
        this.name = name;               // Set the puzzle's name
        this.description = description; // Set the puzzle's description
        this.affectsTarget = affectsTarget; // Set whether the puzzle affects the room
        this.affectsPlayer = affectsPlayer; // Set whether the puzzle affects the player
        this.value = value;             // Set the point value for solving the puzzle
        this.isActive = active;         // Set the active status of the puzzle
        this.effects = effects;         // Set the effects message
        this.targetName = targetName;   // Set the target room name
        this.solutionName = solutionName; // Set the solution name
        this.picture = picture;         // Set the path to the puzzle's image
    }

    /**
     * Retrieves the path to the puzzle's graphical representation.
     *
     * @return The path to the puzzle's picture
     */
    public String getPicture() {
        return picture; // Return the path to the puzzle's image
    }

    /**
     * Generates a description of the puzzle.
     *
     * @return The full description of the puzzle as a string
     * @throws NullPointerException If the description is null
     */
    @Override
    public String describe() {
        if (this.description == null) {
            throw new NullPointerException(this.name + " has no description");
        }
        return this.description; // Return the puzzle's description
    }

    /**
     * Retrieves the identifying name of the puzzle.
     *
     * @return The puzzle's name
     * @throws NullPointerException If the name is null
     */
    @Override
    public String getName() {
        if (this.name == null) {
            throw new NullPointerException("This object has no name");
        }
        return this.name; // Return the unique name of the puzzle
    }

    /**
     * Awards points to the player based on the value of the puzzle.
     *
     * @return The points to be awarded to the player
     */
    public int awardPoints() {
        return this.value; // Return the point value for solving the puzzle
    }

    /**
     * Retrieves the active status of the puzzle.
     *
     * @return True if the puzzle is active (unsolved), false otherwise
     */
    public boolean getActive() {
        return this.isActive; // Return whether the puzzle is currently active
    }

    /**
     * Sets the active status of the puzzle or monster based on its solved status.
     *
     * @param state True to set the puzzle as active, false to set it as inactive
     */
    void setActive(boolean state) {
        isActive = state; // Update the active status of the puzzle
    }

    /**
     * Retrieves the effects message of the puzzle.
     * This message supersedes the room description while the puzzle is active.
     *
     * @return The effects message of the puzzle
     * @throws NullPointerException If the effects message is null
     */
    String getEffects() {
        if (this.effects == null) {
            throw new NullPointerException(this.name + " has no effect");
        }
        return this.effects; // Return the effects message
    }

    /**
     * Retrieves whether the puzzle affects its target room.
     *
     * @return True if the puzzle affects the target room, false otherwise
     */
    boolean getAffectsTarget() {
        return this.affectsTarget; // Return whether the puzzle affects the room
    }

    /**
     * Retrieves whether the puzzle affects the player, typically by reducing health.
     *
     * @return True if the puzzle affects the player, false otherwise
     */
    boolean getAffectsPlayer() {
        return this.affectsPlayer; // Return whether the puzzle affects the player
    }

    /**
     * Retrieves the name of the solution to the puzzle.
     *
     * @return The name of the solution (e.g., an item name or password)
     * @throws NullPointerException If the solution name is null
     */
    String getSolutionName() {
        if (this.solutionName == null) {
            throw new NullPointerException(this.name + " has no solution name");
        }
        return this.solutionName; // Return the name of the solution
    }

    /**
     * Sets the name of the solution based on the provided item or password.
     * Supports solutions as either an Item object or a String password.
     *
     * @param solution The item or password to be used as the new solution
     * @throws IllegalArgumentException If the solution type is not Item or String, or if the solution is null
     * @throws NullPointerException If the item name or password is null
     */
    void setSolutionName(T solution) throws IllegalArgumentException, NullPointerException {
        if (solution == null) {
            throw new IllegalArgumentException("Solution must not be null");
        }
        // Handle Item-based solutions
        if (solution.getClass().equals(Item.class)) {
            try {
                this.solutionName = ((Item) solution).getName();
            } catch (NullPointerException e) {
                throw new NullPointerException("Item name is null");
            }
        }
        // Handle String-based solutions (passwords)
        else if (solution.getClass().equals(String.class)) {
            try {
                this.solutionName = ((String) solution);
            } catch (NullPointerException e1) {
                throw new NullPointerException("Password name is null");
            }
        }
        // Invalid solution type
        else {
            throw new IllegalArgumentException("No valid solution given");
        }
    }
}