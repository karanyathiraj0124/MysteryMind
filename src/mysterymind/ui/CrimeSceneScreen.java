package mysterymind.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import mysterymind.Main;
import mysterymind.Theme;
import mysterymind.logic.InvestigationEngine;
import mysterymind.logic.InvestigationEngine.InspectionOutcome;
import mysterymind.model.Case;
import mysterymind.model.CrimeSceneObject;
import mysterymind.model.Evidence;

/**
 * Interactive Crime Scene Exploration screen.
 * Displays a custom-drawn crime scene with clickable forensic objects,
 * reveals investigation popups with hidden clues, and tracks progress without double-counting.
 */
public class CrimeSceneScreen extends BaseScreen {
    private final InvestigationEngine engine;

    private JLabel caseTitleLabel;
    private JLabel progressLabel;
    private JProgressBar sceneProgressBar;
    private CrimeSceneCanvas sceneCanvas;
    private JPanel checklistPanel;
    private JPanel discoveredCluesPanel;

    public CrimeSceneScreen(Main app, InvestigationEngine engine) {
        super(app);
        this.engine = engine;
        buildUI();
    }

    private void buildUI() {
        // Top Header + 5-Step Bar
        JPanel topContainer = new JPanel(new BorderLayout(0, 10));
        topContainer.setOpaque(false);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);

        progressLabel = new JLabel("Scene: 0 / 6  |  Hidden Clues: 0 / 3");
        progressLabel.setFont(Theme.BODY_BOLD_FONT);
        progressLabel.setForeground(Theme.GOLD);

        sceneProgressBar = new JProgressBar(0, 6);
        sceneProgressBar.setPreferredSize(new Dimension(110, 14));
        sceneProgressBar.setForeground(Theme.GOLD);
        sceneProgressBar.setBackground(Theme.BG_INSET);
        sceneProgressBar.setBorder(BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1));

        JButton backCasesBtn = createSecondaryButton("Change Case");
        backCasesBtn.addActionListener(e -> {
            sceneCanvas.stopAnimation();
            app.showCaseSelection();
        });

        rightPanel.add(progressLabel);
        rightPanel.add(sceneProgressBar);
        rightPanel.add(backCasesBtn);

        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setBackground(Theme.BG_DARK_BLUE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JPanel titleStack = new JPanel(new BorderLayout(0, 4));
        titleStack.setOpaque(false);
        caseTitleLabel = new JLabel("Crime Scene Exploration");
        caseTitleLabel.setFont(Theme.HEADER_FONT);
        caseTitleLabel.setForeground(Theme.GOLD);

        JLabel subLabel = new JLabel("Inspect objects in the crime scene illustration to uncover hidden clues");
        subLabel.setFont(Theme.SUBTITLE_FONT);
        subLabel.setForeground(Theme.TEXT_SECONDARY);

        titleStack.add(caseTitleLabel, BorderLayout.NORTH);
        titleStack.add(subLabel, BorderLayout.SOUTH);

        header.add(titleStack, BorderLayout.CENTER);
        header.add(rightPanel, BorderLayout.EAST);

        topContainer.add(header, BorderLayout.NORTH);
        topContainer.add(createStepBar(1), BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        // Center: Illustrated Scene Canvas + Right Checklist Sidebar
        JPanel centerSplit = new JPanel(new BorderLayout(16, 0));
        centerSplit.setOpaque(false);

        JPanel canvasFrame = new JPanel(new BorderLayout());
        canvasFrame.setBackground(Theme.BG_INSET);
        canvasFrame.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));
        sceneCanvas = new CrimeSceneCanvas(this::handleObjectClicked);
        canvasFrame.add(sceneCanvas, BorderLayout.CENTER);

        // Right Sidebar: Scene Objects & Discovered Hidden Clues
        JPanel sidePanel = new JPanel(new BorderLayout(0, 12));
        sidePanel.setBackground(Theme.BG_DARK_BLUE);
        sidePanel.setPreferredSize(new Dimension(285, 0));
        sidePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JLabel sideHeading = new JLabel("SCENE OBJECTS (CLICK TO INSPECT)");
        sideHeading.setFont(Theme.SMALL_BOLD_FONT);
        sideHeading.setForeground(Theme.GOLD);

        checklistPanel = new JPanel();
        checklistPanel.setLayout(new BoxLayout(checklistPanel, BoxLayout.Y_AXIS));
        checklistPanel.setBackground(Theme.BG_DARK_BLUE);

        JScrollPane listScroll = new JScrollPane(checklistPanel);
        listScroll.setBorder(null);
        listScroll.getViewport().setBackground(Theme.BG_DARK_BLUE);
        listScroll.getVerticalScrollBar().setUnitIncrement(12);

        JPanel cluesSection = new JPanel(new BorderLayout(0, 6));
        cluesSection.setBackground(Theme.BG_INSET);
        cluesSection.setPreferredSize(new Dimension(255, 165));
        cluesSection.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel cluesHeading = new JLabel("DISCOVERED HIDDEN CLUES");
        cluesHeading.setFont(Theme.SMALL_BOLD_FONT);
        cluesHeading.setForeground(Theme.GOLD_BRIGHT);

        discoveredCluesPanel = new JPanel();
        discoveredCluesPanel.setLayout(new BoxLayout(discoveredCluesPanel, BoxLayout.Y_AXIS));
        discoveredCluesPanel.setBackground(Theme.BG_INSET);

        JScrollPane cluesScroll = new JScrollPane(discoveredCluesPanel);
        cluesScroll.setBorder(null);
        cluesScroll.getViewport().setBackground(Theme.BG_INSET);

        cluesSection.add(cluesHeading, BorderLayout.NORTH);
        cluesSection.add(cluesScroll, BorderLayout.CENTER);

        sidePanel.add(sideHeading, BorderLayout.NORTH);
        sidePanel.add(listScroll, BorderLayout.CENTER);
        sidePanel.add(cluesSection, BorderLayout.SOUTH);

        centerSplit.add(canvasFrame, BorderLayout.CENTER);
        centerSplit.add(sidePanel, BorderLayout.EAST);
        add(centerSplit, BorderLayout.CENTER);

        // Bottom Navigation
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        JLabel tipLabel = new JLabel("Tip: Hidden clues found here unlock deeper interrogation questions and board deductions.");
        tipLabel.setFont(Theme.SMALL_FONT);
        tipLabel.setForeground(Theme.TEXT_SECONDARY);

        JButton toEvidenceBtn = createPrimaryButton("Proceed to Evidence Locker ->");
        toEvidenceBtn.addActionListener(e -> {
            sceneCanvas.stopAnimation();
            app.showEvidenceScreen();
        });

        bottomBar.add(tipLabel, BorderLayout.WEST);
        bottomBar.add(toEvidenceBtn, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);
    }

    @Override
    public void refreshScreen() {
        Case currentCase = app.getCurrentCase();
        if (currentCase == null) {
            return;
        }
        caseTitleLabel.setText(currentCase.getTitle() + "  —  Crime Scene");
        sceneCanvas.setCase(currentCase);
        updateProgressAndSidebar(currentCase);
    }

    public void stopSceneAnimation() {
        sceneCanvas.stopAnimation();
    }

    /**
     * Public method triggered when a scene object is clicked on the canvas or checklist.
     * Exposed so tests and UI interactions share the exact same inspection flow.
     */
    public void handleObjectClicked(CrimeSceneObject obj) {
        Case currentCase = app.getCurrentCase();
        if (currentCase == null || obj == null) {
            return;
        }
        InspectionOutcome outcome = engine.inspectSceneObject(currentCase, obj);
        updateProgressAndSidebar(currentCase);
        sceneCanvas.repaint();
        showInvestigationPopup(obj, outcome);
    }

    private void updateProgressAndSidebar(Case currentCase) {
        int inspected = currentCase.getInspectedSceneObjectCount();
        int totalObjs = currentCase.getCrimeSceneObjects().size();
        int cluesFound = currentCase.getDiscoveredHiddenClues().size();
        int totalHidden = currentCase.getTotalHiddenClueCount();

        progressLabel.setText("Objects: " + inspected + " / " + totalObjs
                + "  |  Hidden Clues: " + cluesFound + " / " + totalHidden);
        progressLabel.setForeground(cluesFound == totalHidden ? Theme.SUCCESS_GREEN : Theme.GOLD);

        sceneProgressBar.setMaximum(Math.max(1, totalObjs));
        sceneProgressBar.setValue(inspected);

        checklistPanel.removeAll();
        for (CrimeSceneObject obj : currentCase.getCrimeSceneObjects()) {
            checklistPanel.add(createObjectChip(obj));
            checklistPanel.add(Box.createVerticalStrut(6));
        }
        checklistPanel.revalidate();
        checklistPanel.repaint();

        discoveredCluesPanel.removeAll();
        ArrayList<Evidence> foundClues = currentCase.getDiscoveredHiddenClues();
        if (foundClues.isEmpty()) {
            JLabel emptyLbl = new JLabel("No hidden clues uncovered yet.");
            emptyLbl.setFont(Theme.SMALL_FONT);
            emptyLbl.setForeground(Theme.TEXT_SECONDARY);
            discoveredCluesPanel.add(emptyLbl);
        } else {
            for (Evidence ev : foundClues) {
                JLabel clueLbl = new JLabel("• " + ev.getName());
                clueLbl.setFont(Theme.SMALL_BOLD_FONT);
                clueLbl.setForeground(Theme.SUCCESS_GREEN);
                discoveredCluesPanel.add(clueLbl);
                discoveredCluesPanel.add(Box.createVerticalStrut(4));
            }
        }
        discoveredCluesPanel.revalidate();
        discoveredCluesPanel.repaint();
    }

    private JPanel createObjectChip(CrimeSceneObject obj) {
        JPanel chip = new JPanel(new BorderLayout(6, 2));
        chip.setMaximumSize(new Dimension(255, 44));
        chip.setPreferredSize(new Dimension(245, 42));
        chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chip.setBackground(obj.isInspected() ? Theme.BG_CARD : Theme.BG_INSET);
        chip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(obj.isInspected() ? Theme.GOLD_DIM : Theme.BORDER_BLUE, 1, true),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        JLabel name = new JLabel(obj.getName());
        name.setFont(Theme.SMALL_BOLD_FONT);
        name.setForeground(Theme.TEXT_PRIMARY);

        String statusText;
        Color statusColor;
        if (!obj.isInspected()) {
            statusText = "SEARCH";
            statusColor = Theme.GOLD;
        } else if (obj.isHiddenClueClaimed()) {
            statusText = "CLUE FOUND";
            statusColor = Theme.SUCCESS_GREEN;
        } else {
            statusText = "CHECKED";
            statusColor = Theme.TEXT_SECONDARY;
        }

        JLabel status = new JLabel(statusText);
        status.setFont(Theme.SMALL_BOLD_FONT);
        status.setForeground(statusColor);

        chip.add(name, BorderLayout.CENTER);
        chip.add(status, BorderLayout.EAST);

        chip.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleObjectClicked(obj);
            }
        });
        return chip;
    }

    private void showInvestigationPopup(CrimeSceneObject obj, InspectionOutcome outcome) {
        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Crime Scene Inspection — " + obj.getName(),
                JDialog.ModalityType.APPLICATION_MODAL
        );
        dialog.setSize(500, obj.hasHiddenClue() ? 360 : 270);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(12, 14));
        root.setBackground(Theme.BG_DARK_BLUE);
        root.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD, 2),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JPanel top = new JPanel(new BorderLayout(8, 4));
        top.setOpaque(false);
        JLabel title = new JLabel(obj.getName());
        title.setFont(Theme.HEADER_FONT);
        title.setForeground(Theme.GOLD);

        JLabel loc = new JLabel("Spot: " + obj.getLocationHint());
        loc.setFont(Theme.SMALL_BOLD_FONT);
        loc.setForeground(Theme.TEXT_SECONDARY);

        top.add(title, BorderLayout.NORTH);
        top.add(loc, BorderLayout.SOUTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        JTextArea desc = createWrappedTextArea(obj.getDescription(), Theme.BODY_FONT, Theme.TEXT_PRIMARY, Theme.BG_DARK_BLUE);
        desc.setAlignmentX(LEFT_ALIGNMENT);
        body.add(desc);

        if (obj.hasHiddenClue() && outcome.getHiddenClue() != null) {
            Evidence clue = outcome.getHiddenClue();
            body.add(Box.createVerticalStrut(14));

            JPanel clueCard = new JPanel(new BorderLayout(0, 6));
            clueCard.setBackground(Theme.BG_INSET);
            clueCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                            outcome.isNewlyDiscoveredClue() ? Theme.SUCCESS_GREEN : Theme.GOLD_DIM, 1, true),
                    BorderFactory.createEmptyBorder(12, 14, 12, 14)
            ));
            clueCard.setAlignmentX(LEFT_ALIGNMENT);

            String badgeTitle = outcome.isNewlyDiscoveredClue()
                    ? "NEW HIDDEN CLUE DISCOVERED: " + clue.getName()
                    : "ALREADY RECORDED CLUE: " + clue.getName();
            JLabel clueHeading = new JLabel(badgeTitle);
            clueHeading.setFont(Theme.SMALL_BOLD_FONT);
            clueHeading.setForeground(outcome.isNewlyDiscoveredClue() ? Theme.SUCCESS_GREEN : Theme.GOLD);

            JTextArea clueDetails = createWrappedTextArea(
                    clue.getForensicNotes(), Theme.BODY_FONT, Theme.TEXT_PRIMARY, Theme.BG_INSET);

            clueCard.add(clueHeading, BorderLayout.NORTH);
            clueCard.add(clueDetails, BorderLayout.CENTER);
            body.add(clueCard);
        }

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnRow.setOpaque(false);
        JButton closeBtn = createPrimaryButton("Log & Continue");
        closeBtn.addActionListener(e -> dialog.dispose());
        btnRow.add(closeBtn);

        root.add(top, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        root.add(btnRow, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setVisible(true);
    }
}
