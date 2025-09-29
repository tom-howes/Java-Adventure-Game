package GameEngine.Model;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;



public class FixtureTest {

  Fixture shelf;
  Fixture fridge;

  @BeforeEach
  void setUp() {
    // Fixture with all valid fields
    fridge = new Fixture(
            "fridge",
            "big fridge",
            210,
            "fridge.jpg",
            "closed",
            "cold_storage"
    );

    // Fixture with missing description and puzzle name to trigger errors
    shelf = new Fixture();
  }

  @Test
  void getDescriptionTest() {
    // Test valid description
    assertEquals("big fridge", fridge.describe());

    // Test for missing description should throw exception
    assertThrows(IllegalStateException.class, () -> {
      shelf.describe();
    });
  }

  @Test
  void getNameTest() {
    // Test valid name
    assertEquals("fridge", fridge.getName());

    // Test for missing name (empty or null) should throw exception
    assertThrows(IllegalStateException.class, () -> {
      shelf.getName();
    });
  }

  @Test
  void getStatesNameTest() {
    // Test valid states name
    assertEquals("closed", fridge.getStatesName());

    // Test for missing or invalid states name (empty or null)
    assertThrows(IllegalStateException.class, () -> {
      shelf.getStatesName();
    });
  }

  @Test
  void getPuzzleNameTest() {
    // Test valid puzzle name
    assertEquals("cold_storage", fridge.getPuzzleName());

    // Test for missing or invalid puzzle name (empty or null)
    assertThrows(NullPointerException.class, () -> {
      shelf.getPuzzleName();
    });
  }

  @Test
  void describeTest() {
    // Test valid description
    assertEquals("big fridge", fridge.describe());

    // Test for missing or invalid description
    assertThrows(IllegalStateException.class, () -> {
      shelf.describe();
    });
  }
}
