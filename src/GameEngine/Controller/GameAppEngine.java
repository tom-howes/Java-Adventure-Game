package GameEngine.Controller;

import static GameEngine.Model.Command.*;

import GameEngine.IGameFeatures;
import GameEngine.Viewer.IGameViewer;
import java.awt.event.MouseEvent;
import javax.swing.JFrame;

import GameEngine.Model.AbstractItem;
import GameEngine.Model.Command;
import GameEngine.Model.Fixture;
import GameEngine.Model.IGameObject;
import GameEngine.Model.Item;
import GameEngine.Model.JsonParser;
import GameEngine.Model.Monster;
import GameEngine.Model.Player;
import GameEngine.Model.Puzzle;
import GameEngine.Model.Room;
import com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.w3c.dom.events.Event;

/**
 * Main entrypoint for controlling the game engine model.
 */
public class GameAppEngine implements ActionListener, IGameFeatures {

  // These fields are required to save the game state.
  public Player player;
  // The array of rooms, in which game objects are stored.
  private ArrayList<Room> rooms;
  // Fields related to the game-state processing.
  @JsonIgnore
  private boolean exitFlag = false;
  @JsonIgnore
  private Room currentRoom;
  @JsonIgnore
  private final Appendable outputStream;
  @JsonIgnore
  private final Readable inputStream;
  @JsonIgnore
  private final Scanner scanner;
  @JsonIgnore
  private final String fileName;
  @JsonIgnore
  private String latestMessage;

  // The following arrays are primarily used for JSON serialization.
  // They are the same Objects distributed throughout the rooms, by identity, not copies.
  private ArrayList<Fixture> fixtures;
  private ArrayList<Monster> monsters;
  private ArrayList<Puzzle> puzzles;
  private ArrayList<Item> items;
  private String name;
  private String version;

  // The optional view
  @JsonIgnore
  private IGameViewer view;

  // An instance of JsonParser to handle loading and saving.
  @JsonIgnore
  private JsonParser jp;

  /**
   * Basic constructor for GameEngineApp Takes a JSON file name and processes the data into game
   * objects.
   *
   * @param fileName the name of the file to be read and imported.
   * @throws IOException if there was a formatting issue with the JSON file.
   */
  public GameAppEngine(String fileName, Readable r, Appendable o) throws IOException {
    //jp = new JsonParser(fileName);
    this.fileName = fileName;
    loadFromJson(this.fileName);
    jp.objectMapper.setVisibility(PropertyAccessor.FIELD, Visibility.ANY);

    // Set default output.
    outputStream = o;
    inputStream = r;
    scanner = new Scanner(inputStream);

    // Set starting room
    currentRoom = rooms.getFirst();

    // We don't use the player's name in this version.
    player = new Player();
  }

  /**
   * Loads the game scenario from a JSON file.
   *
   * @throws IOException if the JSON file has an incompatible format.
   */
  private void loadFromJson(String fileName) throws IOException {
    jp = new JsonParser(fileName);
    jp.objectMapper.setVisibility(PropertyAccessor.FIELD, Visibility.ANY);

    // Load the objects with no children.
    fixtures = jp.importFixtures();
    monsters = jp.importMonsters();
    puzzles = jp.importPuzzles();
    items = jp.importItems();

    // Load the rooms and populate the rooms with their contained objects.
    rooms = jp.importRooms(monsters, items, fixtures, puzzles);

    // Load the player if a save is being resumed.
    player = jp.importPlayer();

    name = jp.getScenarioName();
    version = jp.getVersion();

    // Load the current room if one is saved.
    int roomCheck = jp.getCurrentRoom();
    if (roomCheck >= 0) {
      for(Room r : rooms) {
        if(r.getRoomNumber() == roomCheck) {
          currentRoom = r;
        }
      }
    }
  }

  /**
   * Save game data to JSON file for future use.
   *
   * @param fileName the name of the file to write to.
   * @throws IOException if the file cannot be created.
   */
  public void saveToJson(String fileName) throws IOException {
    // Greate a Jackson ObjectWriter with pretty print formatting.
    ObjectWriter ow2 = jp.objectMapper.writer().withDefaultPrettyPrinter();
    File f = new File(fileName);

    // Set the ObjectWriter to flush immediately after the file is written.
    // ow2.with(SerializationFeature.FLUSH_AFTER_WRITE_VALUE);


    // Serialize all the relevant fields of the current game engine instance.
    ow2.writeValue(f, this);
  }

  /**
   * Main loop and sole entrypoint for GameAppEngine. This viewless version uses console for IO
   * between the player.
   *
   * @throws IOException if communication with the console fails.
   */
  public void start() throws IOException {
    // Continuously prompt the user for commands, and process them.
    while (!exitFlag && player.getHealth() > 0) {
      // Create a string to be printed if System.out is in use.
      String output = "";
      outputStream.append("\n- - - - - - - - - - - - - - - - - - - - - - - - - \n");

      // Print information about the player's status.
      outputStream.append(player.getHealthStatus()).append("\n");

      // Print information about the room.
      outputStream.append("You are in: ").append(currentRoom.getName()).append(".\n");
      outputStream.append(currentRoom.describe()).append("\n");
      String itemNames = currentRoom.getItemNames();

      // Process a monster attack.
      String atk = processMonster();
      if (atk != null) {
        outputStream.append(" *** ").append(atk).append(" ***").append("\n");
      }

      // Print item names
      if (!(itemNames == null || itemNames.isEmpty())) {
        outputStream.append("You also see: ").append(currentRoom.getItemNames()).append("\n");
      }

      // Get a string from the user
      String lastInput = getConsoleInput();
      // Split the input into an array of strings separated by space.
      String firstWord = lastInput.split(" ")[0];
      String remaining = lastInput.substring(firstWord.length()).trim();
      // Match the first word to an appropriate command.
      Command lastCommand = getCommand(firstWord);
      if (lastCommand == null) { // If the command wasn't found, inform the user.
        outputStream.append(firstWord).append(" is not a valid command.");
      } else if (remaining.isEmpty()) {
        // If the user only provided one word, pass null as the target.
        output = executeCommand(lastCommand, null);
      } else {
        // If the user provided text after the command, pass that text too.
        output = executeCommand(lastCommand, remaining);
      }
      outputStream.append(output).append("\n");
    }
    outputStream.append(exitSequence());
  }

  /**
   * Check for an active monster and process it's attack. Will do nothing if the monster is
   * non-existent or inactive.
   *
   * @return a string describing the monster's attack.
   */
  String processMonster() {
    // Get the current room's monster, return if null.
    Monster m = currentRoom.getMonster();
    if (m != null) {
      // If monster exists, check if it deals damage and apply the damage.
      int damage = m.dealDamage();
      if (damage < 0) {
        player.setHealth(player.getHealth() + damage);
        return "The " + m.getName() + " " + m.getAttackDescription();
      }
    }
    return null;
  }

  /**
   * Interprets a Command and an optional target and engages the appropriate model behavior.
   *
   * @param command the recognized Command to execute
   * @param target  the target of the command (not all commands need a target)
   */
  private String executeCommand(Command command, String target) {
    List<Command> cardinals = List.of(NORTH, SOUTH, EAST, WEST);
    if (cardinals.contains(command)) { // could be a switch if not for this line...
      attemptMove(command);
    } else if (command == EXAMINE) {
      examine(target);
    } else if (command == INVENTORY) {
      checkInventory();
    } else if (command == TAKE) {
      attemptGetItem(target);
    } else if (command == USE) {
      use(target);
    } else if (command == DROP) {
      attemptDropItem(target);
    } else if (command == ANSWER) {
      answer(target);
    } else if (command == SAVE) {
      saveGame();
    } else if (command == LOAD) {
      loadGame();
    } else if (command == QUIT) {
      exitFlag = true; // Set the exit flag to true to end the main loop.
    } else {
      // The loop should never reach this case.
      return "I don't know how to do that...";
    }
    // Return the text string generated by the command.
    return latestMessage;
  }


  /**
   * Load a saved game state that matches the current scenario.
   */
  public void loadGame() {
    try {
      loadFromJson("RESTORE_" + fileName);
      latestMessage = "Save restored successfully";
    } catch (IOException e) {
      latestMessage = "File could not be loaded";
    }
  }

  /**
   * Attempt to drop an item, allowing the Player class to handle the logic.
   * @param target the text name of the item to attempt to drop.
   * @return the description of the outcome.
   */
  public void attemptDropItem(String target) {
    // Check if the player's inventory has a matching item.
    Item i = player.getItem(target);
    // If not, do nothing.
    if (i == null) {
      latestMessage = "You don't have " + target + " in your inventory.";
    } else {
      // If the player has the item, move it to the room.
      currentRoom.addItem(i);
      player.removeItem(i);
      latestMessage = "You dropped the " + target + " from your inventory.";
    }
  }

  /**
   * attemptMove override that accepts a string instead of a Command.
   * @param direction a string matching a cardinal direction (N, S, E, W).
   */
  public void attemptMove(String direction) {
    Command cardinal = getCommand(direction);
    attemptMove(cardinal);
  }

  /**
   * Attempt to pick up an item by name.
   *
   * @param target the name of the object to pick up.
   * @return a descriptive string describing what happened.
   */
  public void attemptGetItem(String target) {
    // If there is no target, inform the player that a target is required.
    if (target == null) {
      latestMessage = "You have to tell me what you're trying to take. e.g. \"Take Rock\"";
      return;
    }

    // Check if the player already has the item.
    if (player.getItem(target) != null) {
      latestMessage = "You already have the " + target + ".";
      return;
    }

    // Search the current room for the object.
    IGameObject foundItem = currentRoom.getItem(target);

    // If the item isn't found, say so.
    if (foundItem == null) {
      latestMessage = ("There's nothing here called " + target + ".");
    } else if (foundItem.getClass() == Fixture.class) {
      // If the item is a fixture, say you can't pick it up.
      latestMessage = ("You can't pick up the " + foundItem.getName() + ".");
    } else if (foundItem.getClass() == Item.class) {
      // If the item is in the room attempt to add it to the player's inventory.
      // and remove it from the room.
      String output = player.addItem((Item) foundItem);
      if (output == null) {
        latestMessage = "The " + foundItem.getName() + " is too heavy. Try dropping something first.";
      } else {
        latestMessage = output;
        currentRoom.removeItem((Item) foundItem);
      }
    } else {
      // Otherwise the player cannot pick up the item.
      latestMessage = "You can't pick that up.";
    }
  }

  /**
   * Save the game state to a JSON file that can be reloaded later.
   *
   * @return a string informing the success or failure of the save.
   */
  public void saveGame() {
    try {
      saveToJson("RESTORE_" + fileName);
      latestMessage = "Game saved!";
    } catch (IOException e) {
      latestMessage = "WARNING: Save Failed.";
    }
  }

  /**
   * Attempts to move from current room to another room through a cardinal direction. Checks if the
   * door exists and is unlocked.
   *
   * @param command the cardinal direction to move to.
   * @return the message to be printed.
   */
  public void attemptMove(Command command) {
    int doorStatus = currentRoom.getExitRoomNumber(command);
    if (doorStatus == 0) {
      latestMessage = "There is no exit to the " + command + ".";
    } else if (doorStatus < 0) {
      latestMessage =  "You can't use the exit to the " + command + ".";
    } else {
      for (Room r : rooms) {
        if (r.getRoomNumber() == doorStatus) {
          currentRoom = r;
          latestMessage = "You exit to the " + command + ".";
          return;
        }
      }
      // We should never reach this line
      throw new IllegalArgumentException("Model tried to move to a room that doesn't exist.");
    }
  }

  /**
   * Check and print the player's inventory.
   * @return a string outlining the player's inventory.
   */
  public void checkInventory() {
    if (player.getInventory().isEmpty()) {
      latestMessage = "You aren't holding any items.";
    } else {
      latestMessage = "You are carrying:\n" + player.printInventory();
    }
  }

  /**
   * Searches the room and the player's inventory for an item or fixture based on a text string.
   *
   * @param target the text string to match to an item's name.
   */
  public AbstractItem findItem(String target) {
    AbstractItem found = currentRoom.getItem(target);
    if (found != null) {
      return found;
    }
    found = player.getItem(target);
    return found;
  }

  /**
   * Getter for latestMessage.
   *
   * @return latestMessage.
   */
  public String getlatestMessage() {
    return latestMessage;
  }

  /**
   * Handle the examine command.
   *
   * @param target the test string, if any, the user provided to examine.
   */
  public void examine(String target) {
    if (target == null) {
      latestMessage = "You look around the " + currentRoom.getName() + "\n" + currentRoom.describe();
      return;
    }

    // Check for matches with the monster's name.
    if (target.equalsIgnoreCase(currentRoom.getMonsterName())) {
      latestMessage = "That is a " + currentRoom.getMonster().getName();
      return;
    }

    // Check for matches with the puzzle's name.
    if (target.equalsIgnoreCase(currentRoom.getPuzzleName())) {
      latestMessage = currentRoom.getPuzzle().describe();
      return;
    }

    // Try to locate an item matching the string.
    IGameObject found = findItem(target);
    if (found != null) {
      latestMessage = "You examine the " + found.getName() + "\n" + found.describe();
      return;
    }

    // If no matching objects are found, report failure.
    latestMessage = "I don't know what you're looking for...";
  }

  /**
   * ow2.writeValue(f, this); Get input from the player via the console.
   *
   * @return the RAW, unprocessed string entered by the player.
   */
  private String getConsoleInput() throws IOException {
    outputStream.append("To move, enter: (N)orth, (S)outh, (E)ast or (W)est.\n"
        + "Other actions: (I)nventory, (L)ook around, (U)se an item,\n"
        + "(T)ake an item, (D)rop an item, or e(X)amine something.\n"
        + "(A)nswer a question or provide a text solution.\n"
        + "(Q)uit to end game.\nYour choice: ");
    //scan.useDelimiter("\n");
    return scanner.nextLine();
  }

  /**
   * Takes a string and matches it to the appropriate command.
   *
   * @param input the first word the user typed in.
   * @return the appropriate command, or null if none match.
   */
  private Command getCommand(String input) {
    return Command.fromAlias(input);
  }

  /**
   * Getter for currentRoom.
   *
   * @return currentRoom (GameEngine.Model.Room).
   */
  @JsonIgnore
  public String getcurrentRoomName() {
    return currentRoom.getName();
  }

  /**
   * Get the number of the current room.
   * @return the current room's index.
   */
  @JsonProperty("current_room")
  public int getCurrentRoomNumber() {
    return currentRoom.getRoomNumber();
  }

  /**
   * Method to attempt using an item in the current room given the item's name.
   *
   * @param itemName - String representation of item name
   * @return - String successful/unsuccessful item use
   */
  public void use(String itemName) {
    if (itemName == null || itemName.isEmpty()) {
      latestMessage = "You must select an item to use";
      return;
    }
    Item i = player.getItem(itemName);
    if (i != null) {
      latestMessage = currentRoom.use(i);
    } else {
      latestMessage = currentRoom.use(itemName);
    }
  }

  /**
   * Attempt to answer a password puzzle with a String input.
   *
   * @param password - String to attempt to solve the puzzle
   */
  public void answer(String password) {
    if (password == null || password.isEmpty()) {
      latestMessage = "That is not a valid answer";
    } else {
      latestMessage = currentRoom.answer(password);
    }
  }

  /**
   * Sets the current room to a given number.
   *
   * @param newRoomNumber - Room number to set the new room to
   */
  public void setCurrentRoom(int newRoomNumber) {
    if (newRoomNumber > 0) {
      currentRoom = this.rooms.get(newRoomNumber);
    }
  }

  /**
   * Sequence run on player death or game exit to display final score/rank.
   *
   * @return String representation of Score and rank
   */
  private String exitSequence() {
    String exitText = "";
    if (player.getHealth() <= 0) {
      exitText += player.getHealthStatus() + "\nGame Over!\n";
    } else {
      exitText += "Thanks for playing!\n";
    }
    exitText += "Your score is: " + calculateScore() + "\n";
    exitText += "Your rank: " + player.getRank() + "\n";
    return exitText;
  }

  /**
   * Iterates through puzzles, monsters and player's inventory, adding points to final score.
   *
   * @return - Player final score on exit/death
   */
  private int calculateScore() {
    player.addScore(-player.getScore());
    // If the game has puzzles, add the score of each solved puzzle.
    if(puzzles != null) {
      for (Puzzle p : this.puzzles) {
        if (!p.getActive()) {
          player.addScore(p.awardPoints());
        }
      }
    }
    // If the game has monsters, add the score of each defeated monster.
    if(monsters != null) {
      for (Monster m : this.monsters) {
        if (!m.getActive()) {
          player.addScore(m.awardPoints());
        }
      }
    }
    player.setItemScore();
    return player.getScore();
  }

  /**
   * Invoked when an action occurs.
   *
   * @param e the event to be processed
   */
  @Override
  public void actionPerformed(ActionEvent e) {
    String s = e.getActionCommand();
    String[] processedString = s.split(":");
    Command c = getCommand(processedString[0]);

    if(processedString.length == 2) {
      executeCommand(c, processedString[1]);
    } else {
      executeCommand(c, null);
    }


    updateViewer();


    view.updateMessage(latestMessage);



    // Process a potential mosnter attack
    String atk = processMonster();
    if(atk!=null) {
      view.updateMessage(atk);
    }
  }

  /**
   * Instruct the connected viewer to update it's information.
   * @param c the command the viewer requested.
   */
  private void updateViewer() {
    view.updateRoom(currentRoom);
    view.updatePlayer(player);
    view.updateScore(calculateScore());
    if(currentRoom.getItemNames() != null) {
      String itemMessage = "You also see: " + currentRoom.getItemNames();
      view.appendMessage(itemMessage);
    }
  }


  /**
   * Hook the controller up to a valid IGameViewer for graphical display.
   * @param view the viewer to connect.
   */
  public void setViewer(IGameViewer view) {
    this.view = view;
    updateViewer();
    this.view.setListeners(this);
  }

}
