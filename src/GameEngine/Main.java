package GameEngine;

import GameEngine.Controller.GameAppEngine;
import GameEngine.Viewer.GameViewer;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;

/**
 * Example of entrypoint for GameAppEngine.
 * Handles command-line arguments to launch the game in text, graphics, or batch mode.
 */
public class Main {

    // --- Constants ---
    private static final int MIN_ARGS = 2; // Minimum number of command-line arguments required
    private static final int MAX_ARGS = 4; // Maximum number of command-line arguments allowed
    
    private static final String USAGE_MESSAGE = """
        Invalid command-line arguments!
        Allowable formats:
        -jar game_engine <scenario>.json -text
        -jar game_engine <scenario>.json -graphics
        -jar game_engine <scenario>.json -batch <commandlist>.txt
        -jar game_engine <scenario>.json -batch <commandlist>.txt <output_file>
        """; // Usage message displayed for invalid arguments

    /**
     * A basic example of entry into the game engine using terminal IO.
     * Parses command-line arguments to determine the game mode and scenario file.
     *
     * @param args The list of launch arguments (scenario file, mode, optional batch file, and output file)
     * @throws IOException If the scenario JSON file or batch file fails to load
     */
    public static void main(String[] args) throws IOException {
        // Validate the number of arguments
        if (!isValidArgumentCount(args)) {
            informBadArguments();
            return;
        }

        String scenarioName = args[0]; // Extract scenario file name
        String viewMode = args[1];     // Extract view mode

        // Launch the appropriate game mode based on viewMode
        switch (viewMode) {
            case "-text" -> runTextMode(scenarioName);
            case "-graphics" -> runGraphicsMode(scenarioName);
            case "-batch" -> runBatchMode(scenarioName, args[2]);
            default -> informBadArguments();
        }
    }

    /**
     * Displays an error message with usage instructions if startup fails due to invalid arguments.
     * Exits the application with a non-zero status code.
     */
    private static void informBadArguments() {
        System.out.println(USAGE_MESSAGE); // Print usage instructions
        System.exit(1);                    // Exit with error status
    }

    /**
     * Runs the game in text mode using terminal input and output.
     *
     * @param scenarioName The name of the scenario JSON file to load
     * @throws IOException If the scenario file fails to load
     */
    private static void runTextMode(String scenarioName) throws IOException {
        GameAppEngine gc = new GameAppEngine(scenarioName,
            new InputStreamReader(System.in), System.out); // Initialize game engine with terminal IO
        gc.start(); // Start the game in text mode
    }

    /**
     * Runs the game in graphics mode with a GUI viewer.
     *
     * @param scenarioName The name of the scenario JSON file to load
     * @throws IOException If the scenario file fails to load
     */
    private static void runGraphicsMode(String scenarioName) throws IOException {
        GameAppEngine gc = new GameAppEngine(scenarioName,
            new InputStreamReader(System.in), System.out); // Initialize game engine
        // Create viewer with scenario name (without extension) as the title
        GameViewer view = new GameViewer(scenarioName.substring(0, scenarioName.lastIndexOf(".")),
            gc);
        gc.setViewer(view); // Link viewer to the game engine
        view.display();     // Display the graphical viewer
    }

    /**
     * Runs the game in batch mode using a predefined command list.
     *
     * @param scenarioName The name of the scenario JSON file to load
     * @param batchSource The path to the batch command file
     * @throws IOException If the scenario file or batch file fails to load
     */
    private static void runBatchMode(String scenarioName, String batchSource) throws IOException {
        File batchFile = new File(batchSource);
        // Check if the batch file exists
        if (!batchFile.exists()) {
            System.err.println("File does not exist: " + batchFile);
        }
        Reader in = new InputStreamReader(new FileInputStream(batchFile)); // Read commands from batch file
        Appendable out = System.out; // Default output to console
        GameAppEngine gc = new GameAppEngine(scenarioName, in, out); // Initialize game engine with batch IO
        gc.start(); // Start the game in batch mode
    }

    /**
     * Validates the number of command-line arguments provided.
     *
     * @param args The array of command-line arguments
     * @return True if the argument count is within the valid range, false otherwise
     */
    private static boolean isValidArgumentCount(String[] args) {
        return args.length >= MIN_ARGS && args.length <= MAX_ARGS; // Check against min and max argument counts
    }

    /**
     * Determines the output stream for batch mode based on command-line arguments.
     *
     * @param args The array of command-line arguments
     * @return An Appendable representing the output stream (file or console)
     * @throws IOException If the output file cannot be created or written to
     */
    private static Appendable determineOutputStream(String[] args) throws IOException {
        if (args.length == 4) {
            return new OutputStreamWriter(new FileOutputStream(args[3])); // Use file output if specified
        }
        return System.out; // Default to console output
    }
}