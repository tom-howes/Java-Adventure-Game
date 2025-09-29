package GameEngine.Model;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test suite for Room class.
 */
class RoomTest {
  Room testRoom;
  Item item;
  Item item2;
  Item item3;
  Puzzle puzzle;
  HashMap<String, Integer> exits;

  /**
   * Sets up room with items, puzzles and exits for test suite.
   */
  @BeforeEach
  void setUp() {
    testRoom = new Room("test 1", 1,
            "You're standing in first part of a long hallway. " +
                    "The only direction forward is to the north.\n", null);
    item = new Item("item", "This is a new item that solves the puzzle",
            3, null, 2, 2, 20
            , "The item solves the puzzle!");
    item2 = new Item("item 2", "This is a fake item",
            3, null, 2, 2, 20
            , "The item does not work!");
    item3 = new Item("item 3", "This is a fake item",
            2, null, 1, 1, 20
            , "The item does not work!");
    puzzle = new Puzzle("1:test 1", null, "test puzzle"
            , true, false, 200
            , "puzzle blocks North", true
            , "There is a puzzle blocking the north entrance, use item to solve"
            , null);

    testRoom.addItem(item);
    testRoom.addItem(item2);

    testRoom.setPuzzle(puzzle);
    puzzle.setSolution(item);

    exits = new HashMap<>();
    exits.put("N", -2);
    exits.put("S", 0);
    exits.put("E", 0);
    exits.put("W", 0);
    testRoom.setExits(exits);
  }

  /**
   * Tests that an item is returned correctly if it is in the room, null if not.
   */
  @Test
  void testGetItem() {
    assertEquals(item, testRoom.getItem(item));
    assertEquals(item2, testRoom.getItem(item2));
    assertNull(testRoom.getItem(item3));
    assertThrows(IllegalArgumentException.class, () -> {
      testRoom.getItem((Item) null);
    });

  }

  /**
   * Tests that the valid room number is returned.
   */
  @Test
  void testGetRoomNumber() {
    assertEquals(1, testRoom.getRoomNumber());
  }

  /**
   * Checks that the correct room number is returned when a valid exit is supplied.
   */
  @Test
  void testGetExitRoomNumber() {
    assertEquals(-2, testRoom.getExitRoomNumber("N"));
    assertEquals(0, testRoom.getExitRoomNumber("E"));
    assertEquals(0, testRoom.getExitRoomNumber("potato"));
  }

  /**
   * Tests that the room is altered correclty by puzzle.
   * Also checks that the affected exits are flipped to positive on successful solve.
   */
  @Test
  void testCheckAltered() {
    assertTrue(testRoom.checkAltered());
    assertEquals(-2, testRoom.getExitRoomNumber("N"));
    assertTrue(puzzle.solve(item));
    assertFalse(testRoom.checkAltered());
    assertEquals(2, testRoom.getExitRoomNumber("N"));
  }

  /**
   * Test getting room connections by passing Command enums.
   */
  @Test
  void testExitRoomNumberCommand() {
    assertEquals(-2, testRoom.getExitRoomNumber(Command.NORTH));
    assertEquals(0, testRoom.getExitRoomNumber(Command.EAST));
    assertThrows(IllegalArgumentException.class, () -> {
      testRoom.getExitRoomNumber(Command.EXAMINE);
    });
  }

  /**
   * Test that the copy of a room is safe and deep.
   */
  @Test
  void deepCopyTest() {
    Room r2 = testRoom.copy();
    assertNotEquals(testRoom, r2);
    assertEquals(testRoom.getItemNames(), r2.getItemNames());
    testRoom.removeItem(item);
    assertNotEquals(testRoom.getItemNames(), r2.getItemNames());
    r2.removeItem(item);
    assertEquals(testRoom.getItemNames(), r2.getItemNames());
    r2.getItem(item2);}
}