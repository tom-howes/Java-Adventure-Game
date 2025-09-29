package GameEngine.Viewer;

import GameEngine.Controller.FileAccess;
import GameEngine.IGameFeatures;
import GameEngine.Model.AbstractItem;
import GameEngine.Model.HealthStatus;
import GameEngine.Model.IGameObject;
import GameEngine.Model.Item;
import GameEngine.Model.Player;
import GameEngine.Model.Room;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.TitledBorder;

/**
 * A graphical user interface for the game engine, displaying the game state and handling user interactions.
 * Implements IGameViewer and IGameFeatures to manage the game's visual representation and actions.
 * This class serves as the view component of the MVC architecture for the adventure game.
 */
public class GameViewer extends JFrame implements IGameViewer, IGameFeatures {

    // --- Constants ---
    private static final int FULL_WIDTH = 600;     // Width of the game window
    private static final int FULL_HEIGHT = 400;    // Height of the game window
    private static final int ICON_WIDTH = 200;     // Standard width for icons/images
    private static final int ICON_HEIGHT = 200;    // Standard height for icons/images

    // --- Core Components ---
    private final ActionListener controller;       // Handles game logic events
    private final String resourcesRoot;            // Root path for resource files
    private Player player;                         // Current player object
    private Room currentRoom;                      // Current room object

    // --- UI Elements ---
    // Navigation
    private JButton northButton;                   // Button to move north
    private JButton southButton;                   // Button to move south
    private JButton eastButton;                    // Button to move east
    private JButton westButton;                    // Button to move west
    private JPanel navigationPanel;                // Panel containing direction buttons

    // Main Panels
    private JPanel imagePanel;                     // Displays room images
    private JLabel imageLabel;                     // Label to hold room image
    private JTextArea descriptionText;             // Shows room descriptions
    private JPanel actionPanel;                    // Contains navigation and action buttons
    private JPanel playerPanel;                    // Displays player stats and inventory

    // Player UI
    private JPanel playerButtonPanel;              // Action buttons (Take, Examine, etc.)
    private JPanel inventoryButtonPanel;           // Inventory action buttons (Inspect, Use, etc.)
    private JList<Item> playerInventoryList;       // Player's inventory list
    private JLabel playerIcon;                     // Player health status icon
    private JLabel scoreLabel;                     // Player score display
    private JScrollPane inventoryScrollPane;       // Scrollable inventory view

    // Action Buttons
    private JButton takeButton;                    // Button to take items
    private JButton examineButton;                 // Button to examine objects
    private JButton answerButton;                  // Button to answer puzzles
    private JButton inspectButton;                 // Button to inspect inventory items
    private JButton useButton;                     // Button to use inventory items
    private JButton dropButton;                    // Button to drop inventory items

    // Save/Load Buttons
    private JButton saveButton;                    // Button to save game state
    private JButton loadButton;                    // Button to load game state

    // Room UI
    private JList<Item> roomItemsList;             // Items in the current room
    private JList<IGameObject> roomObjectsList;    // Objects in the current room

    /**
     * Constructs a new GameViewer with a given caption and controller.
     * Initializes the game window and sets up all UI components.
     *
     * @param caption    The title of the game window
     * @param controller The ActionListener to handle game commands
     */
    public GameViewer(String caption, ActionListener controller) {
        super(caption);
        this.setTitle(caption.replace("_", " ").toUpperCase()); // Format title by replacing underscores with spaces
        setSize(FULL_WIDTH, FULL_HEIGHT);
        setLocationRelativeTo(null);                           // Center window on screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new GridLayout(2, 2));                       // 2x2 grid layout for main panels
        createGrid();                                          // Set up the main panel grid
        createCompass();                                       // Create navigation compass
        createMenu();                                          // Set up menu bar

        // Apply borders to main panels
        descriptionText.setBorder(createBorder("Description"));
        playerPanel.setBorder(createBorder("Inventory"));
        imagePanel.setBorder(createBorder(""));

        this.controller = controller;
        this.resourcesRoot = FileAccess.getResourcesRoot(this); // Get path to resources
    }

    // --- UI Setup Methods ---

    /**
     * Sets up the main grid layout with panels for actions, image, player, and description.
     * Arranges the four main panels in a 2x2 grid.
     */
    private void createGrid() {
        // Create and add the action panel (top-left)
        actionPanel = createLabeledPanel("Controls");
        this.add(actionPanel);

        // Create and add the image panel (top-right)
        imagePanel = new JPanel();
        this.add(imagePanel);

        // Create and add the player panel (bottom-left)
        playerPanel = new JPanel();
        this.add(playerPanel);

        // Set up components for each panel
        setupPlayerButtons();
        setupPlayerPanel();
        setupDescriptionText();
    }

    /**
     * Configures the player action buttons and navigation panel within the action panel.
     * Initializes buttons for game actions like Take, Examine, Answer, and Save/Load.
     */
    private void setupPlayerButtons() {
        actionPanel.setLayout(new GridBagLayout());            // Use GridBagLayout for flexible positioning
        navigationPanel = new JPanel();                        // Panel for directional buttons
        actionPanel.add(navigationPanel);

        // Create panel for action buttons in a vertical layout
        playerButtonPanel = new JPanel();
        playerButtonPanel.setLayout(new GridLayout(5, 1));     // 5 rows, 1 column

        // Create and add action buttons
        takeButton = createButton("Take", "Take");
        playerButtonPanel.add(takeButton);

        examineButton = createButton("Examine", "Examine");
        playerButtonPanel.add(examineButton);

        answerButton = createButton("Answer", "Answer");
        playerButtonPanel.add(answerButton);

        // Create and add save/load buttons
        createSaveLoadButtons();
        actionPanel.add(playerButtonPanel);
    }

    /**
     * Sets up the player panel with inventory, save/load buttons, score, and icon.
     * Organizes player statistics and inventory management components.
     */
    private void setupPlayerPanel() {
        playerPanel.setLayout(new GridLayout(2, 2));           // 2x2 grid for player components
        
        // Set up inventory list with scrolling
        playerInventoryList = new JList<>();
        inventoryScrollPane = new JScrollPane(playerInventoryList);
        playerInventoryList.setBorder(createBorder("Inventory"));
        playerPanel.add(inventoryScrollPane);

        // Create panel for inventory action buttons
        inventoryButtonPanel = new JPanel();
        playerPanel.add(inventoryButtonPanel);

        // Add score label and player health icon
        createScoreLabel();
        createPlayerIcon();
        createImageLabel();

        // Create and add inventory action buttons
        inspectButton = createButton("Inspect", null);
        useButton = createButton("Use", null);
        dropButton = createButton("Drop", null);
        inventoryButtonPanel.add(inspectButton);
        inventoryButtonPanel.add(useButton);
        inventoryButtonPanel.add(dropButton);
    }

    /**
     * Initializes the room description text area.
     * Creates a non-editable text area for displaying room descriptions.
     */
    private void setupDescriptionText() {
        descriptionText = new JTextArea();
        descriptionText.setEditable(false);                    // Prevent user from editing text
        descriptionText.setLineWrap(true);                     // Enable text wrapping
        descriptionText.setWrapStyleWord(true);                // Wrap at word boundaries
        descriptionText.setOpaque(false);                      // Make background transparent
        descriptionText.setText("This is an example of a room description");
        this.add(descriptionText);                             // Add to main frame (bottom-right)
    }

    /**
     * Creates the navigation compass with directional buttons.
     * Sets up North, South, East, and West buttons in a BorderLayout.
     */
    private void createCompass() {
        navigationPanel.setLayout(new BorderLayout());         // Use BorderLayout for compass directions
        
        // Create directional buttons with images
        northButton = createImgButton("images/north.png", "North");
        eastButton = createImgButton("images/east.png", "East");
        southButton = createImgButton("images/south.png", "South");
        westButton = createImgButton("images/west.png", "West");
        
        // Add buttons to their respective positions
        navigationPanel.add(eastButton, BorderLayout.EAST);
        navigationPanel.add(westButton, BorderLayout.WEST);
        navigationPanel.add(northButton, BorderLayout.NORTH);
        navigationPanel.add(southButton, BorderLayout.SOUTH);
    }

    /**
     * Creates the menu bar with File options (About, Save, Load, Quit).
     * Sets up the main menu with game management options.
     */
    private void createMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu file = new JMenu("File");

        // About menu item
        JMenuItem about = new JMenuItem("About");
        about.addActionListener((event) -> JOptionPane.showMessageDialog(null,
                "CS 5004 Adventure Game by the Object-Oriented Professionals:\nTom Howes\nRyan Dunn\nJames Jacob"));
        file.add(about);

        // Save menu item
        JMenuItem save = new JMenuItem("Save");
        save.addActionListener((event) -> saveGame());
        file.add(save);

        // Load menu item
        JMenuItem load = new JMenuItem("Load");
        load.addActionListener((event) -> loadGame());
        file.add(load);

        // Quit menu item
        JMenuItem quit = new JMenuItem("Quit");
        quit.addActionListener((event) -> System.exit(0));
        file.add(quit);

        menuBar.add(file);
        this.setJMenuBar(menuBar);
    }

    // --- Helper Methods for UI Components ---

    /**
     * Creates an image-based button for navigation with improved error handling.
     * Loads an image from resources and configures button appearance.
     *
     * @param imgPath       The path to the button image resource
     * @param actionCommand The command to associate with the button
     * @return A configured JButton with the specified image
     */
    private JButton createImgButton(String imgPath, String actionCommand) {
        JButton button = new JButton();
        button.setActionCommand(actionCommand);
        try {
            ImageIcon img = new ImageIcon(getClass().getResource(imgPath));
            if (img.getImage() == null) {
                throw new NullPointerException("Image resource returned null");
            }
            button.setIcon(img);
        } catch (Exception ex) {
            // Log error if image loading fails
            System.err.println("Failed to load image for button at path '" + imgPath + "': " + ex.getMessage());
        }
        // Configure button appearance (borderless)
        button.setBorder(null);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        return button;
    }

    /**
     * Creates a standard text button with an optional action command.
     *
     * @param text          The button's display text
     * @param actionCommand The command to associate with the button (nullable)
     * @return A configured JButton
     */
    private JButton createButton(String text, String actionCommand) {
        JButton button = new JButton(text);
        if (actionCommand != null) {
            button.setActionCommand(actionCommand);
        }
        return button;
    }

    /**
     * Creates a JPanel with a titled border.
     *
     * @param title The title for the border
     * @return A configured JPanel
     */
    private JPanel createLabeledPanel(String title) {
        JPanel panel = new JPanel();
        panel.setBorder(createBorder(title));
        return panel;
    }

    /**
     * Creates a titled border for UI components.
     *
     * @param title The title to display on the border
     * @return A TitledBorder with the specified title
     */
    private TitledBorder createBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(title);
        border.setTitleJustification(TitledBorder.LEFT);
        border.setTitlePosition(TitledBorder.TOP);
        return border;
    }

    /**
     * Creates and adds save and load buttons to the player button panel.
     * Configures buttons for saving and loading game state.
     */
    private void createSaveLoadButtons() {
        saveButton = createButton("Save", "Save");
        saveButton.addActionListener(controller);
        loadButton = createButton("Restore", "Load");
        loadButton.addActionListener(controller);
        playerButtonPanel.add(saveButton);
        playerButtonPanel.add(loadButton);
    }

    /**
     * Creates and adds the score label to the player panel.
     * Initializes the display of player score.
     */
    private void createScoreLabel() {
        scoreLabel = new JLabel("Score: 0");
        playerPanel.add(scoreLabel);
    }

    /**
     * Creates and adds the player health icon to the player panel.
     * Loads the initial health status icon.
     */
    private void createPlayerIcon() {
        playerIcon = new JLabel(new ImageIcon(getClass().getResource("portraits/TIRED.png")));
        playerPanel.add(playerIcon);
    }

    /**
     * Creates and adds the image label to the image panel.
     * Initializes the component that will display room images.
     */
    private void createImageLabel() {
        imageLabel = new JLabel();
        imagePanel.add(imageLabel);
    }

    // --- Event Handling ---

    /**
     * Sets up action listeners for all interactive components.
     * Connects UI elements to their respective game actions.
     *
     * @param l The ActionListener to handle events (typically the controller)
     */
    public void setListeners(ActionListener l) {
        // Set up navigation button listeners
        northButton.addActionListener((event) -> attemptMove("North"));
        southButton.addActionListener((event) -> attemptMove("South"));
        eastButton.addActionListener((event) -> attemptMove("East"));
        westButton.addActionListener((event) -> attemptMove("West"));

        // Set up save/load button listeners
        saveButton.addActionListener((e) -> saveGame());
        loadButton.addActionListener((e) -> loadGame());

        // Set up take button listener
        takeButton.addActionListener((event) -> {
            JOptionPane.showMessageDialog(null, roomItemsList);  // Show available items
            AbstractItem item = roomItemsList.getSelectedValue();
            if (item != null) {
                attemptGetItem(item.getName());
            }
        });

        // Set up examine button listener
        examineButton.addActionListener((event) -> {
            JOptionPane.showMessageDialog(null, roomObjectsList); // Show available objects
            IGameObject object = roomObjectsList.getSelectedValue();
            if (object != null) {
                descriptionPopup(object);
            }
        });

        // Set up answer button listener
        answerButton.addActionListener((event) -> {
            String password = JOptionPane.showInputDialog(null, "password:");
            if (password != null) { // Prevent null from dialog cancel
                answer(password);
            }
        });

        // Set up inventory button listeners
        inspectButton.addActionListener((event) -> {
            AbstractItem item = playerInventoryList.getSelectedValue();
            if (item != null) {
                descriptionPopup(item);
            }
        });

        useButton.addActionListener((event) -> {
            Item item = playerInventoryList.getSelectedValue();
            if (item != null) {
                use(item.getName());
            }
        });

        dropButton.addActionListener((event) -> {
            Item item = playerInventoryList.getSelectedValue();
            if (item != null) {
                attemptDropItem(item.getName());
            }
        });
    }

    // --- Game State Updates ---

    /**
     * Updates the room display with the current room's details.
     * Refreshes description text, item lists, and room image.
     *
     * @param room The current room to display
     */
    @Override
    public void updateRoom(Room room) {
        this.currentRoom = room;
        descriptionText.setText(currentRoom.describe());           // Update room description
        roomItemsList = new JList<>(currentRoom.getRoomItems());   // Update room items list
        roomObjectsList = new JList<>(currentRoom.getRoomObjects()); // Update room objects list
        updateRoomImage();                                         // Update room image
    }

    /**
     * Updates the player's inventory and icon based on their current state.
     * Refreshes inventory list and health status icon.
     *
     * @param player The current player object
     */
    @Override
    public void updatePlayer(Player player) {
        this.player = player;
        // Update inventory display
        playerInventoryList = new JList<>(player.getInventory().toArray(new Item[0]));
        inventoryScrollPane.setViewportView(playerInventoryList);
        updatePlayerIcon();  // Update health status icon
    }

    /**
     * Updates the player's score display.
     * Updates the score label with the new value.
     *
     * @param newScore The new score to display
     */
    public void updateScore(int newScore) {
        scoreLabel.setText("Score: " + newScore);
    }

    /**
     * Updates the player icon based on their health status.
     * Changes the displayed portrait according to current health level.
     */
    private void updatePlayerIcon() {
        if (player == null) {
            return; // Prevent NullPointerException if player is not set
        }
        // Load appropriate health status image
        String file = "portraits/" + HealthStatus.statusFromHealth(player.getHealth()).name() + ".png";
        playerIcon.setIcon(new ImageIcon(getClass().getResource(file)));
    }

    /**
     * Updates the room image based on the current room's picture.
     * Loads, scales, and displays the room image with aspect ratio preservation.
     */
    private void updateRoomImage() {
        String pictureName = currentRoom.getPicture();
        String fileName = resourcesRoot + "resources/" + pictureName;
        Image image = new ImageIcon(fileName).getImage();
        
        // Calculate maximum dimensions while preserving aspect ratio
        int x_max = FULL_WIDTH / 2;
        int y_max = (int) (FULL_HEIGHT / 2.4);
        int x = image.getWidth(null);
        int y = image.getHeight(null);
        float frameAspect = (float) x_max / y_max;
        float imgAspect = (float) x / y;
        
        // Scale image to fit within available space
        if (frameAspect < imgAspect && x > x_max) {
            image = image.getScaledInstance(x_max, (int) (x_max / imgAspect), Image.SCALE_SMOOTH);
        }
        if (frameAspect > imgAspect && y > y_max) {
            image = image.getScaledInstance((int) (y_max * imgAspect), y_max, Image.SCALE_SMOOTH);
        }

        // Create and set image icon, using default if necessary
        ImageIcon roomPicture = new ImageIcon(image);
        if (roomPicture.getIconHeight() > 0) {
            imageLabel.setIcon(roomPicture);
        } else {
            // Use generic location image if room image cannot be loaded
            ImageIcon defaultPicture = new ImageIcon(getClass().getResource("images/generic_location.png"));
            imageLabel.setIcon(defaultPicture);
        }
    }

    // --- IGameViewer and IGameFeatures Implementation ---

    /**
     * Displays the viewer window.
     * Makes the game window visible on screen.
     */
    public void display() {
        this.setVisible(true);
    }

    /**
     * Shows a message dialog to the user.
     * Displays informational messages in a popup dialog.
     *
     * @param message The message to display
     */
    @Override
    public void updateMessage(String message) {
        JOptionPane.showMessageDialog(null, message);
    }

    /**
     * Attempts to move the player in a specified direction.
     * Sends a move command to the controller.
     *
     * @param direction The cardinal direction (North, South, East, West, or N, S, E, W)
     */
    @Override
    public void attemptMove(String direction) {
        ActionEvent e = new ActionEvent(controller, 3, direction);
        controller.actionPerformed(e);
    }

    /**
     * Attempts to add an item to the player's inventory.
     * Sends a take command to the controller.
     *
     * @param target The name of the item to take
     */
    @Override
    public void attemptGetItem(String target) {
        ActionEvent e = new ActionEvent(controller, 0, "Take:" + target);
        controller.actionPerformed(e);
    }

    /**
     * Attempts to drop an item into the current room.
     * Sends a drop command to the controller.
     *
     * @param target The name of the item to drop
     */
    @Override
    public void attemptDropItem(String target) {
        ActionEvent e = new ActionEvent(controller, 2, "Drop:" + target);
        controller.actionPerformed(e);
    }

    /**
     * Attempts to use an item on a game object.
     * Sends a use command to the controller.
     *
     * @param target The name of the item to use
     */
    @Override
    public void use(String target) {
        ActionEvent e = new ActionEvent(controller, 0, "Use:" + target);
        controller.actionPerformed(e);
    }

    /**
     * Attempts to solve a puzzle with a text answer.
     * Sends an answer command to the controller.
     *
     * @param password The password to submit
     */
    @Override
    public void answer(String password) {
        ActionEvent e = new ActionEvent(controller, 1, "Answer:" + password);
        controller.actionPerformed(e);
    }

    /**
     * Saves the current game state to a restore point.
     * Sends a save command to the controller.
     */
    @Override
    public void saveGame() {
        ActionEvent e = new ActionEvent(controller, 0, "Save");
        controller.actionPerformed(e);
    }

    /**
     * Loads a previously saved game state.
     * Sends a load command to the controller.
     */
    @Override
    public void loadGame() {
        ActionEvent e = new ActionEvent(controller, 0, "Load");
        controller.actionPerformed(e);
    }

    /**
     * Appends a message to the description text area.
     * Adds a new message with spacing to the room description.
     *
     * @param msg The message to append
     */
    @Override
    public void appendMessage(String msg) {
        descriptionText.setText(descriptionText.getText() + "\n\n" + msg);
    }

    /**
     * Displays a popup with an object's description and image.
     * Creates a new window showing details about a game object.
     *
     * @param object The game object to describe
     */
    public void descriptionPopup(IGameObject object) {
        // Create a new window for the object description
        JFrame itemInfo = new JFrame(object.getName());
        itemInfo.setLocationRelativeTo(null);
        itemInfo.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        itemInfo.setLayout(new FlowLayout());

        // Load and scale object image
        JLabel imageLabel = new JLabel();
        String fileName = resourcesRoot + "resources/" + object.getPicture();
        Image objectImage = new ImageIcon(fileName).getImage()
                .getScaledInstance(ICON_WIDTH, ICON_HEIGHT, Image.SCALE_SMOOTH);
        Icon icon = new ImageIcon(objectImage);
        imageLabel.setIcon(icon);

        // Create text area for object description
        JTextArea descriptionText = new JTextArea();
        descriptionText.setSize(ICON_WIDTH, ICON_HEIGHT);
        descriptionText.setEditable(false);
        descriptionText.setLineWrap(true);
        descriptionText.setWrapStyleWord(true);
        descriptionText.setText(object.describe());

        // Add close button
        JButton ok = createButton("Close", null);
        ok.addActionListener((event) -> itemInfo.dispose());

        // Add components to window and display
        itemInfo.add(imageLabel);
        itemInfo.add(descriptionText);
        itemInfo.add(ok);
        itemInfo.pack();
        itemInfo.setVisible(true);
    }
}