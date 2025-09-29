package GameEngine.Model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Abstract class that describes an inanimate object in the game.
 * Items are used in specific contexts determined by puzzles, providing hints through their descriptions
 * and contributing to the player's score with points.
 */
public abstract class AbstractItem implements IGameObject {

    // --- Fields ---
    @JsonProperty("name")
    private final String name;         // Unique identifier of the item
    @JsonProperty("weight")
    private final int weight;          // Weight of the item, used for inventory management
    @JsonProperty("picture")
    private final String picture;      // Path to the graphical representation of the item
    @JsonProperty("description")
    private String description;        // Detailed description of the item for the player

    /**
     * Default parameterless constructor.
     * Initializes fields with default values, setting picture to an empty string as graphics are not implemented.
     */
    public AbstractItem() {
        this.picture = "";    // Default to empty string for graphics placeholder
        this.name = "";       // Default name to empty string
        this.weight = 0;      // Default weight to 0
        this.description = ""; // Initialize description as empty
    }

    /**
     * Constructor for creating items from JSON import.
     * Initializes all fields with provided values for use in the game.
     *
     * @param name        The unique name of the item
     * @param description A detailed description of the item to be served to the player
     * @param weight      The weight of the item, used for inventory constraints
     * @param picture     The path to the graphical representation of the item
     */
    public AbstractItem(String name, String description, int weight, String picture) {
        this.name = name;           // Set the item's name
        this.description = description; // Set the item's description
        this.weight = weight;       // Set the item's weight
        this.picture = picture;     // Set the path to the item's image
    }

    /**
     * Generates a description of the item.
     *
     * @return The full description of the item as a string
     */
    public String describe() {
        return description; // Return the item's description
    }

    /**
     * Retrieves the identifying name of the item.
     *
     * @return The item's name
     */
    public String getName() {
        return name; // Return the unique name of the item
    }

    /**
     * Retrieves the path to the item's graphical representation.
     *
     * @return The path to the item's picture
     */
    public String getPicture() {
        return picture; // Return the path to the item's image
    }

    /**
     * Retrieves the weight of the item.
     *
     * @return The weight of the item
     */
    public int getWeight() {
        return weight; // Return the weight of the item
    }
}