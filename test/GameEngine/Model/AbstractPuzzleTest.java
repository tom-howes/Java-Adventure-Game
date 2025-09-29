package GameEngine.Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test class for Abstract Puzzle.
 * Instantiates puzzle objects and tests shared methods between puzzles and monsters.
 */
class AbstractPuzzleTest {

  Puzzle tp;
  Puzzle bp;

  /**
   * Set up method for testing.
   * tp = standard puzzle with happy day values
   * bp = values either null/invalid or reverse of tp values
   */
  @BeforeEach
  void setUp() {
    tp = new Puzzle("1:testRoom", "BronzeKey", "start room"
            , true, false, 50
            , "puzzle is blocking access to the north", true,
            "There is a puzzle to the north, it requires a bronze key to solve", null);
    bp = new Puzzle(null, null, null, false,
            true, -1, null, false, null, null);
  }

  /**
   * Tests the description given when a puzzle is examined.
   * Error thrown when name is null
   */
  @Test
  void testDescribe() {
    assertEquals("puzzle is blocking access to the north", tp.describe());
    assertThrows(NullPointerException.class, () -> {
              bp.describe();
            }
    );
  }

  /**
   * Tests that get name returns puzzle name.
   * Error thrown when name is null
   */
  @Test
  void testGetName() {
    assertEquals("start room", tp.getName());
    assertThrows(NullPointerException.class, () -> {
      bp.getName();
    });
  }

  /**
   * Tests getting a puzzle's active status.
   */
  @Test
  void testGetActive() {
    assertTrue(tp.getActive());
    assertFalse(bp.getActive());
  }

  /**
   * Tests setting puzzle active/inactive.
   */
  @Test
  void testSetActive() {
    tp.setActive(false);
    assertFalse(tp.getActive());
    tp.setActive(false);
    assertFalse(tp.getActive());
    tp.setActive(true);
    assertTrue(tp.getActive());
  }

  /**
   * Tests correct amount of points awarded.
   */
  @Test
  void testAwardPoints() {
    assertEquals(50, tp.awardPoints());
    assertEquals(-1 , bp.awardPoints());
  }

  /**
   * Tests correct String returned from effects getter.
   */
  @Test
  void testGetEffects() {
    assertEquals("There is a puzzle to the north, it requires a bronze key to solve"
                , tp.getEffects());
    assertThrows(NullPointerException.class, () -> {
      bp.getEffects();
    });
  }

  /**
   * Tests correct boolean returned from getAffectsTarget.
   */
  @Test
  void testGetAffectsTarget() {
    assertTrue(tp.getAffectsTarget());
    assertFalse(bp.getAffectsTarget());
  }

  /**
   * Tests correct boolean returned from getAffectsPlayer.
   */
  @Test
  void testGetAffectsPlayer() {
    assertFalse(tp.getAffectsPlayer());
    assertTrue(bp.getAffectsPlayer());
  }


  /**
   * Tests correct solution name string returned.
   */
  @Test
  void testGetSolutionName() {
    assertEquals("BronzeKey", tp.getSolutionName());
    assertThrows(NullPointerException.class, () -> {
      bp.getSolutionName();
    });
  }
}