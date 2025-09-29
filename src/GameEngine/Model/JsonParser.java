package GameEngine.Model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

/**
 * A functional parser for JSON files representing adventure game states.
 * Provides methods to serialize, deserialize, save, load, and initialize game objects from JSON data.
 */
public class JsonParser {

    private final String fileName;    // The name of the JSON file to parse
    private final JsonNode root;      // The root node of the parsed JSON tree
    public ObjectMapper objectMapper; // The Jackson ObjectMapper for JSON operations

    /**
     * Constructs a JSON parser to import and validate scenario data.
     *
     * @param fileName The path to the .json file to be parsed
     * @throws IOException If the file is not a valid JSON file or cannot be read
     * @throws IllegalArgumentException If the file does not have a .json extension
     */
    public JsonParser(String fileName) throws IOException {
        if (!fileName.endsWith(".json")) {
            throw new IllegalArgumentException("File is not a json file...");
        }
        this.fileName = fileName;
        this.objectMapper = new ObjectMapper();
        this.initializeMapper();
        this.root = objectMapper.readTree(new File(fileName));
    }

    /**
     * Reads the scenario name from the JSON file.
     *
     * @return The scenario name as a string
     * @throws IOException If the scenario name is missing or empty in the JSON file
     */
    public String getScenarioName() throws IOException {
        JsonNode node = root.get("name");
        if (node == null) {
            throw new IOException(fileName + " does not contain a scenario name...");
        }
        String scenarioName = node.asText();
        if (scenarioName.isEmpty()) {
            throw new IOException("Scenario name is empty...");
        }
        return scenarioName;
    }

    /**
     * Reads the version number from the JSON file.
     *
     * @return The version number as a string
     * @throws IOException If the version number is missing or blank in the JSON file
     */
    public String getVersion() throws IOException {
        JsonNode node = root.get("version");
        if (node == null) {
            throw new IOException(fileName + " does not contain a version number...");
        }
        String version = node.asText();
        if (version.isBlank()) {
            throw new IOException("Missing version...");
        }
        return version;
    }

    /**
     * Initializes the Jackson ObjectMapper for JSON parsing.
     * Configures the mapper to ignore unknown properties during deserialization.
     */
    private void initializeMapper() {
        objectMapper = new ObjectMapper();
        // Set the deserializer to ignore unknown fields.
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /**
     * Reads the list of fixtures from the JSON file.
     * The list can be empty if no fixtures are defined.
     *
     * @return An ArrayList of Fixture objects
     */
    public ArrayList<Fixture> importFixtures() {
        JsonNode fixtureNode = root.get("fixtures");
        return objectMapper.convertValue(fixtureNode,
                new TypeReference<>() {
                });
    }

    /**
     * Reads the list of rooms from the JSON file and populates them with items, fixtures, monsters, and puzzles.
     * Objects placed into rooms are not copies and are directly referenced.
     *
     * @param monsters The previously loaded monsters to place into rooms
     * @param items The previously loaded items to place into rooms
     * @param fixtures The previously loaded fixtures to place into rooms
     * @param puzzles The previously loaded puzzles to place into rooms
     * @return An ArrayList of Room objects
     * @throws IOException If no rooms are defined in the scenario or if referenced objects are undefined
     */
    public ArrayList<Room> importRooms(ArrayList<Monster> monsters, ArrayList<Item> items,
                                       ArrayList<Fixture> fixtures, ArrayList<Puzzle> puzzles) throws IOException {
        ArrayList<Room> rooms = new ArrayList<>();
        JsonNode roomNode = root.get("rooms");
        if (roomNode == null || roomNode.isEmpty()) {
            throw new IOException("Scenario must contain rooms...");
        }
        for (JsonNode room : roomNode) {
            Room newRoom = objectMapper.treeToValue(room, Room.class);
            // TODO: We may be able to refactor this with generics and lambdas, lots of reused code.
            // Add Fixtures
            for (String fixtureName : room.get("fixtures").asText().split(", ")) {
                boolean flag = false;
                for (Fixture f : fixtures) {
                    if (f.getName().equalsIgnoreCase(fixtureName)) {
                        newRoom.addFixture(f);
                        flag = true;
                    }
                }
                if (!flag && !fixtureName.equals("null")) {
                    throw new IOException(fixtureName + " is referenced but not defined...");
                }
            }

            // Add Monster
            if (!room.get("monster").isNull()) {
                boolean flag = false;
                for (Monster m : monsters) {
                    if (m.getName().equalsIgnoreCase(room.get("monster").asText())) {
                        newRoom.setMonster(m);
                        flag = true;
                    }
                }
                if (!flag) {
                    throw new IOException(room.get("monster") + " is referenced but not defined...");
                }
            }

            // Add Puzzle
            if (!room.get("puzzle").isNull()) {
                boolean flag = false;
                for (Puzzle p : puzzles) {
                    if (p.getName().equalsIgnoreCase(room.get("puzzle").asText())) {
                        newRoom.setPuzzle(p);
                        flag = true;
                    }
                }
                if (!flag) {
                    throw new IOException(room.get("puzzle") + " is referenced but not defined...");
                }
            }

            // Add items
            for (String itemName : room.get("items").asText().split(", ")) {
                boolean flag = false;
                for (Item i : items) {
                    if (i.getName().equalsIgnoreCase(itemName)) {
                        newRoom.addItem(i);
                        flag = true;
                    }
                }
                if (!flag && !itemName.equals("null")) {
                    throw new IOException(itemName + " is referenced but not defined...");
                }
            }

            // Add Exits
            ArrayList<String> cardinals = new ArrayList<>(Arrays.asList("N", "S", "E", "W"));
            HashMap<String, Integer> exits = new HashMap<>();
            for (String cardinal : cardinals) {
                exits.put(cardinal, room.get(cardinal).asInt());
            }
            newRoom.setExits(exits);
            rooms.add(newRoom);
        }
        return rooms;
    }

    /**
     * Reads the list of items from the JSON file.
     * The list can be empty if no items are defined.
     *
     * @return An ArrayList of Item objects
     */
    public ArrayList<Item> importItems() {
        JsonNode itemNode = root.get("items");
        return objectMapper.convertValue(itemNode,
                new TypeReference<>() {
                });
    }

    /**
     * Reads the list of monsters from the JSON file.
     * The list can be empty if no monsters are defined.
     *
     * @return An ArrayList of Monster objects
     */
    public ArrayList<Monster> importMonsters() {
        JsonNode monsterNode = root.get("monsters");
        return objectMapper.convertValue(monsterNode,
                new TypeReference<>() {
                });
    }

    /**
     * Reads the list of puzzles from the JSON file and populates them with their solution items.
     * The list can be empty if no puzzles are defined.
     *
     * @return An ArrayList of Puzzle objects
     * @throws JsonProcessingException If there is a formatting issue with the JSON file
     */
    public ArrayList<Puzzle> importPuzzles() throws JsonProcessingException {
        ArrayList<Puzzle> puzzles = new ArrayList<>();
        JsonNode puzzleNode = root.get("puzzles");
        for (JsonNode puzzle : puzzleNode) {
            Puzzle p = objectMapper.treeToValue(puzzle, Puzzle.class);
            String solutionName = puzzle.get("solution").asText();
            if (solutionName.startsWith("'")) {
                p.setSolution(solutionName);
            } else {
                for (Item item : importItems()) {
                    if (item.getName().equals(solutionName)) {
                        p.setSolution(item);
                    }
                }
            }
            puzzles.add(p);
        }
        return puzzles;
    }

    /**
     * Imports the player data from a save file.
     *
     * @return The deserialized Player object, or null if no player data is found
     * @throws JsonProcessingException If the JSON formatting is incompatible
     */
    public Player importPlayer() throws JsonProcessingException {
        JsonNode node = root.get("player");
        if (node == null) {
            return null;
        }
        return objectMapper.treeToValue(node, Player.class);
    }

    /**
     * Retrieves the current room number from the JSON file.
     *
     * @return The stored current room number, or -1 if not found
     * @throws JsonProcessingException If the JSON input fails to parse
     */
    public int getCurrentRoom() throws JsonProcessingException {
        JsonNode node = root.get("current_room");
        if (node == null) {
            return -1;
        }
        return objectMapper.treeToValue(node, int.class);
    }
}