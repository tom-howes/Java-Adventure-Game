package GameEngine.Model;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;


public class PlayerTest {

  private Player player;
  private Item sword;
  private Item hammer;
  private Item bike;

  @BeforeEach
  void setUp() {
    sword  = new Item(
            "Sword",
            "",
            2,
            "",
            100,
            90,
            10,
            ""
    );
    bike  = new Item(
            "Bike",
            "",
            20,
            "",
            100,
            90,
            10,
            ""
    );
    hammer  = new Item(
            "Hammer",
            "",
            10,
            "",
            100,
            90,
            10,
            ""
    );
    List<Item> items = new ArrayList<Item>();
    items.add(hammer);

    player = new Player(
            "James",
            50,
            "I am an NEU student",
            0,
            13,
            items,
            10
    );
  }

  @Test
  void describeTest() {
    String describe = player.describe();
    assertEquals("I am an NEU student", describe);
  }
// does addScore really need to be a boolean or should it return void.
// if it should return boolean, would it have a scenario where it returns false
  @Test
  void addedScorePositive() {
    player.addScore(10);
    assertEquals(10, player.getScore());
  }

  @Test
  void addedScoreNegative() {
    player.addScore(-10);
    assertEquals(-10, player.getScore());
  }

  @Test
  void updateHealthHealingTest() {
    boolean under100 = player.updateHealth(40);
    assertEquals(true, under100);
    assertEquals(90, player.getHealth());

    //this should try to put player health to 110
    boolean over100 = player.updateHealth(20);
    // should player health change, should it be 100 even though this is trying to set it higher
    assertEquals(false, over100);
    //right now if it returns false (tries to set over 100 or under 0), I assume it should not change the health
    assertEquals(90, player.getHealth());

  }



  @Test
  void updateHealthDamageTest() {
    boolean over0 = player.updateHealth(-40);
    assertEquals(true, over0);
    assertEquals(10, player.getHealth());

    //this should try to put player health to -10
    boolean under0 = player.updateHealth(-20);
    // should player health change, should it be 0 even though this is trying to set it lower
    assertEquals(false, under0);
    //right now if it returns false (tries to set over 100 or under 0), I assume it should not change the health
    assertEquals(10, player.getHealth());

  }


  // should player have a field for current inventory weight?

  @Test
  void removeItemTest() {
    //remove sword (item not in inventory)
    assertNull(player.removeItem(sword));

    //removing hammer
    Item removedHammer = player.removeItem(hammer);
    assertEquals(hammer, removedHammer);
    assertEquals(new ArrayList<>(), player.getInventory());

    //confirm list is empty
    assertEquals(new ArrayList<>(), player.getInventory());

  }

  @Test
  void addItemTest() {
    //add item that doesn't exceed max capacity
    assertNotNull(player.addItem(sword));
    List<Item> expectedItems = new ArrayList<>();
    expectedItems.add(hammer);
    expectedItems.add(sword);
    assertEquals(expectedItems, player.getInventory());

    //add item that does exceed max capacity, should try to make current inventory weight 14
    assertNull(player.addItem(sword));
    assertEquals(expectedItems, player.getInventory());

    //add item that exceeds max capacity from an empty inventory list
    player.removeItem(sword);
    player.removeItem(hammer);
    assertNull(player.addItem(bike));
    assertEquals(new ArrayList<>(), player.getInventory());
  }

  /**
   * Test health reporting.
   */
  @Test
  void testHealthReport() {
    player.setHealth(100);
    assertEquals(player.getHealthStatus(), "You are wide awake.");
    player.setHealth(70);
    assertEquals(player.getHealthStatus(), "You feel ok.");
    player.setHealth(30);
    assertEquals(player.getHealthStatus(), "You are tired.");
    player.setHealth(0);
    assertEquals(player.getHealthStatus(), "You have passed out.");
  }

  /**
   * Basic test of deep player copy.
   */
  @Test
  void testDeepCopy() throws JsonProcessingException {
    Player p2 = player.copy();
    assertNotEquals(player, p2);
    assertEquals(player.getInventory(), p2.getInventory());
    Item h = p2.removeItem(hammer);
    assertNotEquals(player.getInventory(), p2.getInventory());
    Item h2 = player.removeItem(hammer);
    assertEquals(player.getInventory(), p2.getInventory());
  }
}
