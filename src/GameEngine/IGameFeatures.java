package GameEngine;

/**
 * A list of game features that must be implemented for a view or controller to be compliant
 * with the game engine architecture.
 * Defines core gameplay actions such as movement, item interaction, puzzle-solving, and game state management.
 */
public interface IGameFeatures {

  /**
   * Attempts to move the player in a specified direction.
   * Accepts full cardinal directions (North, South, East, West) or their initials (N, S, E, W).
   *
   * @param direction The cardinal direction to move to (e.g., "North", "N")
   */
  void attemptMove(String direction); // Initiates player movement in the specified direction

  /**
   * Attempts to add an item to the player's inventory.
   * The item must be present in the current room to be picked up.
   *
   * @param target The name of the item to attempt to get
   */
  void attemptGetItem(String target); // Adds the named item to the player's inventory if possible

  /**
   * Attempts to drop an item from the player's inventory into the current room.
   * The dropped item becomes part of the room's inventory.
   *
   * @param target The name of the item to be dropped
   */
  void attemptDropItem(String target); // Drops the named item into the current room

  /**
   * Attempts to use an item on a game object by name.
   * Interacts with all valid IGameObjects in the room, serving as the primary method to solve puzzles
   * and defeat monsters.
   *
   * @param target The name of the item to use
   */
  void use(String target); // Uses the named item to interact with game objects

  /**
   * Attempts to solve a puzzle that requires a text-based solution.
   * Submits the provided password to resolve the puzzle.
   *
   * @param password The password to attempt
   */
  void answer(String password); // Submits a password to solve a puzzle

  /**
   * Saves the current game state to a valid restore point.
   * Typically saves the state to a JSON file for persistence.
   */
  void saveGame(); // Persists the current game state for later restoration

  /**
   * Restores a previously saved game state.
   * The format must match the structure used by saveGame.
   */
  void loadGame(); // Restores the game state from a previous save
}