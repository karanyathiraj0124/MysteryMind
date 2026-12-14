package mysterymind.model;

import java.util.ArrayList;

/**
 * Represents a suspect in a mystery case.
 * Inherits id, name, and description from GameItem.
 */
public class Suspect extends GameItem {
    private String role;
    private String statement;
    private boolean culprit;
    private int baseSuspicion;
    private int suspicionLevel;
    private ArrayList<InterrogationQuestion> questions;
    private ArrayList<Contradiction> contradictions;

    public Suspect(String id, String name, String role, String description, String statement, boolean culprit) {
        this(id, name, role, description, statement, culprit, 25);
    }

    public Suspect(String id, String name, String role, String description, String statement,
            boolean culprit, int baseSuspicion) {
        super(id, name, description);
        this.role = role;
        this.statement = statement;
        this.culprit = culprit;
        this.baseSuspicion = Math.max(0, Math.min(100, baseSuspicion));
        this.suspicionLevel = this.baseSuspicion;
        this.questions = new ArrayList<>();
        this.contradictions = new ArrayList<>();
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStatement() {
        return statement;
    }

    public void setStatement(String statement) {
        this.statement = statement;
    }

    public boolean isCulprit() {
        return culprit;
    }

    public void setCulprit(boolean culprit) {
        this.culprit = culprit;
    }

    public int getBaseSuspicion() {
        return baseSuspicion;
    }

    public int getSuspicionLevel() {
        return suspicionLevel;
    }

    public void adjustSuspicion(int delta) {
        this.suspicionLevel = Math.max(0, Math.min(100, this.suspicionLevel + delta));
    }

    public String getSuspicionLabel() {
        if (suspicionLevel >= 75) {
            return "CRITICAL";
        } else if (suspicionLevel >= 50) {
            return "HIGH";
        } else if (suspicionLevel >= 30) {
            return "MODERATE";
        } else {
            return "LOW";
        }
    }

    public ArrayList<InterrogationQuestion> getQuestions() {
        return questions;
    }

    public void addQuestion(InterrogationQuestion question) {
        questions.add(question);
    }

    public ArrayList<Contradiction> getContradictions() {
        return contradictions;
    }

    public void addContradiction(Contradiction contradiction) {
        contradictions.add(contradiction);
    }

    public int getDiscoveredContradictionsCount() {
        int count = 0;
        for (Contradiction c : contradictions) {
            if (c.isDiscovered()) {
                count++;
            }
        }
        return count;
    }

    public void resetInterrogation() {
        this.suspicionLevel = this.baseSuspicion;
        for (InterrogationQuestion q : questions) {
            q.setAsked(false);
        }
        for (Contradiction c : contradictions) {
            c.setDiscovered(false);
        }
    }

    @Override
    public String getFormattedSummary() {
        return getName() + " - " + role;
    }
}
