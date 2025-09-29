package GameEngine.Model;

/**
 * Interface implemented by all classes in the game.
 * Defines methods for retrieving the name, description, and picture of a game object.
 */
public interface IGameObject {

  /**
   * Generates a description of the game object.
   *
   * @return The full description of the object as a string
   */
  String describe();

  /**
   * Retrieves the identifying name of the game object.
   *
   * @return The name of the object
   */
  String getName();

  /**
   * Retrieves the path to the graphical representation of the game object.
   *
   * @return The path to the object's picture
   */
  String getPicture();
}