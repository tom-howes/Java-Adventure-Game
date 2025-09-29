package GameEngine.Model;

import static org.junit.jupiter.api.Assertions.*;

import GameEngine.Controller.GameAppEngine;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import org.apache.commons.io.FileUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test suite for JSON handling in a vacuum.
 * Checks that invalid inputs are handled gracefully and that changes are saved correctly.
 */
class JsonParserTest {
  JsonParser jp;
  String TEST_FILE_NAME = "museum.json";

  /**
   * Setup.
   */
  @BeforeEach
  void setUp() throws IOException {
    jp = new JsonParser(TEST_FILE_NAME);
  }

  /**
   * Happy day Fixture import.
   */
  @Test
  void importFixtures() {
    ArrayList<Fixture> f = jp.importFixtures();
    assertEquals(1, f.size());
    assertEquals("Computer", f.getFirst().getName());
  }


  /**
   * Happy day Room import.
   */
  @Test
  void importRooms() throws IOException {
    ArrayList<Room> r = jp.importRooms(jp.importMonsters(), jp.importItems(),  jp.importFixtures(), jp.importPuzzles());
    assertEquals(4, r.size());
  }

  /**
   * Happy day Item import.
   */
  @Test
  void importItems() {
    jp.importItems();
    ArrayList<Item> r = jp.importItems();
    assertEquals(1, r.size());
  }

  /**
   * Happy day Monster import.
   */
  @Test
  void importMonsters() {
    jp.importMonsters();
    ArrayList<Monster> m = jp.importMonsters();
    assertNull(m);
  }

  /**
   * Happy day Puzzle import.
   */
  @Test
  void importPuzzles() throws JsonProcessingException {
    jp.importPuzzles();
    ArrayList<Puzzle> p = jp.importPuzzles();
    assertEquals(2, p.size());
  }

  /**
   * Checks that loading and saving produces similar JSON files.
   */
  @Test
  void testLoadAndSave() throws IOException {
    GameAppEngine g = new GameAppEngine("align_quest_game_elements.json", new InputStreamReader(System.in), System.out);
    g.saveToJson("test1.json");
    GameAppEngine g2 = new GameAppEngine("test1.json", new InputStreamReader(System.in), System.out);
    g2.saveToJson("test2.json");
    GameAppEngine g3 = new GameAppEngine("test2.json", new InputStreamReader(System.in), System.out);
    g3.saveToJson("test3.json");
    File f1 = new File("test1.json");
    File f2 = new File("test2.json");
    File f3 = new File("test3.json");
    assertTrue(FileUtils.contentEquals(f3, f1));
  }

  @Test
  void saveLoadTest2() throws IOException {
    GameAppEngine g = new GameAppEngine("align_quest_game_elements.json", new InputStreamReader(System.in), System.out);
    g.saveToJson("test1.json");
    g.saveGame();
    g.loadGame();
    g.saveToJson("test2.json");
    g.saveGame();
    // g.loadGame();
    g.saveToJson("test3.json");
  }

  /**
   * Test non-existent file.
   */
  @Test
  void fileNotFound() {
    assertThrows(IllegalArgumentException.class, () -> {
      jp = new JsonParser("this is not a file");
    });
  }

  /**
   * Test empty file.
   */
  @Test
  void emptyFile() throws IOException {
    jp = new JsonParser("bad_JSONs/completely_empty.json");
    assertThrows(IOException.class, () -> {
      jp.getScenarioName();
    });
  }

  /**
   * Test missing and incorrect version and missing name.
   */
  @Test
  void badVersion() throws IOException {
    jp = new JsonParser("bad_JSONs/missing_version.json");
    assertThrows(IOException.class, () -> {
      jp.getVersion();
    });
    jp = new JsonParser("bad_JSONs/missing_name.json");
    assertThrows(IOException.class, () -> {
      jp.getScenarioName();
    });
  }

  /**
   * Test no rooms
   */
  @Test
  void noRooms() throws IOException {
    jp = new JsonParser("bad_JSONs/no_rooms.json");
    assertThrows(IOException.class, () -> {
      jp.importRooms(jp.importMonsters(), jp.importItems(),  jp.importFixtures(), jp.importPuzzles());
    });
    jp = new JsonParser("bad_JSONs/room_field_empty.json");
    assertThrows(IOException.class, () -> {
      jp.importRooms(jp.importMonsters(), jp.importItems(),  jp.importFixtures(), jp.importPuzzles());
    });
  }

  /**
   * Test when a room contains an item or fixture that is not defined.
   */
  @Test
  void missingContents() throws IOException {
    jp = new JsonParser("bad_JSONs/missing_item.json");
    assertThrows(IOException.class, () -> {
      jp.importRooms(jp.importMonsters(), jp.importItems(),  jp.importFixtures(), jp.importPuzzles());
    });
    jp = new JsonParser("bad_JSONs/missing_fixture.json");
    assertThrows(IOException.class, () -> {
      jp.importRooms(jp.importMonsters(), jp.importItems(),  jp.importFixtures(), jp.importPuzzles());
    });
  }
}