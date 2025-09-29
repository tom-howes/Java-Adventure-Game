package GameEngine.Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * Test class for puzzle class.
 * Tests only methods specific to puzzle,
 * shared methods tested by AbstractPuzzleTest
 */
class PuzzleTest {
  Puzzle itemPuzzle;
  Puzzle passwordPuzzle;
  Item item;
  String password;

  /**
   * Creates some puzzles and solutions for the test suite.
   */
  @BeforeEach
  void setUp() {
    itemPuzzle = new Puzzle("1:Room", "item", "test puzzle"
                        , true, false, 200
                        , "puzzle blocks West", true
                        , "There is a puzzle blocking the west entrance, use item to solve"
                        , null);
    item = new Item("item", "This is a new item that solves the puzzle",
            3, null, 2, 2, 20
            , "The item solves the puzzle!");
    passwordPuzzle = new Puzzle("1:Room", "'password'", "test puzzle"
            , true, false, 200
            , "puzzle blocks West", true
            , "There is a puzzle blocking the west entrance, use item to solve"
            , null);
    password = "password123";
  }

  /**
   * Tests setting an item as a solution.
   * Throws error if item is null, otherwise solution name should be same as item name.
   */
  @Test
  void testItemSetSolution() {
    assertNull(itemPuzzle.getSolution());

    assertTrue(itemPuzzle.setSolution(item));
    assertEquals(item, itemPuzzle.getSolution());
    assertEquals(item.getName(), itemPuzzle.getSolutionName());

    assertThrows(IllegalArgumentException.class, () -> {
      itemPuzzle.setSolution((Item) null);
    });
  }

  /**
   * Tests setting a password as a solution.
   * getPassword throws exception when item is solution.
   * Otherwise you can getPassword and solutionName should be set to the password.
   */
  @Test
  void testPasswordSetSolution() {
    passwordPuzzle.setSolution(item);
    assertThrows(NoSuchElementException.class, () -> {
      passwordPuzzle.getPassword();
    });

    assertTrue(passwordPuzzle.setSolution(password));
    assertEquals(password, passwordPuzzle.getPassword());
    assertEquals(password, passwordPuzzle.getSolutionName());
  }

  /**
   * Tests that the puzzle is solved correctly.
   * Correct item will solve the puzzle and set to inactive.
   */
  @Test
  void testItemSolve() {
    itemPuzzle.setSolution(item);

    Item item2 = new Item("item 2", "This item does not solve the puzzle",
            3, null, 1, 1, 15
            , "The item does not work!");
    assertFalse(itemPuzzle.solve(item2));
    assertTrue(itemPuzzle.getActive());

    assertTrue(itemPuzzle.solve(item));
    assertFalse(itemPuzzle.getActive());

    assertFalse(itemPuzzle.solve(item));
  }

  /**
   * Tests that a puzzle is solved correctly.
   * Solved and set to inactive when the correct password/string is used to solve it.
   */
  @Test
  void testPasswordSolve() {
    passwordPuzzle.setSolution("password123");
    assertEquals("password123", password);
    assertTrue(passwordPuzzle.getActive());

    assertFalse(passwordPuzzle.solve("wrong password"));
    assertTrue(passwordPuzzle.getActive());

    assertTrue(passwordPuzzle.solve(password));
    assertFalse(passwordPuzzle.getActive());

    assertThrows(IllegalArgumentException.class, () -> {
      passwordPuzzle.solve((String) null);
    });
  }
}