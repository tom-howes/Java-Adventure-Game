package GameEngine.Model;

import static GameEngine.Model.Command.*;
import static org.junit.jupiter.api.Assertions.*;

import GameEngine.Controller.GameAppEngine;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Comprehensive tests for the game engine.
 */
class GameAppEngineTest {
  GameAppEngine textG;
  GameAppEngine g;
  Item dummyItem = new Item("Rock", "Its just a rock.", 1, "",
      1, 1,1,"The rock is useless.");
  BufferedReader in;
  StringBuilder b;
  /**
   * Set up a new game engine with the most robust game file.
   * @throws IOException if the game file is not found.
   */
  @BeforeEach
  void setUp() throws IOException {
    g = new GameAppEngine("align_quest_game_elements.json", new InputStreamReader(System.in), System.out);
    File f = new File("dummy_inputs.txt");
    in = new BufferedReader(new InputStreamReader(new FileInputStream(f)));
    b = new StringBuilder();
    textG = new GameAppEngine("align_quest_game_elements.json", in, b);
  }

  /**
   * A simple test to make sure input/output abstraction works.
   */
  @Test
  void inputOutputAbstractionTest() throws IOException {
    File f = new File("dummy_inputs.txt");
    Reader in = new InputStreamReader(new FileInputStream(f));
    StringBuilder out = new StringBuilder();
    g = new GameAppEngine("align_quest_game_elements.json", in, out);
    g.start();
    assertEquals(18688, out.toString().length());
  }

  /**
   * A test of a complete run of align_quest_game_elements.
   */
  @Test
  void happyDaySmokeTest() throws IOException {
    textG.start();
    String[] lines = b.toString().split("\n");
    assertEquals("Your score is: 3005", lines[lines.length - 2]);
  }

  @Test
  void testExamine() {
    // Item not found
    g.examine("$100 bill");
    assertEquals("I don't know what you're looking for...", g.getlatestMessage());

    // Target is null
    g.examine(null);
    assertEquals("You look around the Courtyard\n"
        + "A beautiful courtyard with flowers on both sides of the stone walkway. \n"
        + "The walkway leads north. A billboard is in the distance.", g.getlatestMessage());

    // Target is in the room
    g.examine("Hair clippers");
    assertEquals("You examine the Hair Clippers\n"
        + "Cordless Wahl hair clippers for pets or humans. The battery low light is blinking.", g.getlatestMessage());

    // Target is in the player's inventory.
    Item i = (Item) g.findItem("Hair Clippers");
    g.player.addItem(dummyItem);
    g.examine("Rock");
    assertEquals("You examine the Rock\nIts just a rock.", g.getlatestMessage());
  }

  @Test
  void testDropItem() throws IOException {
    Reader in = new StringReader("Get Hair Clippers\nGet Hair Clippers\nDrop Hair Clippers\nDrop Hair Clippers\nq");
    StringBuilder out = new StringBuilder();
    g = new GameAppEngine("align_quest_game_elements.json", in, out);
    g.start();
    assertEquals(2738, out.toString().length());
  }

  /**
   * Quick inventory print test.
   */
  @Test
  void testInventory() {
    g.checkInventory();
    assertEquals("You aren't holding any items.", g.getlatestMessage());
    g.player.addItem(dummyItem);
    g.checkInventory();
    assertEquals("You are carrying:\nRock \n", g.getlatestMessage());
  }

  @Test
  void testMovement() {
    assertEquals("Courtyard", g.getcurrentRoomName());
    g.attemptMove(NORTH);
    assertEquals("Mansion Entrance", g.getcurrentRoomName());
    g.attemptMove(WEST);
    assertEquals("Mansion Entrance", g.getcurrentRoomName());
    g.attemptMove(NORTH);
    assertEquals("Foyer", g.getcurrentRoomName());
    g.attemptMove(EAST);
    assertEquals("Spooky Library", g.getcurrentRoomName());
    g.attemptMove(EAST);
    assertEquals("Spooky Library", g.getcurrentRoomName());
  }

  @Test
  void testGetItem() {
    g.attemptGetItem("nonexisted item");
    assertEquals("There's nothing here called nonexisted item.", g.getlatestMessage());
    assertNull(g.player.getItem("Hair Clippers"));
    g.attemptGetItem("Hair Clippers");
    assertEquals("You got the Hair Clippers. You could carry 11 more weight.", g.getlatestMessage());
    g.attemptGetItem("Hair Clippers");
    assertEquals("You already have the Hair Clippers.", g.getlatestMessage());
  }

  @Test
  void testUse() {
    g.attemptGetItem("Hair Clippers");
    g.use("Rock");
    assertEquals("There is no item called that here.", g.getlatestMessage());
    g.attemptMove(NORTH);
    g.use("Hair Clippers");
    assertEquals("You cannot use that item here", g.getlatestMessage());
    g.attemptMove(NORTH);
    g.use("Hair Clippers");
    assertEquals("You activate the clippers. It makes a loud buzzing sound as you use them!"
            , g.getlatestMessage());
  }

  @Test
  void testAnswer() {
    g.setCurrentRoom(3);
    g.answer("Hello world!");
    assertEquals("The puzzle does not take a password", g.getlatestMessage());
    g.setCurrentRoom(10);
    g.answer("Hello world!");
    assertEquals("No puzzle found", g.getlatestMessage());
    g.attemptMove(EAST);
    g.answer("Hello world!");
    assertEquals("Incorrect password", g.getlatestMessage());
    g.answer("base case");
    assertEquals("Correct password", g.getlatestMessage());
  }
}