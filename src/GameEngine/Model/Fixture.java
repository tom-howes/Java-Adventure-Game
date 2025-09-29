package GameEngine.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Class to represent a fixture, a permanent object in a room that cannot be moved.
 * Extends AbstractItem to inherit common item properties, with additional attributes for puzzles and states.
 */
public class Fixture extends AbstractItem {

    // --- Fields ---
    // TODO: Add fields for states, special effects, and puzzle or remove them from Class Diagram
    @JsonProperty("puzzle")
    private final String puzzleName;  // Name of the puzzle associated with this fixture
    @JsonProperty("state")
    private final String statesName;  // Placeholder for JSON storage of fixture states (not implemented)

    /**
     * Constructor for creating a fixture from JSON import.
     * Initializes the fixture with all necessary attributes, including inherited item properties.
     *
     * @param name        The unique name of the fixture
     * @param description A detailed description of the fixture to be shown to the player
     * @param weight      The weight of the fixture (though it cannot be moved)
     * @param picture     The path to the graphical representation of the fixture
     * @param states      The name of the states (placeholder for future implementation)
     * @param puzzleName  The name of the puzzle associated with this fixture
     */
    public Fixture(
            @JsonProperty("name") String name,
            @JsonProperty("description") String description,
            @JsonProperty("weight") int weight,
            @JsonProperty("picture") String picture,
            @JsonProperty("states") String states,
            @JsonProperty("puzzle") String puzzleName) {
        super(name, description, weight, picture); // Initialize parent class (AbstractItem)
        this.puzzleName = puzzleName;              // Set the associated puzzle name
        this.statesName = states;                  // Set the states name (placeholder)
    }

    /**
     * Default constructor for a fixture.
     * Sets puzzleName and statesName to null, suitable for the purposes of HW 8.
     */
    public Fixture() {
        super();                    // Call the default constructor of AbstractItem
        this.puzzleName = null;     // Initialize puzzle name as null
        this.statesName = null;     // Initialize states name as null
    }

    /**
     * Retrieves the name of the states associated with this fixture.
     * Currently a placeholder for future implementation.
     *
     * @return The name of the states, or null if not set
     */
    @JsonIgnore
    public String getStatesName() {
        return statesName; // Return the states name
    }

    /**
     * Retrieves the name of the puzzle associated with this fixture.
     *
     * @return The name of the puzzle, or null if not set
     */
    @JsonIgnore
    public String getPuzzleName() {
        return puzzleName; // Return the puzzle name
    }

    /**
     * Returns a string representation of the fixture.
     *
     * @return The name of the fixture as a string
     */
    @Override
    public String toString() {
        return this.getName(); // Return the fixture's name
    }
}