package GameEngine.Viewer;

import GameEngine.Model.Player;
import GameEngine.Model.Room;
import java.awt.event.ActionListener;

/**
 * Contract for a graphical viewer of a text-based RPG.
 * Defines methods for updating and displaying the game state in a user interface.
 */
public interface IGameViewer {

  /**
   * Sets up listener hooks for the UI elements of the viewer.
   *
   * @param actionListener The game controller to handle user interactions
   */
  void setListeners(ActionListener actionListener); // Links UI components to game controller

  /**
   * Updates the player's score in the UI.
   *
   * @param newScore The score to display
   */
  void updateScore(int newScore); // Refreshes the score display with the new value

  /**
   * Updates the UI with the current room's information.
   *
   * @param room A safe copy of the current room the player is in
   */
  void updateRoom(Room room); // Reflects room changes like description, items, and objects

  /**
   * Updates the UI with the current player's information.
   *
   * @param player A safe copy of the game's player data
   */
  void updatePlayer(Player player); // Updates player stats, inventory, and health status

  /**
   * Displays a message to the user about the outcome of an action.
   * Provides feedback on actions such as success, failure, or game state changes.
   *
   * @param message A text description of the action's outcome
   */
  void updateMessage(String message); // Shows feedback in a dialog or text area

  /**
   * Displays the viewer window after initialization.
   * Makes the UI visible to the user to start interacting with the game.
   */
  void display(); // Renders the game window

  /**
   * Appends secondary information to the UI for the user.
   * Useful for displaying updates like incoming damage, hints, or additional context.
   *
   * @param msg The message to be appended
   */
  void appendMessage(String msg); // Adds supplementary messages to the description area
}