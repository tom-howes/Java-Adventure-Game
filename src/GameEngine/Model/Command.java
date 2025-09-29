package GameEngine.Model;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Enumeration to represent a list of commands the player can input to the console.
 * Each command can have multiple aliases for flexibility in user input.
 */
public enum Command {
    NORTH("N", "North"),         // Command to move north
    SOUTH("S", "South"),         // Command to move south
    EAST("E", "East"),           // Command to move east
    WEST("W", "West"),           // Command to move west
    EXAMINE("Look", "Examine", "L", "X"), // Command to examine objects or surroundings
    INVENTORY("I", "Inventory", "Inv"),   // Command to view player's inventory
    TAKE("T", "Take", "Get", "G"),        // Command to take an item
    USE("U", "Use"),                      // Command to use an item
    DROP("D", "Drop"),                    // Command to drop an item
    ANSWER("A", "Answer", "Say"),         // Command to answer a puzzle
    SAVE("Save"),                         // Command to save the game state
    QUIT("Q", "Quit", "Exit", "E"),       // Command to quit the game
    LOAD("Load", "Restore");              // Command to load a saved game state

    // --- Fields ---
    private final ArrayList<String> aliases; // List of equivalent command aliases

    /**
     * Constructor to aggregate aliases into an ArrayList.
     * Initializes the command with a list of acceptable aliases for user input.
     *
     * @param aliases The list of equivalent command strings (e.g., "N", "North" for NORTH)
     */
    Command(String... aliases) {
        this.aliases = new ArrayList<>(Arrays.asList(aliases)); // Convert varargs to ArrayList
    }

    /**
     * Checks if a string matches any alias of a command (case-insensitive).
     * Returns the corresponding Command enum if a match is found, or null if no match exists.
     *
     * @param alias The string to compare against command aliases
     * @return The matching Command enum, or null if no match is found
     */
    public static Command fromAlias(String alias) {
        // Iterate through each command in the enum
        for (Command command : Command.values()) {
            // Check if the input string matches any alias (case-insensitive)
            if (command.aliases.stream().anyMatch(alias::equalsIgnoreCase)) {
                return command; // Return the matching command
            }
        }
        return null; // No match found
    }
}