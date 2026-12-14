package mysterymind.model;

/**
 * Represents a contradiction between a suspect's statement and a specific piece of evidence.
 */
public class Contradiction {
    private String id;
    private String statementClaim;
    private String evidenceId;
    private String explanation;
    private int suspicionBoost;
    private boolean discovered;

    public Contradiction(String id, String statementClaim, String evidenceId,
            String explanation, int suspicionBoost) {
        this.id = id;
        this.statementClaim = statementClaim;
        this.evidenceId = evidenceId;
        this.explanation = explanation;
        this.suspicionBoost = suspicionBoost;
        this.discovered = false;
    }

    public String getId() {
        return id;
    }

    public String getStatementClaim() {
        return statementClaim;
    }

    public String getEvidenceId() {
        return evidenceId;
    }

    public String getExplanation() {
        return explanation;
    }

    public int getSuspicionBoost() {
        return suspicionBoost;
    }

    public boolean isDiscovered() {
        return discovered;
    }

    public void setDiscovered(boolean discovered) {
        this.discovered = discovered;
    }
}
