Homework 9
Ryan Dunn
Thomas Howes
James Jacob
Object Oriented Professionals.

~~ INSTRUCTIONS ~~

 - src/main contains an example entry use of the GameEngine.
 - To run uncompiled, specify arguments using "Run with Arguments" or run configurations.
 - Our updated diagrams are in "hw-9-uml_and_scenarios.pdf"

 - game_engine.jar usage:
 -- >>>java -jar game_engine.jar <scenario> <display type>
 -- Display types: --text, --graphics, and --batch <input> <output (optional)>
 - Images must be placed in root/resources/ and scenario .json files in root alongside .jar.

~~ SAVING AND RESTORING ~~

The player is able to keep 1 restore point by clicking the "SAVE" button.
This restore point can be re-activated at any time by clicking "RESTORE."
The save is written as a .JSON file which may be restored again if the same scenario is launched.


~~ IMPLEMENTATION NOTES ~~

For Homework 9, we made small changes to the model, and one major change to our controller.

The controller now extends ActionListener, and implements executeCommand.
GameEngineApp.executeCommand(ActionEvent) processes ActionEvent objects from the viewer
similar to how the main loop worked with text and batch I/O.

The instructions sent to the model are the same regardless of I/O mode.

In accordance with the MVC pattern, the view implements IGameViewer which the controller
is aware of. Both the controller and the viewer implement IGameFeatures.
The functions in IGameFeatures formerly returned Strings, but they now return void.
The strings are instead stored in the controller, and the controller instructs the view to update
when relevant information in the model has changed.

The controller provides information to the viewer in the form of SAFE DEEP copies of the
Player object and the current Room object. An IGameViewer may display that information in any way,
but any tampering with those objects and their contained items cannot influence the Model.

~~ ADDITIONAL RESOURCES ~~
Updated UML diagrams (including an updated, design-focused sequence diagram)
and mockups of our early stage UI, can be found in the file:
    homework-9-uml-and-ui.pdf