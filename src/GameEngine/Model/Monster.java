package GameEngine.Model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Class to represent a Monster that can affect the room and attack the player.
 * Extends AbstractPuzzle to inherit puzzle-solving behavior; the player must use an item to deal with the monster.
 */
public class Monster extends AbstractPuzzle {

    @JsonProperty("attack")
    private final String attackDescription; // Description of the monster's attack
    private final int damage;               // Damage dealt to the player by the monster
    @JsonProperty("can_attack")
    private boolean canAttack;              // Indicates if the monster can currently attack
    private Item solution;                  // The item required to solve the monster puzzle

    /**
     * Constructs a Monster object from JSON data.
     * Initializes the monster with attributes for its behavior and effects in the game.
     *
     * @param picture           The path to the graphical representation of the monster
     * @param attackDescription The description returned when the monster attacks
     * @param canAttack         Whether the monster can currently attack the player
     * @param damage            The amount of damage dealt to the player by the monster
     * @param effectText        The message returned when the monster is active
     * @param description       The description returned when examining the monster
     * @param value             The point value awarded upon solving the monster puzzle
     * @param solutionName      The name of the solution item or string
     * @param affectsTarget     Whether the monster affects its target room
     * @param affectsPlayer     Whether the monster affects the player (e.g., by dealing damage)
     * @param active            Whether the monster is currently active and affecting the environment
     * @param name              The unique name of the monster
     * @param targetName        The name of the room that the monster affects
     */
    @JsonCreator
    public Monster(
            @JsonProperty("picture") String picture,
            @JsonProperty("attack") String attackDescription,
            @JsonProperty("can_attack") boolean canAttack,
            @JsonProperty("damage") int damage,
            @JsonProperty("effects") String effectText,
            @JsonProperty("description") String description,
            @JsonProperty("value") int value,
            @JsonProperty("solution") String solutionName,
            @JsonProperty("affects_target") boolean affectsTarget,
            @JsonProperty("affects_player") boolean affectsPlayer,
            @JsonProperty("active") boolean active,
            @JsonProperty("name") String name,
            @JsonProperty("target") String targetName
    ) {
        // The mandatory fields of the JSON file:
        super(name, description, affectsTarget, affectsPlayer, value,
                active, effectText, targetName, solutionName, picture);
        this.attackDescription = attackDescription;
        this.canAttack = canAttack;
        this.damage = damage;
    }

    /**
     * Describes the monster based on its active status.
     * Returns the effects message if the monster is active; otherwise, returns the standard description.
     *
     * @return The description or effects message of the monster
     */
    public String describe() {
        if (getActive()) {
            return getEffects();
        }
        return super.describe();
    }

    /**
     * Retrieves the description of the monster's attack.
     *
     * @return The attack description as a string
     * @throws IllegalArgumentException If the attack description is null
     */
    public String getAttackDescription() {
        if (this.attackDescription == null) {
            throw new IllegalArgumentException("Attack description cannot be null");
        }
        return this.attackDescription;
    }

    /**
     * Retrieves whether the monster can currently attack the player.
     *
     * @return True if the monster can attack, false otherwise
     */
    boolean getCanAttack() {
        return this.canAttack;
    }

    /**
     * Sets whether the monster is allowed to attack the player.
     *
     * @param state True to allow the monster to attack, false to prevent it
     */
    void setCanAttack(boolean state) {
        this.canAttack = state;
    }

    /**
     * Retrieves the damage dealt by the monster to the player.
     * Returns the damage value if the monster is active, can attack, and affects the player; otherwise, returns 0.
     *
     * @return The amount of damage to be dealt to the player
     */
    public int dealDamage() {
        if (canAttack && getActive() && getAffectsPlayer()) {
            return damage;
        }
        return 0;
    }

    /**
     * Attempts to solve the monster puzzle by using an item.
     * Deactivates the monster if the provided item matches the solution.
     *
     * @param solutionItem The item to attempt solving the monster puzzle with
     * @return True if the monster is put to sleep (solved), false otherwise
     */
    boolean solve(Item solutionItem) {
        if (!this.getActive()) {
            return false;
        }
        if (super.getSolutionName().equalsIgnoreCase(solutionItem.getName())) {
            this.setActive(false);
            return true;
        }
        return false;
    }

    /**
     * Returns a string representation of the monster.
     *
     * @return The name of the monster
     */
    @Override
    public String toString() {
        return getName();
    }
}