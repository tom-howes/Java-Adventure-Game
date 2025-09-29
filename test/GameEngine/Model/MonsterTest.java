package GameEngine.Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Test class for Monsters.
 * Covers all methods unique to monsters,
 * shared methods covered in AbstractPuzzleTest.
 */
class MonsterTest {
  Monster dummy;
  Monster dumber;
  Monster dumbest;
  Monster inactive;

  /**
   * Sets up monsters for various test cases.
   */
  @BeforeEach
  void setUp() {
    dummy = new Monster(null, "headbutts you!", true
                                , -5
                                , "A training dummy is in your way, you cannot get past!"
                                , "A blank training dummy with a red target on its chest"
                                , 100, "not wooden sword", true
                                , true, true, "training dummy"
                                , "1:testRoom");
    dumber = new Monster(null, null, false
            , -5
            , null
            , null
            , -10, null, false
            , false, true, null
            , null);
    dumbest = new Monster(null, null, true
            , 5
            , null
            , null
            , 30, "null", false
            , false, true, null
            , null);
    inactive = new Monster(null, null, true
            , 5
            , null
            , null
            , 30, "test", false
            , false, false, null
            , null);
  }

  /**
   * Tests getter for AttackDescription.
   */
  @Test
  void testGetAttackDescription() {
    assertEquals("headbutts you!", dummy.getAttackDescription());

    assertThrows(IllegalArgumentException.class, () -> {
      dumber.getAttackDescription();
    });
  }

  /**
   * Tests getter for CanAttack field.
   */
  @Test
  void testGetCanAttack() {
    assertTrue(dummy.getCanAttack());
    assertFalse(dumber.getCanAttack());
  }

  /**
   * Tests that canAttack field can be set correctly.
   */
  @Test
  void testSetCanAttack() {
    dummy.setCanAttack(false);
    assertFalse(dummy.getCanAttack());
    dummy.setCanAttack(true);
    assertTrue(dummy.getCanAttack());
  }

  /**
   * Tests that monsters return correct damage.
   */
  @Test
  void testDealDamage() {
    assertEquals(-5, dummy.dealDamage());
    assertEquals(0, dumber.dealDamage());
    assertEquals(0, dumbest.dealDamage());
  }

  /**
   * Tests the solve functionality for the monster class, only possible with Item.
   * Indirectly checks that solution name changed correctly with setSolution.
   */
  @Test
  void testSolve() {
    Item woodenSword = new Item("wooden sword"
                          , "cuts things"
                          , 3
                          , null
                          , 5
                          , 5
                          , 40
                          , "You swing your wooden sword in front of you");
    dummy.setSolutionName("wooden sword");
    assertTrue(dummy.solve(woodenSword));
    assertEquals("wooden sword", dummy.getSolutionName());
    assertFalse(dummy.solve(woodenSword));
    assertFalse(inactive.solve(woodenSword));
  }
}