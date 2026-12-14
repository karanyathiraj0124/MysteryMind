package mysterymind.model;

/**
 * Represents a question the detective can ask a suspect during interrogation.
 * Can optionally require a specific clue ID to unlock.
 */
public class InterrogationQuestion {
    private String id;
    private String prompt;
    private String response;
    private boolean misleading;
    private String requiredEvidenceId;
    private String unlockHint;
    private boolean asked;

    public InterrogationQuestion(String id, String prompt, String response, boolean misleading) {
        this(id, prompt, response, misleading, null, null);
    }

    public InterrogationQuestion(String id, String prompt, String response, boolean misleading,
            String requiredEvidenceId, String unlockHint) {
        this.id = id;
        this.prompt = prompt;
        this.response = response;
        this.misleading = misleading;
        this.requiredEvidenceId = requiredEvidenceId;
        this.unlockHint = unlockHint;
        this.asked = false;
    }

    public String getId() {
        return id;
    }

    public String getPrompt() {
        return prompt;
    }

    public String getResponse() {
        return response;
    }

    public boolean isMisleading() {
        return misleading;
    }

    public String getRequiredEvidenceId() {
        return requiredEvidenceId;
    }

    public String getUnlockHint() {
        return unlockHint;
    }

    public boolean requiresEvidence() {
        return requiredEvidenceId != null && !requiredEvidenceId.isEmpty();
    }

    public boolean isAsked() {
        return asked;
    }

    public void setAsked(boolean asked) {
        this.asked = asked;
    }
}
