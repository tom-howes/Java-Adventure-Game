package GameEngine.Model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


class AbstractItemTest {

  private Item filledItem;
  private Item emptyItem;

  @BeforeEach
  void setUp() {
    filledItem = new Item("Lamp", "An old rusty lamp", 2, "lamp.png", 100, 100, 50, "");
    emptyItem = new Item("", "", 0, "", 0, 0, 0, "");
  }

  @Test
  void testGetters() {
    Item item = new Item("Sword", "A sharp blade", 5, "sword.png", 100, 100, 50, "");

    assertEquals("Sword", item.getName());
    assertEquals("A sharp blade", item.describe());
    assertEquals(5, item.getWeight());
    assertEquals("sword.png", item.getPicture());
  }

  @Test
  void testDescribe() {
    assertEquals("An old rusty lamp", filledItem.describe());
  }

}
