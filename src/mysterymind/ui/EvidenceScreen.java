package mysterymind.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import mysterymind.Main;
import mysterymind.Theme;
import mysterymind.model.Case;
import mysterymind.model.Evidence;

/**
 * Displays all clues for the selected case and allows the player
 * to investigate each clue one by one to uncover forensic details.
 */
public class EvidenceScreen extends BaseScreen {
    private JLabel caseTitleLabel;
    private JLabel progressLabel;
    private JPanel clueListPanel;

    private JLabel clueNameLabel;
    private JLabel clueLocationLabel;
    private JLabel clueStatusBadge;
    private JTextArea clueDescArea;
    private JTextArea forensicArea;
    private JPanel forensicBox;
    private JButton investigateBtn;

    private Evidence selectedEvidence;

    public EvidenceScreen(Main app) {
        super(app);
        buildUI();
    }

    private void buildUI() {
        // Top Header + Step Bar
        JPanel topContainer = new JPanel(new BorderLayout(0, 10));
        topContainer.setOpaque(false);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        progressLabel = new JLabel("Clues Investigated: 0 / 0");
        progressLabel.setFont(Theme.BODY_BOLD_FONT);
        progressLabel.setForeground(Theme.GOLD);

        JButton backCasesBtn = createSecondaryButton("Change Case");
        backCasesBtn.addActionListener(e -> app.showCaseSelection());

        rightPanel.add(progressLabel);
        rightPanel.add(backCasesBtn);

        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setBackground(Theme.BG_DARK_BLUE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JPanel titleStack = new JPanel(new BorderLayout(0, 4));
        titleStack.setOpaque(false);
        caseTitleLabel = new JLabel("Case Investigation");
        caseTitleLabel.setFont(Theme.HEADER_FONT);
        caseTitleLabel.setForeground(Theme.GOLD);

        JLabel subLabel = new JLabel("Evidence Locker — Inspect each clue carefully before questioning suspects");
        subLabel.setFont(Theme.SUBTITLE_FONT);
        subLabel.setForeground(Theme.TEXT_SECONDARY);

        titleStack.add(caseTitleLabel, BorderLayout.NORTH);
        titleStack.add(subLabel, BorderLayout.SOUTH);

        rightPanel.setOpaque(false);
        header.add(titleStack, BorderLayout.CENTER);
        header.add(rightPanel, BorderLayout.EAST);

        topContainer.add(header, BorderLayout.NORTH);
        topContainer.add(createStepBar(2), BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        // Center Content: Left Clue List + Right Forensic Desk
        JPanel centerSplit = new JPanel(new BorderLayout(18, 0));
        centerSplit.setOpaque(false);

        // Left Panel
        JPanel leftWrapper = new JPanel(new BorderLayout(0, 10));
        leftWrapper.setBackground(Theme.BG_DARK_BLUE);
        leftWrapper.setPreferredSize(new Dimension(320, 0));
        leftWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JLabel listHeading = new JLabel("COLLECTED CLUES");
        listHeading.setFont(Theme.SMALL_BOLD_FONT);
        listHeading.setForeground(Theme.GOLD);
        leftWrapper.add(listHeading, BorderLayout.NORTH);

        clueListPanel = new JPanel();
        clueListPanel.setLayout(new BoxLayout(clueListPanel, BoxLayout.Y_AXIS));
        clueListPanel.setBackground(Theme.BG_DARK_BLUE);

        JScrollPane clueScroll = new JScrollPane(clueListPanel);
        clueScroll.setBorder(null);
        clueScroll.getViewport().setBackground(Theme.BG_DARK_BLUE);
        clueScroll.getVerticalScrollBar().setUnitIncrement(14);
        leftWrapper.add(clueScroll, BorderLayout.CENTER);

        // Right Panel (Inspection Desk)
        JPanel detailCard = new JPanel(new BorderLayout(0, 14));
        detailCard.setBackground(Theme.BG_CARD);
        detailCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(22, 24, 22, 24)
        ));

        JPanel detailTop = new JPanel(new BorderLayout(10, 6));
        detailTop.setOpaque(false);

        JPanel nameLocStack = new JPanel(new BorderLayout(0, 4));
        nameLocStack.setOpaque(false);
        clueNameLabel = new JLabel("Select a clue");
        clueNameLabel.setFont(Theme.HEADER_FONT);
        clueNameLabel.setForeground(Theme.TEXT_PRIMARY);

        clueLocationLabel = new JLabel("Location: -");
        clueLocationLabel.setFont(Theme.SMALL_BOLD_FONT);
        clueLocationLabel.setForeground(Theme.GOLD);

        nameLocStack.add(clueNameLabel, BorderLayout.NORTH);
        nameLocStack.add(clueLocationLabel, BorderLayout.SOUTH);

        clueStatusBadge = new JLabel("UNEXAMINED");
        clueStatusBadge.setFont(Theme.SMALL_BOLD_FONT);
        clueStatusBadge.setOpaque(true);
        clueStatusBadge.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        detailTop.add(nameLocStack, BorderLayout.CENTER);
        detailTop.add(clueStatusBadge, BorderLayout.EAST);

        // Body stack inside detailCard
        JPanel detailBody = new JPanel();
        detailBody.setLayout(new BoxLayout(detailBody, BoxLayout.Y_AXIS));
        detailBody.setOpaque(false);

        JLabel obsHeading = new JLabel("INITIAL OBSERVATION");
        obsHeading.setFont(Theme.SMALL_BOLD_FONT);
        obsHeading.setForeground(Theme.TEXT_SECONDARY);
        obsHeading.setAlignmentX(LEFT_ALIGNMENT);

        clueDescArea = createWrappedTextArea("", Theme.BODY_FONT, Theme.TEXT_PRIMARY, Theme.BG_CARD);
        clueDescArea.setAlignmentX(LEFT_ALIGNMENT);

        forensicBox = new JPanel(new BorderLayout(0, 8));
        forensicBox.setBackground(Theme.BG_INSET);
        forensicBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        forensicBox.setAlignmentX(LEFT_ALIGNMENT);

        JLabel forensicHeading = new JLabel("FORENSIC LAB ANALYSIS");
        forensicHeading.setFont(Theme.SMALL_BOLD_FONT);
        forensicHeading.setForeground(Theme.GOLD);

        forensicArea = createWrappedTextArea("", Theme.BODY_FONT, Theme.TEXT_PRIMARY, Theme.BG_INSET);
        forensicBox.add(forensicHeading, BorderLayout.NORTH);
        forensicBox.add(forensicArea, BorderLayout.CENTER);

        detailBody.add(obsHeading);
        detailBody.add(Box.createVerticalStrut(6));
        detailBody.add(clueDescArea);
        detailBody.add(Box.createVerticalStrut(18));
        detailBody.add(forensicBox);

        JPanel inspectActionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        inspectActionRow.setOpaque(false);
        investigateBtn = createPrimaryButton("Investigate Clue");
        investigateBtn.addActionListener(e -> investigateSelectedClue());
        inspectActionRow.add(investigateBtn);

        detailCard.add(detailTop, BorderLayout.NORTH);
        detailCard.add(detailBody, BorderLayout.CENTER);
        detailCard.add(inspectActionRow, BorderLayout.SOUTH);

        centerSplit.add(leftWrapper, BorderLayout.WEST);
        centerSplit.add(detailCard, BorderLayout.CENTER);
        add(centerSplit, BorderLayout.CENTER);

        // Bottom Navigation Bar
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        JButton backSceneBtn = createSecondaryButton("<- Back to Crime Scene");
        backSceneBtn.addActionListener(e -> app.showCrimeSceneScreen());

        JLabel tipLabel = new JLabel("Tip: Investigating every clue unlocks interrogation questions & board deductions.");
        tipLabel.setFont(Theme.SMALL_FONT);
        tipLabel.setForeground(Theme.TEXT_SECONDARY);
        tipLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        JButton toSuspectsBtn = createPrimaryButton("Proceed to Interrogation ->");
        toSuspectsBtn.addActionListener(e -> app.showSuspectScreen());

        bottomBar.add(backSceneBtn, BorderLayout.WEST);
        bottomBar.add(tipLabel, BorderLayout.CENTER);
        bottomBar.add(toSuspectsBtn, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);
    }

    @Override
    public void refreshScreen() {
        Case currentCase = app.getCurrentCase();
        if (currentCase == null) {
            return;
        }
        caseTitleLabel.setText(currentCase.getTitle() + "  [" + currentCase.getDifficulty() + "]");

        ArrayList<Evidence> list = currentCase.getEvidenceList();
        ArrayList<Evidence> hidden = currentCase.getDiscoveredHiddenClues();
        boolean validSelection = selectedEvidence != null
                && (list.contains(selectedEvidence) || hidden.contains(selectedEvidence));
        if (!list.isEmpty() && !validSelection) {
            selectedEvidence = list.get(0);
        }

        rebuildClueList(currentCase);
        updateProgressLabel(currentCase);
        showClueDetails(selectedEvidence);
    }

    private void rebuildClueList(Case currentCase) {
        clueListPanel.removeAll();
        for (Evidence ev : currentCase.getEvidenceList()) {
            JPanel itemBtn = createClueListItem(ev);
            clueListPanel.add(itemBtn);
            clueListPanel.add(Box.createVerticalStrut(10));
        }
        ArrayList<Evidence> sceneClues = currentCase.getDiscoveredHiddenClues();
        if (!sceneClues.isEmpty()) {
            JLabel sceneHeading = new JLabel("CRIME SCENE DISCOVERIES");
            sceneHeading.setFont(Theme.SMALL_BOLD_FONT);
            sceneHeading.setForeground(Theme.GOLD_BRIGHT);
            clueListPanel.add(Box.createVerticalStrut(4));
            clueListPanel.add(sceneHeading);
            clueListPanel.add(Box.createVerticalStrut(8));
            for (Evidence ev : sceneClues) {
                clueListPanel.add(createClueListItem(ev));
                clueListPanel.add(Box.createVerticalStrut(10));
            }
        }
        clueListPanel.revalidate();
        clueListPanel.repaint();
    }

    private JPanel createClueListItem(Evidence ev) {
        boolean isSelected = ev == selectedEvidence;
        JPanel card = new JPanel(new BorderLayout(6, 4));
        card.setMaximumSize(new Dimension(290, 74));
        card.setPreferredSize(new Dimension(280, 72));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setBackground(isSelected ? Theme.BG_CARD_HOVER : Theme.BG_INSET);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(isSelected ? Theme.GOLD : Theme.BORDER_BLUE, isSelected ? 2 : 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel title = new JLabel(ev.getName());
        title.setFont(Theme.BODY_BOLD_FONT);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel loc = new JLabel(ev.getLocationFound());
        loc.setFont(Theme.SMALL_FONT);
        loc.setForeground(Theme.TEXT_SECONDARY);

        JLabel status = new JLabel(ev.isHiddenClue() ? "SCENE" : (ev.isInvestigated() ? "INSPECTED" : "NEW"));
        status.setFont(Theme.SMALL_BOLD_FONT);
        status.setForeground(ev.isHiddenClue() ? Theme.INFO_BLUE : (ev.isInvestigated() ? Theme.SUCCESS_GREEN : Theme.GOLD));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title, BorderLayout.CENTER);
        top.add(status, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(loc, BorderLayout.SOUTH);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                selectedEvidence = ev;
                rebuildClueList(app.getCurrentCase());
                showClueDetails(ev);
            }
        });
        return card;
    }

    private void showClueDetails(Evidence ev) {
        if (ev == null) {
            return;
        }
        clueNameLabel.setText(ev.getName());
        clueLocationLabel.setText("Location Found: " + ev.getLocationFound());
        clueDescArea.setText(ev.getDescription());

        if (ev.isInvestigated()) {
            clueStatusBadge.setText("INVESTIGATED");
            clueStatusBadge.setForeground(Theme.BG_BLACK);
            clueStatusBadge.setBackground(Theme.SUCCESS_GREEN);

            forensicArea.setText(ev.getForensicNotes());
            forensicArea.setForeground(Theme.TEXT_PRIMARY);
            forensicBox.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                    BorderFactory.createEmptyBorder(14, 16, 14, 16)
            ));
            investigateBtn.setText("Clue Investigated");
            investigateBtn.setEnabled(false);
        } else {
            clueStatusBadge.setText("UNEXAMINED");
            clueStatusBadge.setForeground(Theme.BG_BLACK);
            clueStatusBadge.setBackground(Theme.GOLD);

            forensicArea.setText(
                    "Forensic findings are sealed. Click 'Investigate Clue' below to examine this evidence closely."
            );
            forensicArea.setForeground(Theme.TEXT_SECONDARY);
            forensicBox.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                    BorderFactory.createEmptyBorder(14, 16, 14, 16)
            ));
            investigateBtn.setText("Investigate Clue");
            investigateBtn.setEnabled(true);
        }
    }

    private void investigateSelectedClue() {
        if (selectedEvidence == null) {
            return;
        }
        selectedEvidence.investigate();
        Case currentCase = app.getCurrentCase();
        updateProgressLabel(currentCase);
        rebuildClueList(currentCase);
        showClueDetails(selectedEvidence);
    }

    private void updateProgressLabel(Case currentCase) {
        int done = currentCase.getInvestigatedCount();
        int total = currentCase.getEvidenceList().size();
        progressLabel.setText("Clues Investigated: " + done + " / " + total);
        progressLabel.setForeground(done == total ? Theme.SUCCESS_GREEN : Theme.GOLD);
    }
}
