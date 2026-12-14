package mysterymind.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import mysterymind.Main;
import mysterymind.Theme;
import mysterymind.logic.InvestigationEngine;
import mysterymind.logic.InvestigationEngine.ContradictionOutcome;
import mysterymind.model.Case;
import mysterymind.model.Contradiction;
import mysterymind.model.Evidence;
import mysterymind.model.InterrogationQuestion;
import mysterymind.model.Suspect;

/**
 * Interactive Suspect Interrogation screen.
 * Lets the detective select suspects, ask standard and evidence-unlocked questions,
 * monitor suspicion indicators, and expose contradictions against discovered clues.
 */
public class SuspectScreen extends BaseScreen {
    private final InvestigationEngine engine;

    private JLabel caseTitleLabel;
    private JLabel clueStatusLabel;
    private JPanel suspectListPanel;

    private JLabel suspectNameLabel;
    private JLabel suspectRoleLabel;
    private JLabel suspicionBadge;
    private JProgressBar suspicionBar;
    private JTextArea suspectDescArea;

    private JPanel questionsPanel;
    private JLabel responseHeadingLabel;
    private JTextArea suspectResponseArea;

    private JComboBox<Evidence> evidenceCombo;
    private JButton challengeBtn;
    private JTextArea contradictionFeedbackArea;
    private JPanel contradictionBox;

    private Suspect selectedSuspect;
    private InterrogationQuestion activeQuestion;

    public SuspectScreen(Main app, InvestigationEngine engine) {
        super(app);
        this.engine = engine;
        buildUI();
    }

    private void buildUI() {
        JPanel topContainer = new JPanel(new BorderLayout(0, 10));
        topContainer.setOpaque(false);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);
        clueStatusLabel = new JLabel("Clues Discovered: 0  |  Contradictions: 0");
        clueStatusLabel.setFont(Theme.BODY_BOLD_FONT);
        clueStatusLabel.setForeground(Theme.GOLD);

        JButton backCasesBtn = createSecondaryButton("Change Case");
        backCasesBtn.addActionListener(e -> app.showCaseSelection());

        rightPanel.add(clueStatusLabel);
        rightPanel.add(backCasesBtn);

        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setBackground(Theme.BG_DARK_BLUE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JPanel titleStack = new JPanel(new BorderLayout(0, 4));
        titleStack.setOpaque(false);
        caseTitleLabel = new JLabel("Suspect Interrogation");
        caseTitleLabel.setFont(Theme.HEADER_FONT);
        caseTitleLabel.setForeground(Theme.GOLD);

        JLabel subLabel = new JLabel("Question each suspect, unlock deeper probes with clues, and expose contradictions");
        subLabel.setFont(Theme.SUBTITLE_FONT);
        subLabel.setForeground(Theme.TEXT_SECONDARY);

        titleStack.add(caseTitleLabel, BorderLayout.NORTH);
        titleStack.add(subLabel, BorderLayout.SOUTH);

        header.add(titleStack, BorderLayout.CENTER);
        header.add(rightPanel, BorderLayout.EAST);

        topContainer.add(header, BorderLayout.NORTH);
        topContainer.add(createStepBar(3), BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        // Center Split: Left Suspect Lineup + Right Interrogation Desk
        JPanel centerSplit = new JPanel(new BorderLayout(16, 0));
        centerSplit.setOpaque(false);

        JPanel leftWrapper = new JPanel(new BorderLayout(0, 10));
        leftWrapper.setBackground(Theme.BG_DARK_BLUE);
        leftWrapper.setPreferredSize(new Dimension(295, 0));
        leftWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JLabel lineupLabel = new JLabel("SUSPECT LINEUP");
        lineupLabel.setFont(Theme.SMALL_BOLD_FONT);
        lineupLabel.setForeground(Theme.GOLD);
        leftWrapper.add(lineupLabel, BorderLayout.NORTH);

        suspectListPanel = new JPanel();
        suspectListPanel.setLayout(new BoxLayout(suspectListPanel, BoxLayout.Y_AXIS));
        suspectListPanel.setBackground(Theme.BG_DARK_BLUE);

        JScrollPane listScroll = new JScrollPane(suspectListPanel);
        listScroll.setBorder(null);
        listScroll.getViewport().setBackground(Theme.BG_DARK_BLUE);
        listScroll.getVerticalScrollBar().setUnitIncrement(14);
        leftWrapper.add(listScroll, BorderLayout.CENTER);

        // Right: Interrogation Room Card
        JPanel dossierCard = new JPanel(new BorderLayout(0, 12));
        dossierCard.setBackground(Theme.BG_CARD);
        dossierCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(18, 22, 18, 22)
        ));

        // Profile & Suspicion Indicator Header
        JPanel profileTop = new JPanel(new BorderLayout(12, 4));
        profileTop.setOpaque(false);

        JPanel nameRoleStack = new JPanel(new BorderLayout(0, 2));
        nameRoleStack.setOpaque(false);
        suspectNameLabel = new JLabel("Select a Suspect");
        suspectNameLabel.setFont(Theme.HEADER_FONT);
        suspectNameLabel.setForeground(Theme.GOLD);

        suspectRoleLabel = new JLabel("Role");
        suspectRoleLabel.setFont(Theme.BODY_BOLD_FONT);
        suspectRoleLabel.setForeground(Theme.TEXT_SECONDARY);

        nameRoleStack.add(suspectNameLabel, BorderLayout.NORTH);
        nameRoleStack.add(suspectRoleLabel, BorderLayout.SOUTH);

        JPanel suspicionPanel = new JPanel(new BorderLayout(0, 4));
        suspicionPanel.setOpaque(false);
        suspicionPanel.setPreferredSize(new Dimension(210, 46));

        suspicionBadge = new JLabel("SUSPICION: LOW (25%)", SwingConstants.RIGHT);
        suspicionBadge.setFont(Theme.SMALL_BOLD_FONT);
        suspicionBadge.setForeground(Theme.GOLD);

        suspicionBar = new JProgressBar(0, 100);
        suspicionBar.setPreferredSize(new Dimension(210, 14));
        suspicionBar.setBackground(Theme.BG_INSET);
        suspicionBar.setBorder(BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1));

        suspicionPanel.add(suspicionBadge, BorderLayout.NORTH);
        suspicionPanel.add(suspicionBar, BorderLayout.SOUTH);

        profileTop.add(nameRoleStack, BorderLayout.CENTER);
        profileTop.add(suspicionPanel, BorderLayout.EAST);

        // Body inside scrollable panel so nothing ever overflows on 920x620
        JPanel dossierBody = new JPanel();
        dossierBody.setLayout(new BoxLayout(dossierBody, BoxLayout.Y_AXIS));
        dossierBody.setOpaque(false);

        suspectDescArea = createWrappedTextArea("", Theme.SMALL_FONT, Theme.TEXT_SECONDARY, Theme.BG_CARD);
        suspectDescArea.setAlignmentX(LEFT_ALIGNMENT);

        JLabel qHeading = new JLabel("INTERROGATION QUESTIONS (CLICK TO ASK)");
        qHeading.setFont(Theme.SMALL_BOLD_FONT);
        qHeading.setForeground(Theme.GOLD);
        qHeading.setAlignmentX(LEFT_ALIGNMENT);

        questionsPanel = new JPanel(new GridLayout(0, 1, 0, 6));
        questionsPanel.setOpaque(false);
        questionsPanel.setAlignmentX(LEFT_ALIGNMENT);

        // Statement / Response Box
        JPanel statementBox = new JPanel(new BorderLayout(0, 6));
        statementBox.setBackground(Theme.BG_INSET);
        statementBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, Theme.GOLD),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        statementBox.setAlignmentX(LEFT_ALIGNMENT);

        responseHeadingLabel = new JLabel("OFFICIAL STATEMENT");
        responseHeadingLabel.setFont(Theme.SMALL_BOLD_FONT);
        responseHeadingLabel.setForeground(Theme.GOLD_BRIGHT);

        suspectResponseArea = createWrappedTextArea("", Theme.SUBTITLE_FONT, Theme.TEXT_PRIMARY, Theme.BG_INSET);
        statementBox.add(responseHeadingLabel, BorderLayout.NORTH);
        statementBox.add(suspectResponseArea, BorderLayout.CENTER);

        // Contradiction Challenge Panel
        contradictionBox = new JPanel(new BorderLayout(8, 8));
        contradictionBox.setBackground(Theme.BG_INSET);
        contradictionBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        contradictionBox.setAlignmentX(LEFT_ALIGNMENT);

        JLabel challengeTitle = new JLabel("COMPARE STATEMENT WITH EVIDENCE");
        challengeTitle.setFont(Theme.SMALL_BOLD_FONT);
        challengeTitle.setForeground(Theme.GOLD);

        JPanel challengeControls = new JPanel(new BorderLayout(8, 0));
        challengeControls.setOpaque(false);

        evidenceCombo = new JComboBox<>();
        evidenceCombo.setFont(Theme.BODY_FONT);
        evidenceCombo.setBackground(Theme.BG_DARK_BLUE);
        evidenceCombo.setForeground(Theme.TEXT_PRIMARY);

        challengeBtn = createPrimaryButton("Spot Contradiction");
        challengeBtn.addActionListener(e -> handleSpotContradiction());

        challengeControls.add(evidenceCombo, BorderLayout.CENTER);
        challengeControls.add(challengeBtn, BorderLayout.EAST);

        contradictionFeedbackArea = createWrappedTextArea(
                "Select a discovered clue and click 'Spot Contradiction' to test the suspect's story.",
                Theme.SMALL_FONT, Theme.TEXT_SECONDARY, Theme.BG_INSET
        );

        JPanel challengeTop = new JPanel(new BorderLayout(0, 6));
        challengeTop.setOpaque(false);
        challengeTop.add(challengeTitle, BorderLayout.NORTH);
        challengeTop.add(challengeControls, BorderLayout.CENTER);

        contradictionBox.add(challengeTop, BorderLayout.NORTH);
        contradictionBox.add(contradictionFeedbackArea, BorderLayout.CENTER);

        dossierBody.add(suspectDescArea);
        dossierBody.add(Box.createVerticalStrut(10));
        dossierBody.add(qHeading);
        dossierBody.add(Box.createVerticalStrut(6));
        dossierBody.add(questionsPanel);
        dossierBody.add(Box.createVerticalStrut(12));
        dossierBody.add(statementBox);
        dossierBody.add(Box.createVerticalStrut(12));
        dossierBody.add(contradictionBox);

        JScrollPane bodyScroll = new JScrollPane(dossierBody);
        bodyScroll.setBorder(null);
        bodyScroll.getViewport().setBackground(Theme.BG_CARD);
        bodyScroll.getVerticalScrollBar().setUnitIncrement(14);

        dossierCard.add(profileTop, BorderLayout.NORTH);
        dossierCard.add(bodyScroll, BorderLayout.CENTER);

        centerSplit.add(leftWrapper, BorderLayout.WEST);
        centerSplit.add(dossierCard, BorderLayout.CENTER);
        add(centerSplit, BorderLayout.CENTER);

        // Bottom Navigation
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        JButton backEvidenceBtn = createSecondaryButton("<- Back to Evidence Locker");
        backEvidenceBtn.addActionListener(e -> app.showEvidenceScreen());

        JButton toBoardBtn = createPrimaryButton("Proceed to Evidence Board ->");
        toBoardBtn.addActionListener(e -> app.showEvidenceBoardScreen());

        bottomBar.add(backEvidenceBtn, BorderLayout.WEST);
        bottomBar.add(toBoardBtn, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);
    }

    @Override
    public void refreshScreen() {
        Case currentCase = app.getCurrentCase();
        if (currentCase == null) {
            return;
        }
        caseTitleLabel.setText(currentCase.getTitle());

        ArrayList<Suspect> suspects = currentCase.getSuspectList();
        if (!suspects.isEmpty() && (selectedSuspect == null || !suspects.contains(selectedSuspect))) {
            selectedSuspect = suspects.get(0);
            activeQuestion = null;
        }

        refreshHeaderStats(currentCase);
        refreshEvidenceDropdown(currentCase);
        rebuildSuspectList(currentCase);
        showSuspectDetails(currentCase, selectedSuspect);
    }

    private void refreshHeaderStats(Case currentCase) {
        int discoveredClues = engine.getDiscoveredClues(currentCase).size();
        int contradictions = currentCase.getTotalContradictionsFound();
        clueStatusLabel.setText("Clues Ready: " + discoveredClues + "  |  Contradictions Exposed: " + contradictions);
    }

    private void refreshEvidenceDropdown(Case currentCase) {
        ArrayList<Evidence> clues = engine.getDiscoveredClues(currentCase);
        DefaultComboBoxModel<Evidence> model = new DefaultComboBoxModel<>();
        for (Evidence ev : clues) {
            model.addElement(ev);
        }
        evidenceCombo.setModel(model);
        boolean hasClues = !clues.isEmpty();
        evidenceCombo.setEnabled(hasClues);
        challengeBtn.setEnabled(hasClues);
        if (!hasClues) {
            contradictionFeedbackArea.setText(
                    "No clues discovered yet. Inspect objects in the Crime Scene or Evidence Locker first!"
            );
            contradictionFeedbackArea.setForeground(Theme.WARNING_AMBER);
        }
    }

    private void rebuildSuspectList(Case currentCase) {
        suspectListPanel.removeAll();
        for (Suspect s : currentCase.getSuspectList()) {
            suspectListPanel.add(createSuspectListItem(currentCase, s));
            suspectListPanel.add(Box.createVerticalStrut(10));
        }
        suspectListPanel.revalidate();
        suspectListPanel.repaint();
    }

    private JPanel createSuspectListItem(Case currentCase, Suspect suspect) {
        boolean isSelected = suspect == selectedSuspect;
        JPanel card = new JPanel(new BorderLayout(4, 6));
        card.setMaximumSize(new Dimension(265, 92));
        card.setPreferredSize(new Dimension(255, 88));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setBackground(isSelected ? Theme.BG_CARD_HOVER : Theme.BG_INSET);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(isSelected ? Theme.GOLD : Theme.BORDER_BLUE, isSelected ? 2 : 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel name = new JLabel(suspect.getName());
        name.setFont(Theme.BODY_BOLD_FONT);
        name.setForeground(isSelected ? Theme.GOLD_BRIGHT : Theme.TEXT_PRIMARY);

        int exposed = suspect.getDiscoveredContradictionsCount();
        JLabel exposedLbl = new JLabel(exposed > 0 ? exposed + " LIE" + (exposed > 1 ? "S" : "") : "");
        exposedLbl.setFont(Theme.SMALL_BOLD_FONT);
        exposedLbl.setForeground(Theme.DANGER_CRIMSON);

        topRow.add(name, BorderLayout.CENTER);
        topRow.add(exposedLbl, BorderLayout.EAST);

        JLabel role = new JLabel(suspect.getRole());
        role.setFont(Theme.SMALL_FONT);
        role.setForeground(Theme.TEXT_SECONDARY);

        JProgressBar miniMeter = new JProgressBar(0, 100);
        miniMeter.setValue(suspect.getSuspicionLevel());
        miniMeter.setPreferredSize(new Dimension(220, 8));
        miniMeter.setForeground(getSuspicionColor(suspect.getSuspicionLevel()));
        miniMeter.setBackground(Theme.BG_BLACK);
        miniMeter.setBorder(null);

        card.add(topRow, BorderLayout.NORTH);
        card.add(role, BorderLayout.CENTER);
        card.add(miniMeter, BorderLayout.SOUTH);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selectedSuspect = suspect;
                activeQuestion = null;
                rebuildSuspectList(currentCase);
                showSuspectDetails(currentCase, suspect);
            }
        });
        return card;
    }

    private void showSuspectDetails(Case currentCase, Suspect suspect) {
        if (suspect == null) {
            return;
        }
        suspectNameLabel.setText(suspect.getName());
        suspectRoleLabel.setText(suspect.getRole());
        suspectDescArea.setText(suspect.getDescription());

        updateSuspicionMeter(suspect);
        rebuildQuestionButtons(currentCase, suspect);

        if (activeQuestion != null && suspect.getQuestions().contains(activeQuestion)) {
            responseHeadingLabel.setText("INTERROGATION RESPONSE — " + activeQuestion.getPrompt());
            suspectResponseArea.setText(activeQuestion.getResponse());
        } else {
            responseHeadingLabel.setText("OFFICIAL STATEMENT / ALIBI");
            suspectResponseArea.setText(suspect.getStatement());
        }

        showSuspectContradictionSummary(suspect);
    }

    private void updateSuspicionMeter(Suspect suspect) {
        int level = suspect.getSuspicionLevel();
        Color color = getSuspicionColor(level);
        suspicionBadge.setText("SUSPICION: " + suspect.getSuspicionLabel() + " (" + level + "%)");
        suspicionBadge.setForeground(color);
        suspicionBar.setValue(level);
        suspicionBar.setForeground(color);
    }

    private void rebuildQuestionButtons(Case currentCase, Suspect suspect) {
        questionsPanel.removeAll();
        for (InterrogationQuestion q : suspect.getQuestions()) {
            boolean unlocked = engine.isQuestionUnlocked(currentCase, q);
            JButton qBtn = new JButton();
            qBtn.setHorizontalAlignment(SwingConstants.LEFT);
            qBtn.setFont(Theme.SMALL_BOLD_FONT);
            qBtn.setFocusPainted(false);
            qBtn.setOpaque(true);

            if (unlocked) {
                String prefix = q.requiresEvidence() ? "[EVIDENCE PROBE] " : (q.isAsked() ? "[ASKED] " : "[ASK] ");
                qBtn.setText(prefix + q.getPrompt());
                qBtn.setForeground(q == activeQuestion ? Theme.BG_BLACK : Theme.TEXT_PRIMARY);
                qBtn.setBackground(q == activeQuestion ? Theme.GOLD : (q.isAsked() ? Theme.BG_DARK_BLUE : Theme.BG_INSET));
                qBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                qBtn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(q.requiresEvidence() ? Theme.GOLD : Theme.BORDER_BLUE, 1, true),
                        BorderFactory.createEmptyBorder(7, 10, 7, 10)
                ));
                qBtn.addActionListener(e -> handleAskQuestion(currentCase, suspect, q));
            } else {
                qBtn.setText("[LOCKED] " + (q.getUnlockHint() != null ? q.getUnlockHint() : "Discover more clues to unlock"));
                qBtn.setEnabled(false);
                qBtn.setForeground(Theme.TEXT_SECONDARY);
                qBtn.setBackground(Theme.BG_BLACK);
                qBtn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                        BorderFactory.createEmptyBorder(7, 10, 7, 10)
                ));
            }
            questionsPanel.add(qBtn);
        }
        questionsPanel.revalidate();
        questionsPanel.repaint();
    }

    private void handleAskQuestion(Case currentCase, Suspect suspect, InterrogationQuestion question) {
        activeQuestion = question;
        String reply = engine.askQuestion(currentCase, suspect, question);
        responseHeadingLabel.setText("INTERROGATION RESPONSE — " + question.getPrompt());
        suspectResponseArea.setText(reply);
        updateSuspicionMeter(suspect);
        rebuildQuestionButtons(currentCase, suspect);
        rebuildSuspectList(currentCase);
    }

    private void handleSpotContradiction() {
        Case currentCase = app.getCurrentCase();
        Evidence chosenClue = (Evidence) evidenceCombo.getSelectedItem();
        if (currentCase == null || selectedSuspect == null || chosenClue == null) {
            return;
        }
        ContradictionOutcome outcome = engine.checkContradiction(currentCase, selectedSuspect, chosenClue);
        if (outcome.getStatus() == ContradictionOutcome.Status.NEW_CONTRADICTION) {
            contradictionFeedbackArea.setText("NEW CONTRADICTION EXPOSED! " + outcome.getMessage());
            contradictionFeedbackArea.setForeground(Theme.DANGER_CRIMSON);
            contradictionBox.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.DANGER_CRIMSON, 1, true),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
            ));
        } else if (outcome.getStatus() == ContradictionOutcome.Status.ALREADY_EXPOSED) {
            contradictionFeedbackArea.setText(outcome.getMessage());
            contradictionFeedbackArea.setForeground(Theme.GOLD_BRIGHT);
        } else {
            contradictionFeedbackArea.setText(outcome.getMessage());
            contradictionFeedbackArea.setForeground(Theme.WARNING_AMBER);
            contradictionBox.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
            ));
        }

        refreshHeaderStats(currentCase);
        updateSuspicionMeter(selectedSuspect);
        rebuildSuspectList(currentCase);
    }

    private void showSuspectContradictionSummary(Suspect suspect) {
        StringBuilder sb = new StringBuilder();
        for (Contradiction c : suspect.getContradictions()) {
            if (c.isDiscovered()) {
                if (sb.length() > 0) {
                    sb.append("\n");
                }
                sb.append("• ").append(c.getExplanation());
            }
        }
        if (sb.length() > 0) {
            contradictionFeedbackArea.setText("Exposed Contradictions:\n" + sb);
            contradictionFeedbackArea.setForeground(Theme.GOLD_BRIGHT);
            contradictionBox.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
            ));
        } else if (evidenceCombo.getItemCount() > 0) {
            contradictionFeedbackArea.setText(
                    "Select a discovered clue and click 'Spot Contradiction' to test the suspect's story."
            );
            contradictionFeedbackArea.setForeground(Theme.TEXT_SECONDARY);
            contradictionBox.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                    BorderFactory.createEmptyBorder(10, 14, 10, 14)
            ));
        }
    }

    private Color getSuspicionColor(int level) {
        if (level >= 75) {
            return Theme.DANGER_CRIMSON;
        } else if (level >= 50) {
            return Theme.WARNING_AMBER;
        } else if (level >= 30) {
            return Theme.GOLD;
        } else {
            return Theme.SUCCESS_GREEN;
        }
    }
}
