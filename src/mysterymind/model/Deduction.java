package mysterymind.model;

/**
 * Represents a logical deduction formed by connecting two pieces of evidence on the Evidence Board.
 * Inherits id, name, and description from GameItem.
 */
public class Deduction extends GameItem {
    private String clueIdA;
    private String clueIdB;
    private String storyUnlockInfo;
    private boolean discovered;

    public Deduction(String id, String title, String description, String clueIdA,
            String clueIdB, String storyUnlockInfo) {
        super(id, title, description);
        this.clueIdA = clueIdA;
        this.clueIdB = clueIdB;
        this.storyUnlockInfo = storyUnlockInfo;
        this.discovered = false;
    }

    public String getClueIdA() {
        return clueIdA;
    }

    public String getClueIdB() {
        return clueIdB;
    }

    public String getStoryUnlockInfo() {
        return storyUnlockInfo;
    }

    public boolean isDiscovered() {
        return discovered;
    }

    public void setDiscovered(boolean discovered) {
        this.discovered = discovered;
    }

    /**
     * Checks if two clue IDs match this deduction in either order.
     */
    public boolean matchesClues(String firstId, String secondId) {
        if (firstId == null || secondId == null) {
            return false;
        }
        return (clueIdA.equals(firstId) && clueIdB.equals(secondId))
                || (clueIdA.equals(secondId) && clueIdB.equals(firstId));
    }

    public boolean involvesClue(String clueId) {
        return clueId != null && (clueIdA.equals(clueId) || clueIdB.equals(clueId));
    }

    @Override
    public String getFormattedSummary() {
        return getName() + " [" + clueIdA + " + " + clueIdB + "] - "
                + (discovered ? "Unlocked" : "Undiscovered");
    }
}
