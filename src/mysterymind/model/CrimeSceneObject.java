package mysterymind.model;

/**
 * Represents an interactive clickable object inside a Crime Scene.
 * Inherits id, name, and description from GameItem.
 * Some objects conceal a hidden Evidence clue that can be discovered once.
 */
public class CrimeSceneObject extends GameItem {

    public enum ObjectType {
        LETTER,
        GLASS,
        PHOTO,
        FOOTPRINTS,
        KEY,
        WATCH
    }

    private ObjectType objectType;
    private String locationHint;
    private int relX;
    private int relY;
    private int relWidth;
    private int relHeight;
    private Evidence hiddenClue;
    private boolean inspected;
    private boolean hiddenClueClaimed;

    public CrimeSceneObject(String id, String name, ObjectType objectType, String locationHint,
            String description, int relX, int relY, int relWidth, int relHeight, Evidence hiddenClue) {
        super(id, name, description);
        this.objectType = objectType;
        this.locationHint = locationHint;
        this.relX = relX;
        this.relY = relY;
        this.relWidth = relWidth;
        this.relHeight = relHeight;
        this.hiddenClue = hiddenClue;
        this.inspected = false;
        this.hiddenClueClaimed = false;
    }

    public ObjectType getObjectType() {
        return objectType;
    }

    public String getLocationHint() {
        return locationHint;
    }

    public int getRelX() {
        return relX;
    }

    public int getRelY() {
        return relY;
    }

    public int getRelWidth() {
        return relWidth;
    }

    public int getRelHeight() {
        return relHeight;
    }

    public boolean hasHiddenClue() {
        return hiddenClue != null;
    }

    public Evidence getHiddenClue() {
        return hiddenClue;
    }

    public boolean isInspected() {
        return inspected;
    }

    public boolean isHiddenClueClaimed() {
        return hiddenClueClaimed;
    }

    /**
     * Marks this object as inspected and claims its hidden clue if not already claimed.
     * Prevents already discovered clues from being counted twice.
     *
     * @return true if a new hidden clue was discovered on this inspection
     */
    public boolean inspectObject() {
        this.inspected = true;
        if (hiddenClue != null && !hiddenClueClaimed) {
            hiddenClueClaimed = true;
            hiddenClue.investigate();
            return true;
        }
        return false;
    }

    public void reset() {
        this.inspected = false;
        this.hiddenClueClaimed = false;
        if (hiddenClue != null) {
            hiddenClue.setInvestigated(false);
        }
    }

    @Override
    public String getFormattedSummary() {
        String clueNote = hasHiddenClue()
                ? (hiddenClueClaimed ? "Hidden clue discovered" : "May conceal a clue")
                : "Scene observation";
        return getName() + " (" + locationHint + ") - "
                + (inspected ? "Inspected" : "Unchecked") + " [" + clueNote + "]";
    }
}
