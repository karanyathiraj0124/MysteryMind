package mysterymind.model;

/**
 * Abstract base class for investigable game entities such as Evidence and Suspects.
 * Demonstrates Abstraction, Encapsulation, and Inheritance in OOP.
 */
public abstract class GameItem {
    private String id;
    private String name;
    private String description;

    public GameItem(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Polymorphic method overridden by subclasses to return formatted details.
     */
    public abstract String getFormattedSummary();
}
