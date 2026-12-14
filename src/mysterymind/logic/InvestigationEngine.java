package mysterymind.logic;

import java.util.ArrayList;
import mysterymind.model.Case;
import mysterymind.model.Contradiction;
import mysterymind.model.CrimeSceneObject;
import mysterymind.model.Deduction;
import mysterymind.model.Evidence;
import mysterymind.model.InterrogationQuestion;
import mysterymind.model.Suspect;

/**
 * Pure business logic engine for Phase 1 gameplay mechanics:
 * crime scene inspection, suspect interrogation & contradiction detection,
 * and evidence connection deductions.
 */
public class InvestigationEngine {

    /**
     * Value object returned when inspecting a crime scene object.
     */
    public static class InspectionOutcome {
        private final boolean newlyInspected;
        private final boolean newlyDiscoveredClue;
        private final Evidence hiddenClue;

        public InspectionOutcome(boolean newlyInspected, boolean newlyDiscoveredClue, Evidence hiddenClue) {
            this.newlyInspected = newlyInspected;
            this.newlyDiscoveredClue = newlyDiscoveredClue;
            this.hiddenClue = hiddenClue;
        }

        public boolean isNewlyInspected() {
            return newlyInspected;
        }

        public boolean isNewlyDiscoveredClue() {
            return newlyDiscoveredClue;
        }

        public Evidence getHiddenClue() {
            return hiddenClue;
        }
    }

    /**
     * Value object returned when challenging a suspect statement with evidence.
     */
    public static class ContradictionOutcome {
        public enum Status {
            NEW_CONTRADICTION,
            ALREADY_EXPOSED,
            NO_MATCH
        }

        private final Status status;
        private final Contradiction contradiction;
        private final String message;

        public ContradictionOutcome(Status status, Contradiction contradiction, String message) {
            this.status = status;
            this.contradiction = contradiction;
            this.message = message;
        }

        public Status getStatus() {
            return status;
        }

        public Contradiction getContradiction() {
            return contradiction;
        }

        public String getMessage() {
            return message;
        }
    }

    /**
     * Value object returned when attempting to connect two clues on the Evidence Board.
     */
    public static class ConnectionOutcome {
        public enum Status {
            INVALID_SELECTION,
            NEW_DEDUCTION,
            ALREADY_DISCOVERED,
            NO_CONNECTION
        }

        private final Status status;
        private final Deduction deduction;
        private final String message;

        public ConnectionOutcome(Status status, Deduction deduction, String message) {
            this.status = status;
            this.deduction = deduction;
            this.message = message;
        }

        public Status getStatus() {
            return status;
        }

        public Deduction getDeduction() {
            return deduction;
        }

        public String getMessage() {
            return message;
        }
    }

    /**
     * Inspects a crime scene object without double-counting previously discovered clues.
     */
    public InspectionOutcome inspectSceneObject(Case currentCase, CrimeSceneObject obj) {
        if (currentCase == null || obj == null) {
            return new InspectionOutcome(false, false, null);
        }
        boolean wasInspectedBefore = obj.isInspected();
        boolean newClueDiscovered = obj.inspectObject();
        return new InspectionOutcome(!wasInspectedBefore, newClueDiscovered, obj.getHiddenClue());
    }

    /**
     * Checks whether an interrogation question is currently unlocked for the given case.
     */
    public boolean isQuestionUnlocked(Case currentCase, InterrogationQuestion question) {
        if (question == null) {
            return false;
        }
        if (!question.requiresEvidence()) {
            return true;
        }
        return currentCase != null && currentCase.isClueDiscovered(question.getRequiredEvidenceId());
    }

    /**
     * Asks a suspect an unlocked question and updates suspicion slightly on first misleading probe.
     */
    public String askQuestion(Case currentCase, Suspect suspect, InterrogationQuestion question) {
        if (currentCase == null || suspect == null || question == null) {
            return "";
        }
        if (!isQuestionUnlocked(currentCase, question)) {
            return "[LOCKED] Discover more evidence before asking this question.";
        }
        boolean firstTime = !question.isAsked();
        question.setAsked(true);
        if (firstTime && question.isMisleading()) {
            suspect.adjustSuspicion(8);
        }
        return question.getResponse();
    }

    /**
     * Compares a discovered piece of evidence against the suspect's claims to find contradictions.
     */
    public ContradictionOutcome checkContradiction(Case currentCase, Suspect suspect, Evidence evidence) {
        if (currentCase == null || suspect == null || evidence == null) {
            return new ContradictionOutcome(
                    ContradictionOutcome.Status.NO_MATCH,
                    null,
                    "Select a suspect and a discovered clue to compare statements."
            );
        }

        for (Contradiction c : suspect.getContradictions()) {
            if (evidence.getId().equals(c.getEvidenceId())) {
                if (!c.isDiscovered()) {
                    c.setDiscovered(true);
                    suspect.adjustSuspicion(c.getSuspicionBoost());
                    return new ContradictionOutcome(
                            ContradictionOutcome.Status.NEW_CONTRADICTION,
                            c,
                            c.getExplanation()
                    );
                } else {
                    return new ContradictionOutcome(
                            ContradictionOutcome.Status.ALREADY_EXPOSED,
                            c,
                            "Already exposed: " + c.getExplanation()
                    );
                }
            }
        }

        return new ContradictionOutcome(
                ContradictionOutcome.Status.NO_MATCH,
                null,
                "No direct contradiction found between '" + evidence.getName() + "' and "
                        + suspect.getName() + "'s current statements. Try asking more questions or testing another clue."
        );
    }

    /**
     * Returns all clues currently discovered/investigated and eligible for the Evidence Board.
     */
    public ArrayList<Evidence> getDiscoveredClues(Case currentCase) {
        ArrayList<Evidence> clues = new ArrayList<>();
        if (currentCase == null) {
            return clues;
        }
        for (Evidence ev : currentCase.getEvidenceList()) {
            if (ev.isInvestigated()) {
                clues.add(ev);
            }
        }
        for (Evidence hidden : currentCase.getDiscoveredHiddenClues()) {
            clues.add(hidden);
        }
        return clues;
    }

    /**
     * Evaluates whether two selected clues form a valid deduction.
     * Prevents duplicate deduction unlocks and generates contextual hints on misses.
     */
    public ConnectionOutcome connectEvidence(Case currentCase, Evidence first, Evidence second) {
        if (currentCase == null || first == null || second == null
                || first.getId().equals(second.getId())) {
            return new ConnectionOutcome(
                    ConnectionOutcome.Status.INVALID_SELECTION,
                    null,
                    "Please select two different clues before clicking CONNECT EVIDENCE."
            );
        }

        for (Deduction deduction : currentCase.getDeductions()) {
            if (deduction.matchesClues(first.getId(), second.getId())) {
                if (!deduction.isDiscovered()) {
                    deduction.setDiscovered(true);
                    return new ConnectionOutcome(
                            ConnectionOutcome.Status.NEW_DEDUCTION,
                            deduction,
                            deduction.getDescription()
                    );
                } else {
                    return new ConnectionOutcome(
                            ConnectionOutcome.Status.ALREADY_DISCOVERED,
                            deduction,
                            "You have already established this deduction: " + deduction.getName()
                    );
                }
            }
        }

        String hint = buildConnectionHint(currentCase, first, second);
        return new ConnectionOutcome(ConnectionOutcome.Status.NO_CONNECTION, null, hint);
    }

    private String buildConnectionHint(Case currentCase, Evidence first, Evidence second) {
        boolean firstRelevant = false;
        boolean secondRelevant = false;
        for (Deduction d : currentCase.getDeductions()) {
            if (!d.isDiscovered()) {
                if (d.involvesClue(first.getId())) {
                    firstRelevant = true;
                }
                if (d.involvesClue(second.getId())) {
                    secondRelevant = true;
                }
            }
        }

        if (firstRelevant && secondRelevant) {
            return "Warm lead! Both clues belong to separate undiscovered deductions—pair each with a closer matching detail.";
        } else if (firstRelevant || secondRelevant) {
            String promising = firstRelevant ? first.getName() : second.getName();
            return "Hint: '" + promising + "' is crucial to an unsolved deduction, but look for a stronger timeline, motive, or physical match.";
        }
        return "No direct link between '" + first.getName() + "' and '" + second.getName()
                + "'. Inspect more clues in the Crime Scene or Evidence Locker and compare shared details.";
    }
}
