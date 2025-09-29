package GameEngine.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.NoSuchElementException;

/**
 * Class to represent a puzzle that can affect the room and a player has to solve. Puzzle must
 * either be solved with an Item or a password (String)
 */
public class Puzzle extends AbstractPuzzle {

  @JsonIgnore
  private Item solutionItem;
  private String password;

  /**
   * Constructor for Puzzle object.
   *
   * @param targetName    - name of puzzle's target
   * @param solutionName  - name of the solution Item/String
   * @param name          - name of puzzle
   * @param affectsTarget - whether puzzle affects its target
   * @param affectsPlayer - whether puzzle affects the player
   * @param value         - point value returned on completion of puzzle
   * @param description   - String returned when examining puzzle
   * @param active        - whether puzzle is currently active and affecting environment
   * @param effects       - String returned when puzzle is active
   * @param picture       - picture of puzzle for GUI
   */
  public Puzzle(
      @JsonProperty("target") String targetName,
      @JsonProperty("solution") String solutionName,
      @JsonProperty("name") String name,
      @JsonProperty("affects_target") boolean affectsTarget,
      @JsonProperty("affects_player") boolean affectsPlayer,
      @JsonProperty("value") int value,
      @JsonProperty("description") String description,
      @JsonProperty("active") boolean active,
      @JsonProperty("effects") String effects,
      @JsonProperty("picture") String picture) {
    super(name, description, affectsTarget, affectsPlayer, value, active
        , effects, targetName, solutionName, picture);
    // having some trouble here getting target to super
    // probably need to adjust the json
    this.solutionItem = null;
    this.password = null;
  }

  /**
   * Gets the item solution, if
   *
   * @return Item - solution.
   * @throws NoSuchElementException if it is not an item puzzle
   */
  Item getSolution() {
    if (!this.hasPassword()) {
      return this.solutionItem;
    }

    throw new NoSuchElementException("No item associated with this puzzle");
  }

  /**
   * Gets the password String.
   *
   * @return - String - the password solution
   * @throws NoSuchElementException if it is not a password puzzle
   */
  String getPassword() throws NoSuchElementException {
    if (this.hasPassword()) {
      return this.password;
    }

    throw new NoSuchElementException("No password associated with this puzzle");
  }

  /**
   * Gets whether the puzzle has a password.
   *
   * @return - True, if password present
   */
  boolean hasPassword() {
    return this.password != null;
  }

  /**
   * Sets solution to the intended Item.
   *
   * @param solutionItem - Intended new item solution
   * @return - Boolean, true if successful
   * @throws IllegalArgumentException if Item is null
   */
  boolean setSolution(Item solutionItem) throws IllegalArgumentException {
    if (solutionItem == null) {
      throw new IllegalArgumentException("Item must not be null");
    }
    this.setSolutionName(solutionItem);
    this.solutionItem = solutionItem;
    return true;
  }

  /**
   * Sets solution to the given password string.
   *
   * @param password - Intended String solution
   * @return - Boolean, true if successful
   * @throws IllegalArgumentException if password is null
   */
  @JsonIgnore
  boolean setSolution(String password) throws IllegalArgumentException {
    if (password == null) {
      throw new IllegalArgumentException("Password must not be null");
    }
    this.setSolutionName(password);
    this.password = password;
    return true;
  }

  /**
   * Solves the puzzle by using the correct item that matches solutionItem. Sets puzzle to inactive
   * if successful.
   *
   * @param solution - Intended item to solve the puzzle
   * @return - Boolean, true if solved correctly
   */
  boolean solve(Item solution) {
    if (solution == null) {
      throw new IllegalArgumentException("Item cannot be null");
    }

    if (!this.getActive()) {
      return false;
    }

    if (this.hasPassword()) {
      return false;
    }

    if (solution.getName().equalsIgnoreCase(this.getSolutionName())) {
      this.setActive(false);
      return true;
    }

    return false;
  }

  /**
   * Solves the puzzle by providing the correct String that matches the password field. Sets puzzle
   * to inactive if successful.
   *
   * @param password - intended password
   * @return - Boolean, true if solved correctly
   */
  boolean solve(String password) {
    if (password == null) {
      throw new IllegalArgumentException("Password cannot be null");
    }

    if (!this.getActive()) {
      return false;
    }

    if (!this.hasPassword()) {
      return false;
    }

    if (password.equalsIgnoreCase(this.getPassword().replaceAll("'", ""))) {
      this.setActive(false);
      return true;
    }
    return false;
  }
}
