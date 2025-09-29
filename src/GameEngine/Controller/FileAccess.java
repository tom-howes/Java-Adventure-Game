package GameEngine.Controller;

import java.io.File;
import java.net.URISyntaxException;

/**
 * Abstract utility class for handling file system access operations in the game engine.
 * Provides methods to determine the root directory of resources, supporting both JAR and development environments.
 */
public abstract class FileAccess {

    // Constants for file handling
    private static final String JAR_EXTENSION = ".jar"; // File extension for JAR files
    private static final String OUTPUT_DIR = "out";     // Output directory in development builds
    private static final String PATH_SEPARATOR = File.separator; // Platform-independent path separator

    /**
     * Retrieves the root directory path containing resources for the given object's class.
     * Works with both JAR file execution and development environment scenarios.
     *
     * @param object The object whose class location  ill be used to determine the resources root
     * @return The path to the resources root directory, or an empty string if the path cannot be determined
     */
    public static String getResourcesRoot(Object object) {
        if (object == null) {
            return ""; // Return empty string if input is null to avoid NullPointerException
        }

        try {
            File codeSourceFile = getCodeSourceFile(object);
            String filePath = codeSourceFile.toString();

            if (isRunningFromJar(filePath)) {
                return getParentDirectory(filePath) + PATH_SEPARATOR;
            } else {
                return getPathBeforeOutputDir(filePath);
            }
        } catch (URISyntaxException e) {
            return ""; // Return empty string on URI syntax error instead of throwing exception
        }
    }

    /**
     * Extracts the File object representing the code source location of the given object’s class.
     *
     * @param object The object whose code source is to be retrieved
     * @return A File object representing the code source location
     * @throws URISyntaxException If the URI syntax is invalid
     */
    private static File getCodeSourceFile(Object object) throws URISyntaxException {
        return new File(object.getClass()
                .getProtectionDomain()
                .getCodeSource()
                .getLocation()
                .toURI());
    }

    /**
     * Determines if the application is running from a JAR file.
     *
     * @param filePath The file path to check
     * @return True if the path ends with the JAR extension, false otherwise
     */
    private static boolean isRunningFromJar(String filePath) {
        return filePath.endsWith(JAR_EXTENSION);
    }

    /**
     * Extracts the parent directory from the given file path.
     *
     * @param filePath The full file path
     * @return The parent directory path
     */
    private static String getParentDirectory(String filePath) {
        return filePath.substring(0, filePath.lastIndexOf(PATH_SEPARATOR));
    }

    /**
     * Extracts the path up to, but not including, the 'out' directory for development builds.
     *
     * @param filePath The full file path
     * @return The path before the 'out' directory, or the full path if 'out' is not found
     */
    private static String getPathBeforeOutputDir(String filePath) {
        int outputIndex = filePath.lastIndexOf(OUTPUT_DIR);
        return outputIndex == -1 ? filePath : filePath.substring(0, outputIndex);
    }
}