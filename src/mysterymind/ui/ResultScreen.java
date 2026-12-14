package mysterymind.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import mysterymind.Main;
import mysterymind.Theme;
import mysterymind.model.Case;
import mysterymind.model.Suspect;

/**
 * Displays the final verdict, reveals the actual culprit, explains the solution,
 * calculates the detective score, and lets the user play again.
 */
public class ResultScreen extends BaseScreen {
    private JLabel caseSubtitleLabel;
    private JLabel verdictLabel;
    private JLabel yourPickValue;
    private JLabel culpritValue;
    private JTextArea explanationArea;
    private JLabel scoreValueLabel;
    private JLabel scoreBreakdownLabel;

    public ResultScreen(Main app) {
        super(app);
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setBackground(Theme.BG_DARK_BLUE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JPanel titleStack = new JPanel(new BorderLayout(0, 4));
        titleStack.setOpaque(false);
        JLabel titleLabel = new JLabel("Case Closed — Official Verdict");
        titleLabel.setFont(Theme.HEADER_FONT);
        titleLabel.setForeground(Theme.GOLD);

        caseSubtitleLabel = new JLabel("Case Title");
        caseSubtitleLabel.setFont(Theme.SUBTITLE_FONT);
        caseSubtitleLabel.setForeground(Theme.TEXT_SECONDARY);

        titleStack.add(titleLabel, BorderLayout.NORTH);
        titleStack.add(caseSubtitleLabel, BorderLayout.SOUTH);
        header.add(titleStack, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // Center Report Card
        JPanel reportCard = new JPanel();
        reportCard.setLayout(new BoxLayout(reportCard, BoxLayout.Y_AXIS));
        reportCard.setBackground(Theme.BG_CARD);
        reportCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)
        ));

        verdictLabel = new JLabel("VERDICT", SwingConstants.CENTER);
        verdictLabel.setFont(Theme.HEADER_FONT);
        verdictLabel.setAlignmentX(CENTER_ALIGNMENT);
        reportCard.add(verdictLabel);
        reportCard.add(Box.createVerticalStrut(18));

        // Comparison Row: Your Accusation vs Actual Culprit
        JPanel compareGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        compareGrid.setOpaque(false);
        compareGrid.setMaximumSize(new java.awt.Dimension(920, 92));

        JPanel yourBox = createInfoBox("YOUR ACCUSATION");
        yourPickValue = new JLabel("-");
        yourPickValue.setFont(Theme.CARD_TITLE_FONT);
        yourPickValue.setForeground(Theme.TEXT_PRIMARY);
        yourBox.add(yourPickValue, BorderLayout.CENTER);

        JPanel culpritBox = createInfoBox("ACTUAL CULPRIT");
        culpritValue = new JLabel("-");
        culpritValue.setFont(Theme.CARD_TITLE_FONT);
        culpritValue.setForeground(Theme.GOLD_BRIGHT);
        culpritBox.add(culpritValue, BorderLayout.CENTER);

        compareGrid.add(yourBox);
        compareGrid.add(culpritBox);
        compareGrid.setAlignmentX(CENTER_ALIGNMENT);
        reportCard.add(compareGrid);
        reportCard.add(Box.createVerticalStrut(18));

        // Case Solution Explanation
        JPanel solutionBox = new JPanel(new BorderLayout(0, 8));
        solutionBox.setBackground(Theme.BG_INSET);
        solutionBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));
        solutionBox.setMaximumSize(new java.awt.Dimension(920, 145));

        JLabel solHeading = new JLabel("DETECTIVE DEBRIEFING");
        solHeading.setFont(Theme.SMALL_BOLD_FONT);
        solHeading.setForeground(Theme.GOLD);

        explanationArea = createWrappedTextArea("", Theme.BODY_FONT, Theme.TEXT_PRIMARY, Theme.BG_INSET);
        solutionBox.add(solHeading, BorderLayout.NORTH);
        solutionBox.add(explanationArea, BorderLayout.CENTER);
        solutionBox.setAlignmentX(CENTER_ALIGNMENT);
        reportCard.add(solutionBox);
        reportCard.add(Box.createVerticalStrut(18));

        // Score Panel
        JPanel scoreBox = new JPanel(new BorderLayout(0, 6));
        scoreBox.setBackground(Theme.BG_DARK_BLUE);
        scoreBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD, 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));
        scoreBox.setMaximumSize(new java.awt.Dimension(920, 95));

        scoreValueLabel = new JLabel("Score: 0 / 0 pts");
        scoreValueLabel.setFont(Theme.HEADER_FONT);
        scoreValueLabel.setForeground(Theme.GOLD_BRIGHT);

        scoreBreakdownLabel = new JLabel("Breakdown");
        scoreBreakdownLabel.setFont(Theme.BODY_FONT);
        scoreBreakdownLabel.setForeground(Theme.TEXT_SECONDARY);

        scoreBox.add(scoreValueLabel, BorderLayout.NORTH);
        scoreBox.add(scoreBreakdownLabel, BorderLayout.SOUTH);
        scoreBox.setAlignmentX(CENTER_ALIGNMENT);
        reportCard.add(scoreBox);

        add(reportCard, BorderLayout.CENTER);

        // Bottom Buttons
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        JButton replayBtn = createSecondaryButton("Replay This Case");
        replayBtn.addActionListener(e -> app.startCase(app.getCurrentCase()));

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightButtons.setOpaque(false);

        JButton playAgainBtn = createPrimaryButton("Play Again (Select Case)");
        playAgainBtn.addActionListener(e -> app.showCaseSelection());

        JButton exitBtn = createDangerButton("Exit");
        exitBtn.addActionListener(e -> System.exit(0));

        rightButtons.add(playAgainBtn);
        rightButtons.add(exitBtn);

        bottomBar.add(replayBtn, BorderLayout.WEST);
        bottomBar.add(rightButtons, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);
    }

    private JPanel createInfoBox(String heading) {
        JPanel box = new JPanel(new BorderLayout(0, 6));
        box.setBackground(Theme.BG_INSET);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        JLabel title = new JLabel(heading);
        title.setFont(Theme.SMALL_BOLD_FONT);
        title.setForeground(Theme.TEXT_SECONDARY);
        box.add(title, BorderLayout.NORTH);
        return box;
    }

    @Override
    public void refreshScreen() {
        Case currentCase = app.getCurrentCase();
        Suspect accused = app.getAccusedSuspect();
        if (currentCase == null || accused == null) {
            return;
        }

        caseSubtitleLabel.setText(currentCase.getTitle() + "  (" + currentCase.getDifficulty() + ")");
        Suspect culprit = currentCase.getActualCulprit();
        boolean solved = culprit != null && accused.getId().equals(culprit.getId());

        if (solved) {
            verdictLabel.setText("CASE SOLVED — YOU CAUGHT THE CULPRIT!");
            verdictLabel.setForeground(Theme.SUCCESS_GREEN);
        } else {
            verdictLabel.setText("CASE UNSOLVED — WRONG ACCUSATION");
            verdictLabel.setForeground(Theme.DANGER_CRIMSON);
        }

        yourPickValue.setText(accused.getFormattedSummary());
        yourPickValue.setForeground(solved ? Theme.SUCCESS_GREEN : Theme.DANGER_CRIMSON);

        culpritValue.setText(culprit != null ? culprit.getFormattedSummary() : "Unknown");
        explanationArea.setText(currentCase.getSolutionExplanation());

        int score = currentCase.calculateScore(accused);
        int maxScore = currentCase.getMaxPossibleScore();
        int cluesChecked = currentCase.getInvestigatedCount();
        int totalClues = currentCase.getEvidenceList().size();

        scoreValueLabel.setText("Final Detective Score: " + score + " / " + maxScore + " pts");

        if (solved) {
            int thoroughBonus = (cluesChecked == totalClues && totalClues > 0) ? 50 : 0;
            scoreBreakdownLabel.setText(
                    "Case Solved: +" + currentCase.getBaseCasePoints()
                            + "  |  Clues Examined (" + cluesChecked + "/" + totalClues + "): +" + (cluesChecked * 15)
                            + "  |  Thoroughness Bonus: +" + thoroughBonus
            );
        } else {
            scoreBreakdownLabel.setText(
                    "Wrong Accusation: +0  |  Investigation Effort (" + cluesChecked + "/" + totalClues
                            + " clues): +" + (cluesChecked * 5)
            );
        }
    }
}
