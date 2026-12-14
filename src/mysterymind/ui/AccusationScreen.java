package mysterymind.ui;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import mysterymind.Main;
import mysterymind.Theme;
import mysterymind.model.Case;
import mysterymind.model.Suspect;

/**
 * Allows the player to select one suspect as the culprit and confirm before submitting.
 */
public class AccusationScreen extends BaseScreen {
    private JLabel caseTitleLabel;
    private JLabel clueSummaryLabel;
    private JPanel suspectsGrid;
    private ButtonGroup suspectGroup;
    private Suspect chosenSuspect;

    public AccusationScreen(Main app) {
        super(app);
        buildUI();
    }

    private void buildUI() {
        JPanel topContainer = new JPanel(new BorderLayout(0, 10));
        topContainer.setOpaque(false);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        clueSummaryLabel = new JLabel("Clues Investigated: 0 / 0");
        clueSummaryLabel.setFont(Theme.BODY_BOLD_FONT);
        clueSummaryLabel.setForeground(Theme.GOLD);

        JButton backCasesBtn = createSecondaryButton("Change Case");
        backCasesBtn.addActionListener(e -> app.showCaseSelection());

        rightPanel.add(clueSummaryLabel);
        rightPanel.add(backCasesBtn);

        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setBackground(Theme.BG_DARK_BLUE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JPanel titleStack = new JPanel(new BorderLayout(0, 4));
        titleStack.setOpaque(false);
        caseTitleLabel = new JLabel("Final Accusation");
        caseTitleLabel.setFont(Theme.HEADER_FONT);
        caseTitleLabel.setForeground(Theme.GOLD);

        JLabel subLabel = new JLabel("Point to the true culprit — you get one official accusation for this case");
        subLabel.setFont(Theme.SUBTITLE_FONT);
        subLabel.setForeground(Theme.TEXT_SECONDARY);

        titleStack.add(caseTitleLabel, BorderLayout.NORTH);
        titleStack.add(subLabel, BorderLayout.SOUTH);

        rightPanel.setOpaque(false);
        header.add(titleStack, BorderLayout.CENTER);
        header.add(rightPanel, BorderLayout.EAST);

        topContainer.add(header, BorderLayout.NORTH);
        topContainer.add(createStepBar(5), BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        // Center: Warning banner + Selectable Suspect Cards
        JPanel centerPanel = new JPanel(new BorderLayout(0, 16));
        centerPanel.setOpaque(false);

        JPanel warningBanner = new JPanel(new BorderLayout());
        warningBanner.setBackground(Theme.BG_INSET);
        warningBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        JLabel warningText = new JLabel(
                "Select one suspect below and click 'Submit Accusation'. A confirmation prompt will appear before closing the case."
        );
        warningText.setFont(Theme.BODY_FONT);
        warningText.setForeground(Theme.TEXT_PRIMARY);
        warningBanner.add(warningText, BorderLayout.CENTER);

        suspectsGrid = new JPanel(new GridLayout(0, 2, 16, 16));
        suspectsGrid.setBackground(Theme.BG_BLACK);

        JScrollPane scrollPane = new JScrollPane(suspectsGrid);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Theme.BG_BLACK);
        scrollPane.getVerticalScrollBar().setUnitIncrement(14);

        centerPanel.add(warningBanner, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // Bottom Bar
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        JButton backSuspectsBtn = createSecondaryButton("<- Back to Evidence Board");
        backSuspectsBtn.addActionListener(e -> app.showEvidenceBoardScreen());

        JButton submitBtn = createPrimaryButton("Submit Accusation");
        submitBtn.addActionListener(e -> handleSubmitAccusation());

        bottomBar.add(backSuspectsBtn, BorderLayout.WEST);
        bottomBar.add(submitBtn, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);
    }

    @Override
    public void refreshScreen() {
        Case currentCase = app.getCurrentCase();
        if (currentCase == null) {
            return;
        }
        chosenSuspect = null;
        caseTitleLabel.setText(currentCase.getTitle());

        int done = currentCase.getInvestigatedCount();
        int total = currentCase.getEvidenceList().size();
        int deductions = currentCase.getDiscoveredDeductionsCount();
        int totalDed = currentCase.getDeductions().size();
        clueSummaryLabel.setText("Clues: " + done + "/" + total + "  |  Deductions: " + deductions + "/" + totalDed);
        clueSummaryLabel.setForeground(done == total ? Theme.SUCCESS_GREEN : Theme.WARNING_AMBER);

        rebuildSuspectCards(currentCase);
    }

    private void rebuildSuspectCards(Case currentCase) {
        suspectsGrid.removeAll();
        suspectGroup = new ButtonGroup();

        for (Suspect suspect : currentCase.getSuspectList()) {
            JPanel card = createAccusationCard(suspect);
            suspectsGrid.add(card);
        }
        suspectsGrid.revalidate();
        suspectsGrid.repaint();
    }

    private JPanel createAccusationCard(Suspect suspect) {
        boolean isSelected = suspect == chosenSuspect;
        JPanel card = new JPanel(new BorderLayout(8, 10));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setBackground(isSelected ? Theme.BG_CARD_HOVER : Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(isSelected ? Theme.GOLD : Theme.BORDER_BLUE, isSelected ? 2 : 1, true),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        JRadioButton radio = new JRadioButton("Accuse " + suspect.getName(), isSelected);
        radio.setFont(Theme.CARD_TITLE_FONT);
        radio.setForeground(isSelected ? Theme.GOLD_BRIGHT : Theme.TEXT_PRIMARY);
        radio.setOpaque(false);
        radio.setFocusPainted(false);
        suspectGroup.add(radio);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        JLabel roleLabel = new JLabel(suspect.getRole() + "  |  Suspicion: " + suspect.getSuspicionLevel() + "%");
        roleLabel.setFont(Theme.SMALL_BOLD_FONT);
        roleLabel.setForeground(Theme.GOLD);
        roleLabel.setAlignmentX(LEFT_ALIGNMENT);

        JTextArea summaryArea = createWrappedTextArea(
                suspect.getDescription(),
                Theme.BODY_FONT,
                Theme.TEXT_SECONDARY,
                isSelected ? Theme.BG_CARD_HOVER : Theme.BG_CARD
        );
        summaryArea.setAlignmentX(LEFT_ALIGNMENT);

        body.add(roleLabel);
        body.add(Box.createVerticalStrut(8));
        body.add(summaryArea);

        Runnable selectAction = () -> {
            chosenSuspect = suspect;
            rebuildSuspectCards(app.getCurrentCase());
        };

        radio.addActionListener(e -> selectAction.run());
        java.awt.event.MouseAdapter cardClickListener = new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selectAction.run();
            }
        };
        card.addMouseListener(cardClickListener);
        summaryArea.addMouseListener(cardClickListener);
        summaryArea.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        card.add(radio, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private void handleSubmitAccusation() {
        if (chosenSuspect == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a suspect before submitting your accusation.",
                    "No Suspect Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you certain you want to accuse " + chosenSuspect.getName() + "?\n"
                        + "Once submitted, the case verdict and score will be finalized.",
                "Confirm Final Accusation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            app.submitAccusation(chosenSuspect);
        }
    }
}
