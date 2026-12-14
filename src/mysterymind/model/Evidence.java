package mysterymind.model;

/**
 * Represents a single piece of evidence/clue in a mystery case.
 * Inherits id, name, and description from GameItem.
 */
public class Evidence extends GameItem {
    private String locationFound;
    private String forensicNotes;
    private boolean investigated;
    private boolean hiddenClue;

    public Evidence(String id, String name, String locationFound, String description, String forensicNotes) {
        this(id, name, locationFound, description, forensicNotes, false);
    }

    public Evidence(String id, String name, String locationFound, String description,
            String forensicNotes, boolean hiddenClue) {
        super(id, name, description);
        this.locationFound = locationFound;
        this.forensicNotes = forensicNotes;
        this.investigated = false;
        this.hiddenClue = hiddenClue;
    }

    public boolean isHiddenClue() {
        return hiddenClue;
    }

    public void setHiddenClue(boolean hiddenClue) {
        this.hiddenClue = hiddenClue;
    }

    public String getLocationFound() {
        return locationFound;
    }

    public void setLocationFound(String locationFound) {
        this.locationFound = locationFound;
    }

    public String getForensicNotes() {
        return forensicNotes;
    }

    public void setForensicNotes(String forensicNotes) {
        this.forensicNotes = forensicNotes;
    }

    public boolean isInvestigated() {
        return investigated;
    }

    public void setInvestigated(boolean investigated) {
        this.investigated = investigated;
    }

    /**
     * Marks this clue as investigated by the detective.
     */
    public void investigate() {
        this.investigated = true;
    }

    @Override
    public String getFormattedSummary() {
        return getName() + " (Found at: " + locationFound + ") - "
                + (investigated ? "Investigated" : "Not yet examined");
    }

    @Override
    public String toString() {
        return getName() + (hiddenClue ? " [Scene Clue]" : " [Forensic]");
    }
}
