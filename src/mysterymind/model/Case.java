package mysterymind.model;

import java.util.ArrayList;

/**
 * Represents a complete mystery case containing clues (Evidence) and Suspects.
 * Uses ArrayLists to store dynamic collections without a database.
 */
public class Case {
    private String caseId;
    private String title;
    private String description;
    private String difficulty;
    private String solutionExplanation;
    private String sceneTheme;
    private ArrayList<Evidence> evidenceList;
    private ArrayList<Suspect> suspectList;
    private ArrayList<CrimeSceneObject> crimeSceneObjects;
    private ArrayList<Deduction> deductions;

    public Case(String caseId, String title, String description, String difficulty, String solutionExplanation) {
        this(caseId, title, description, difficulty, solutionExplanation, "MANOR_STUDY");
    }

    public Case(String caseId, String title, String description, String difficulty,
            String solutionExplanation, String sceneTheme) {
        this.caseId = caseId;
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.solutionExplanation = solutionExplanation;
        this.sceneTheme = sceneTheme;
        this.evidenceList = new ArrayList<>();
        this.suspectList = new ArrayList<>();
        this.crimeSceneObjects = new ArrayList<>();
        this.deductions = new ArrayList<>();
    }

    public String getCaseId() {
        return caseId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getSolutionExplanation() {
        return solutionExplanation;
    }

    public String getSceneTheme() {
        return sceneTheme;
    }

    public ArrayList<Evidence> getEvidenceList() {
        return evidenceList;
    }

    public ArrayList<Suspect> getSuspectList() {
        return suspectList;
    }

    public ArrayList<CrimeSceneObject> getCrimeSceneObjects() {
        return crimeSceneObjects;
    }

    public ArrayList<Deduction> getDeductions() {
        return deductions;
    }

    public void addEvidence(Evidence evidence) {
        evidenceList.add(evidence);
    }

    public void addSuspect(Suspect suspect) {
        suspectList.add(suspect);
    }

    public void addCrimeSceneObject(CrimeSceneObject obj) {
        crimeSceneObjects.add(obj);
    }

    public void addDeduction(Deduction deduction) {
        deductions.add(deduction);
    }

    /**
     * Returns all hidden clues that have been discovered in the crime scene so far.
     */
    public ArrayList<Evidence> getDiscoveredHiddenClues() {
        ArrayList<Evidence> found = new ArrayList<>();
        for (CrimeSceneObject obj : crimeSceneObjects) {
            if (obj.isHiddenClueClaimed() && obj.getHiddenClue() != null) {
                found.add(obj.getHiddenClue());
            }
        }
        return found;
    }

    /**
     * Returns total count of hidden clues concealed across the crime scene objects.
     */
    public int getTotalHiddenClueCount() {
        int count = 0;
        for (CrimeSceneObject obj : crimeSceneObjects) {
            if (obj.hasHiddenClue()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Returns how many crime scene objects have been inspected at least once.
     */
    public int getInspectedSceneObjectCount() {
        int count = 0;
        for (CrimeSceneObject obj : crimeSceneObjects) {
            if (obj.isInspected()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Returns how many deductions have been unlocked on the Evidence Board.
     */
    public int getDiscoveredDeductionsCount() {
        int count = 0;
        for (Deduction d : deductions) {
            if (d.isDiscovered()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Returns total contradictions exposed across all suspects in this case.
     */
    public int getTotalContradictionsFound() {
        int count = 0;
        for (Suspect s : suspectList) {
            count += s.getDiscoveredContradictionsCount();
        }
        return count;
    }

    /**
     * Checks whether a given evidence or hidden clue ID has been investigated/discovered.
     */
    public boolean isClueDiscovered(String clueId) {
        if (clueId == null) {
            return false;
        }
        for (Evidence ev : evidenceList) {
            if (clueId.equals(ev.getId()) && ev.isInvestigated()) {
                return true;
            }
        }
        for (CrimeSceneObject obj : crimeSceneObjects) {
            if (obj.isHiddenClueClaimed() && obj.getHiddenClue() != null
                    && clueId.equals(obj.getHiddenClue().getId())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Looks up a clue by ID across both forensic evidence and crime scene hidden clues.
     */
    public Evidence findClueById(String clueId) {
        if (clueId == null) {
            return null;
        }
        for (Evidence ev : evidenceList) {
            if (clueId.equals(ev.getId())) {
                return ev;
            }
        }
        for (CrimeSceneObject obj : crimeSceneObjects) {
            if (obj.getHiddenClue() != null && clueId.equals(obj.getHiddenClue().getId())) {
                return obj.getHiddenClue();
            }
        }
        return null;
    }

    /**
     * Counts how many clues the player has investigated so far.
     */
    public int getInvestigatedCount() {
        int count = 0;
        for (Evidence evidence : evidenceList) {
            if (evidence.isInvestigated()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Resets investigation progress so the player can replay this case cleanly.
     */
    public void resetInvestigation() {
        for (Evidence evidence : evidenceList) {
            evidence.setInvestigated(false);
        }
        for (CrimeSceneObject obj : crimeSceneObjects) {
            obj.reset();
        }
        for (Suspect suspect : suspectList) {
            suspect.resetInterrogation();
        }
        for (Deduction deduction : deductions) {
            deduction.setDiscovered(false);
        }
    }

    /**
     * Finds and returns the actual culprit among the suspects.
     */
    public Suspect getActualCulprit() {
        for (Suspect suspect : suspectList) {
            if (suspect.isCulprit()) {
                return suspect;
            }
        }
        return null;
    }

    /**
     * Returns base points awarded for solving this case based on difficulty.
     */
    public int getBaseCasePoints() {
        if ("Easy".equalsIgnoreCase(difficulty)) {
            return 100;
        } else if ("Medium".equalsIgnoreCase(difficulty)) {
            return 150;
        } else {
            return 200;
        }
    }

    /**
     * Calculates total score for an accusation.
     * Correct accusation: base points + 15 per investigated clue + 50 thoroughness bonus if all clues checked.
     * Incorrect accusation: 5 effort points per investigated clue only.
     */
    public int calculateScore(Suspect accused) {
        int investigated = getInvestigatedCount();
        boolean solved = accused != null && accused.isCulprit();

        if (solved) {
            int score = getBaseCasePoints() + (investigated * 15);
            if (investigated == evidenceList.size() && !evidenceList.isEmpty()) {
                score += 50;
            }
            return score;
        } else {
            return investigated * 5;
        }
    }

    public int getMaxPossibleScore() {
        int totalClues = evidenceList.size();
        return getBaseCasePoints() + (totalClues * 15) + (totalClues > 0 ? 50 : 0);
    }
}
