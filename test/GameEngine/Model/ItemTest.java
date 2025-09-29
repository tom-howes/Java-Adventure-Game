package GameEngine.Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ItemTest {

  private Item item;
  private Item invalidDescription;
  private Item equalItem;
  private Item differentItem;

  @BeforeEach
  void setUp() {
    // Test case with a valid item
    item = new Item("Sword", "A sharp sword", 10, "sword.png", 100, 10, 200, "slash");

    // Test case for item equality (same values)
    equalItem = new Item("Sword", "A sharp sword", 10, "sword.png", 100, 9, 200, "slash");

    // Test case for item with different values
    differentItem = new Item("Shield", "A sturdy shield", 15, "shield.png", 50, 15, 250, "block");
  }

  @Test
  void testDescribeValid() {
    // Test the description of the valid item
    assertEquals("A sharp sword", item.describe());
  }

  @Test
  void testGetNameValid() {
    // Test for the name of the item
    assertEquals("Sword", item.getName());
  }

  @Test
  void testGetPictureValid() {
    // Test for the picture field
    assertEquals("sword.png", item.getPicture());
  }

  @Test
  void testGetWeightValid() {
    // Test for the weight field
    assertEquals(10, item.getWeight());
  }

  @Test
  void testMaxUses() {
    // Test for maxUses field
    assertEquals(100, item.getMaxUses());
  }

  @Test
  void testRemainingUses() {
    // Test for remainingUses field
    assertEquals(10, item.getRemainingUses());
  }

  @Test
  void testGetValue() {
    // Test for value field
    assertEquals(200, item.getValue());
  }

  @Test
  void testOnUse() {
    // Test for onUse field
    assertEquals("slash", item.getOnUse());
  }

  @Test
  void testEquality() {
    // Check if two items with the same attributes are considered equal
    assertEquals(item, equalItem);
  }

  @Test
  void testNotEqual() {
    // Test that two items with different names or other attributes are not equal
    assertNotEquals(item, differentItem);
  }

  @Test
  void testHashCode() {
    // Test that two items with the same attributes produce the same hash code
    assertEquals(item.hashCode(), equalItem.hashCode());

    // Test that two items with different attributes produce different hash codes
    assertNotEquals(item.hashCode(), differentItem.hashCode());
  }
}
