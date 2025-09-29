package GameEngine.Model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializable;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import java.io.IOException;
import java.util.Objects;

/**
 * Class to represent an item that can be picked up and used in the game.
 * Items can be used to solve puzzles or put monsters to sleep, and have attributes like usage limits and point values.
 */
public class Item extends AbstractItem implements JsonSerializable, IGameObject {

    final private int maxUses;       // Maximum number of times the item can be used
    private final int value;         // Point value of the item when used or collected
    private final int remainingUses; // Number of remaining uses for the item
    private final String onUse;      // Text description of what happens when the item is used

    /**
     * Constructor for creating an item from JSON import.
     * Initializes the item with all necessary attributes for gameplay.
     *
     * @param name          The unique name of the item
     * @param description   A detailed description of the item to be shown to the player
     * @param weight        The weight of the item, used for inventory constraints
     * @param picture       The path to the graphical representation of the item
     * @param maxUses       The maximum number of times the item can be used
     * @param remainingUses The remaining number of uses for the item
     * @param value         The point value awarded when the item is used or collected
     * @param onUse         The text description of what happens when the item is used
     */
    @JsonCreator
    public Item(
            @JsonProperty("name") String name,
            @JsonProperty("description") String description,
            @JsonProperty("weight") int weight,
            @JsonProperty("picture") String picture,
            @JsonProperty("max_uses") int maxUses,
            @JsonProperty("uses_remaining") int remainingUses,
            @JsonProperty("value") int value,
            @JsonProperty("when_used") String onUse
    ) {
        super(name, description, weight, picture);
        this.maxUses = maxUses;
        this.remainingUses = remainingUses;
        this.value = value;
        this.onUse = onUse;
    }

    /**
     * Returns a string representation of the item.
     *
     * @return The name of the item as a string
     */
    @Override
    public String toString() {
        return getName();
    }

    /**
     * Serializes the item to JSON format.
     * Writes the item's attributes as a JSON object.
     *
     * @param gen The JSON generator to write to
     * @param ser The serializer provider
     * @throws IOException If an I/O error occurs during serialization
     */
    @Override
    public void serialize(JsonGenerator gen, SerializerProvider ser) throws IOException {
        gen.writeStartObject();
        gen.writeStringField("name", getName());
        gen.writeNumberField("weight", getWeight());
        gen.writeNumberField("max_uses", maxUses);
        gen.writeNumberField("uses_remaining", remainingUses);
        gen.writeNumberField("value", value);
        gen.writeStringField("when_used", onUse);
        gen.writeStringField("description", describe());
        gen.writeStringField("picture", getPicture());
        gen.writeEndObject();
    }

    /**
     * Serializes the item to JSON with type information.
     * Currently unimplemented as a placeholder for Jackson serialization.
     *
     * @param jsonGenerator The JSON generator to write to
     * @param serializerProvider The serializer provider
     * @param typeSerializer The type serializer for polymorphic serialization
     * @throws IOException If an I/O error occurs during serialization
     */
    @Override
    public void serializeWithType(JsonGenerator jsonGenerator, SerializerProvider serializerProvider,
                                  TypeSerializer typeSerializer) throws IOException {
    }

    /**
     * Retrieves the maximum number of uses for the item.
     *
     * @return The maximum number of uses initially set for the item
     */
    public int getMaxUses() {
        return maxUses;
    }

    /**
     * Retrieves the number of remaining uses for the item.
     *
     * @return The remaining number of uses for the item
     */
    public int getRemainingUses() {
        return remainingUses;
    }

    /**
     * Retrieves the point value of the item.
     * This value is added to the player's score when the item is used or collected.
     *
     * @return The point value of the item
     */
    public int getValue() {
        return value;
    }

    /**
     * Retrieves the text description of what happens when the item is used.
     *
     * @return The description of the item's effect when used
     */
    public String getOnUse() {
        return onUse;
    }

    /**
     * Compares this item to another object for equality.
     * Two items are considered equal if they have the same name, max uses, and value.
     *
     * @param o The object to compare with
     * @return True if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Item item = (Item) o;
        return maxUses == item.maxUses && value == item.value && ((Item) o).getName().equals(getName());
    }

    /**
     * Generates a hash code for the item.
     * Based on the max uses, value, and onUse attributes.
     *
     * @return The hash code of the item
     */
    @Override
    public int hashCode() {
        return Objects.hash(maxUses, value, onUse);
    }
}