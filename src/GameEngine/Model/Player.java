package GameEngine.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;

/**
 * Class to represent Player object. Has a name, health, score and inventory of items
 */
public class Player {

  /**
   * The max weight in units that the player can carry.
   */
  public static final int MAX_CAPACITY = 13;

  @JsonProperty("name")
  private String name;
  @JsonProperty("health")
  private int health;
  @JsonProperty("description")
  private String description;
  //private Weapon currentWeapon;
  @JsonIgnore
  private int score;
  @JsonProperty("carrying_capacity")
  private int carryingCapacity;
  @JsonProperty("inventory")
  private List<Item> inventory;
  @JsonIgnore
  private int currentLoad;


  /**
   * Constructor for Player object.
   *
   * @param name             - Player name
   * @param health           - Player health
   * @param description      - Player description
   * @param score            - Player score
   * @param carryingCapacity - Player's inventory maximum carrying capacity
   * @param inventory        - Player's inventory
   * @param currentLoad      - Current weight of player's items
   */
  public Player(String name, int health, String description, int score, int carryingCapacity,
      List<Item> inventory, int currentLoad) {
    this.name = name;
    this.health = health;
    this.description = description;
    this.score = score;
    this.carryingCapacity = carryingCapacity;
    this.inventory = inventory;
    this.currentLoad = currentLoad;
  }

  // TODO: copy constructor

  /**
   * Empty constructor, default player created when no arguments given.
   */
  public Player() {
    this.name = "Hero";
    this.health = 100;
    this.description = "Hello World";
    this.score = 0;
    this.carryingCapacity = MAX_CAPACITY;
    this.inventory = new ArrayList<>();
    this.currentLoad = 0;
  }

  // signatures of class methods, logic not yet implemented

  String describe() {
    if (description == null) {
      throw new NullPointerException("This player does not have a description");
    }
    return description;
  }

  /**
   * Adds the given additional score to the player score.
   *
   * @param score - additional score to be added
   */
  public void addScore(int score) {
    this.score += score;
  }

  // TODO: This function won't work if player health drops below 0

  /**
   * Changes player health by given increment (between 0 and 100).
   *
   * @param healthChange - increment to change health by
   * @return -
   */
  Boolean updateHealth(int healthChange) {
    if ((this.health + healthChange > 100) || (this.health + healthChange < 0)) {
      return false;
    }
    this.health += healthChange;
    return true;
  }

  /**
   * Remove and return an item from the player's inventory.
   *
   * @param item - Item to be removed
   * @return - Item successfully removed, null if unsuccessful
   */
  public Item removeItem(Item item) {
    if (inventory.contains(item)) {
      currentLoad -= item.getWeight();
      inventory.remove(item);
      // System.out.println("Removed " + item.getName() + ". Remaining weight: " + (carryingCapacity - currentLoad));
      return item;
    } else {
      // System.out.println("Item not found in inventory. Remaining weight: " + (carryingCapacity - currentLoad));
      return null;
    }
  }

  /**
   * Adds an item to the player's inventory (if there is space).
   *
   * @param item - Item to be added
   * @return - A string indicating the success or failure of the operation.
   */
  public String addItem(Item item) {
    if (currentLoad + item.getWeight() > carryingCapacity) {
      return null;
    } else {
      inventory.add(item);
      currentLoad += item.getWeight();
      return "You got the " + item.getName() + ". You could carry " + (carryingCapacity
          - currentLoad) + " more weight.";
    }
  }


  /**
   * Gets the player's name
   *
   * @return player name
   */
  String getName() {
    if (name == null) {
      throw new NullPointerException("This player does not have a name");
    }
    return name;
  }

  /**
   * Concatenate the player's inventory into a string.
   *
   * @return the string representing the player's inventory.
   */
  public String printInventory() {
    StringBuilder output = new StringBuilder();
    for (Item item : inventory) {
      output.append(item.getName()).append(" ").append("\n");
    }
    return output.toString();
  }

  /**
   * Gets the player's current health.
   *
   * @return player health
   */
  public int getHealth() {
    if (health < 0 || health > 100) {
      throw new IllegalStateException("Health must be between 0 and 100");
    }
    return health;
  }

  /**
   * Sets the player's health to a given value between 0 and 100
   *
   * @param health - inteded player health
   */
  public void setHealth(int health) {
    if (health > 100) {
      this.health = 100; // Set health to 100 if it's greater than 100
    } else if (health < 0) {
      this.health = 0; // Set health to 0 if it's less than 0
    } else {
      this.health = health; // Otherwise, set health as is
    }
  }

  /**
   * Gets the current player score.
   *
   * @return - Player score
   */
  public int getScore() {
    return score;
  }

  /**
   * Sets the score to a given positive value.
   *
   * @param score - intended player score
   */
  void setScore(int score) {
    if (score < 0) {
      throw new IllegalArgumentException("Score cannot be negative");
    }
    this.score = score;
  }

  /**
   * Gets the maximum capacity (combined weight of items) a player can carry.
   *
   * @return - carrying capacity
   */
  int getCarryingCapacity() {
    if (carryingCapacity <= 0) {
      throw new IllegalStateException("Carrying capacity must be greater than zero");
    }
    return carryingCapacity;
  }

  /**
   * Gets the player's inventory.
   *
   * @return - List of items in player's inventory
   */
  public List<Item> getInventory() {
    if (inventory == null) {
      throw new IllegalStateException("Inventory has not been initialized");
    }
    return inventory;
  }

  /**
   * Sets the player's inventory given a list of items. Ensures carryingCapacity not exceeded based
   * on total item weight
   *
   * @param inventory - List of items to represent inventory
   */
  void setInventory(List<Item> inventory) {
    int totalWeight = 0;
    for (Item item : inventory) {
      if (item == null) {
        throw new IllegalArgumentException("Inventory cannot contain null items");
      }
      if (item.getName().trim().isEmpty()) {
        throw new IllegalArgumentException("Item name cannot be empty");
      }
      totalWeight += item.getWeight();
    }

    if (totalWeight > carryingCapacity) {
      throw new IllegalArgumentException("Total inventory weight exceeds carrying capacity ("
          + totalWeight + " > " + carryingCapacity + ")");
    }

    this.inventory = inventory;
  }

  /**
   * Searches for an item by name and returns the item if found.
   *
   * @param itemName the name of the item for the search.
   * @return the item found, or null if no match is found.
   */
  public Item getItem(String itemName) {
    for (Item i : inventory) {
      if (i.getName().equalsIgnoreCase(itemName)) {
        return i;
      }
    }
    return null;
  }

  /**
   * Return the text description of the health status.
   *
   * @return the health status string.
   */
  public String getHealthStatus() {
    return HealthStatus.statusFromHealth(health).getText();
  }

  /**
   * Iterates through all items in inventory, adding them to score.
   */
  public void setItemScore() {
    for (Item i : this.inventory) {
      addScore(i.getValue());
    }
  }

  /**
   * Return the text description of the rank.
   *
   * @return the score string
   */
  public String getRank() {
    return Rank.rankFromScore(this.score).getText();
  }

  /**
   * Attempts to return a deep copy of the player.
   *
   * @return a safe, deep copy of this object.
   */
  public Player copy() {
    try {
      ObjectMapper mapper = new ObjectMapper();
      mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
      Player playerCopy = mapper.treeToValue(mapper.valueToTree(this), Player.class);
      for (Item i : playerCopy.getInventory()) {
        playerCopy.removeItem(i);
        playerCopy.addItem(mapper.treeToValue(mapper.valueToTree(i), Item.class));
      }
      return playerCopy;
    } catch (JsonProcessingException e) {
      return this;
    }
  }

}
