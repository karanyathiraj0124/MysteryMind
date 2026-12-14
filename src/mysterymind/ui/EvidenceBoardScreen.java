package mysterymind.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import mysterymind.Main;
import mysterymind.Theme;
import mysterymind.logic.InvestigationEngine;
import mysterymind.logic.InvestigationEngine.ConnectionOutcome;
import mysterymind.model.Case;
import mysterymind.model.Deduction;
import mysterymind.model.Evidence;

/**
 * Interactive Detective Evidence Connection Board.
 * Displays discovered clues as selectable pinboard cards, checks logical links,
 * tracks deductions, and reveals unlocked story intelligence.
 */
public class EvidenceBoardScreen extends BaseScreen {
    private final InvestigationEngine engine;

    private JLabel caseTitleLabel;
    private JLabel deductionCountLabel;
    private JProgressBar deductionProgressBar;

    private JPanel cluesPinGrid;
    private JLabel slot1Label;
    private JLabel slot2Label;
    private JButton connectBtn;
    private JButton clearBtn;
    private JTextArea feedbackArea;
    private JPanel feedbackBanner;

    private JPanel deductionsListPanel;

    private Evidence firstSelected;
    private Evidence secondSelected;

    public EvidenceBoardScreen(Main app, InvestigationEngine engine) {
        super(app);
        this.engine = engine;
        buildUI();
    }

    private void buildUI() {
        JPanel topContainer = new JPanel(new BorderLayout(0, 10));
        topContainer.setOpaque(false);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);

        deductionCountLabel = new JLabel("Deductions: 0 / 3");
        deductionCountLabel.setFont(Theme.BODY_BOLD_FONT);
        deductionCountLabel.setForeground(Theme.GOLD);

        deductionProgressBar = new JProgressBar(0, 3);
        deductionProgressBar.setPreferredSize(new Dimension(100, 14));
        deductionProgressBar.setForeground(Theme.GOLD);
        deductionProgressBar.setBackground(Theme.BG_INSET);
        deductionProgressBar.setBorder(BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1));

        JButton backCasesBtn = createSecondaryButton("Change Case");
        backCasesBtn.addActionListener(e -> app.showCaseSelection());

        rightPanel.add(deductionCountLabel);
        rightPanel.add(deductionProgressBar);
        rightPanel.add(backCasesBtn);

        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setBackground(Theme.BG_DARK_BLUE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JPanel titleStack = new JPanel(new BorderLayout(0, 4));
        titleStack.setOpaque(false);
        caseTitleLabel = new JLabel("Evidence Connection Board");
        caseTitleLabel.setFont(Theme.HEADER_FONT);
        caseTitleLabel.setForeground(Theme.GOLD);

        JLabel subLabel = new JLabel("Select two discovered clues and click CONNECT EVIDENCE to uncover deductions & story intel");
        subLabel.setFont(Theme.SUBTITLE_FONT);
        subLabel.setForeground(Theme.TEXT_SECONDARY);

        titleStack.add(caseTitleLabel, BorderLayout.NORTH);
        titleStack.add(subLabel, BorderLayout.SOUTH);

        header.add(titleStack, BorderLayout.CENTER);
        header.add(rightPanel, BorderLayout.EAST);

        topContainer.add(header, BorderLayout.NORTH);
        topContainer.add(createStepBar(4), BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        // Center: Left Pinboard + Right Deductions/Intel Log
        JPanel centerSplit = new JPanel(new BorderLayout(16, 0));
        centerSplit.setOpaque(false);

        // Left: Pinboard Area
        JPanel boardWrapper = new PinboardPanel();
        boardWrapper.setLayout(new BorderLayout(0, 12));
        boardWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel pinHeading = new JLabel("DISCOVERED CLUES ON PINBOARD (SELECT TWO TO CONNECT)");
        pinHeading.setFont(Theme.SMALL_BOLD_FONT);
        pinHeading.setForeground(Theme.GOLD);

        cluesPinGrid = new JPanel(new GridLayout(0, 2, 12, 12));
        cluesPinGrid.setOpaque(false);

        JScrollPane pinScroll = new JScrollPane(cluesPinGrid);
        pinScroll.setBorder(null);
        pinScroll.setOpaque(false);
        pinScroll.getViewport().setOpaque(false);
        pinScroll.getVerticalScrollBar().setUnitIncrement(14);

        // Connection Controls + Feedback
        JPanel controlStack = new JPanel(new BorderLayout(0, 8));
        controlStack.setOpaque(false);

        JPanel slotBar = new JPanel(new BorderLayout(10, 0));
        slotBar.setBackground(Theme.BG_INSET);
        slotBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JPanel slotsPair = new JPanel(new GridLayout(1, 3, 8, 0));
        slotsPair.setOpaque(false);

        slot1Label = createSlotPill("Slot 1: [None]");
        JLabel linkArrow = new JLabel("<--->", SwingConstants.CENTER);
        linkArrow.setFont(Theme.BODY_BOLD_FONT);
        linkArrow.setForeground(Theme.GOLD);
        slot2Label = createSlotPill("Slot 2: [None]");

        slotsPair.add(slot1Label);
        slotsPair.add(linkArrow);
        slotsPair.add(slot2Label);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGroup.setOpaque(false);
        clearBtn = createSecondaryButton("Clear");
        clearBtn.addActionListener(e -> clearSelection());

        connectBtn = createPrimaryButton("CONNECT EVIDENCE");
        connectBtn.addActionListener(e -> handleConnectEvidence());

        btnGroup.add(clearBtn);
        btnGroup.add(connectBtn);

        slotBar.add(slotsPair, BorderLayout.CENTER);
        slotBar.add(btnGroup, BorderLayout.EAST);

        feedbackBanner = new JPanel(new BorderLayout());
        feedbackBanner.setBackground(Theme.BG_INSET);
        feedbackBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        feedbackArea = createWrappedTextArea(
                "Pick any two clue cards above, then click CONNECT EVIDENCE to test if they reveal a deduction.",
                Theme.SMALL_FONT, Theme.TEXT_SECONDARY, Theme.BG_INSET
        );
        feedbackBanner.add(feedbackArea, BorderLayout.CENTER);

        controlStack.add(slotBar, BorderLayout.NORTH);
        controlStack.add(feedbackBanner, BorderLayout.SOUTH);

        boardWrapper.add(pinHeading, BorderLayout.NORTH);
        boardWrapper.add(pinScroll, BorderLayout.CENTER);
        boardWrapper.add(controlStack, BorderLayout.SOUTH);

        // Right: Discovered Deductions & Story Intel
        JPanel deductionsWrapper = new JPanel(new BorderLayout(0, 10));
        deductionsWrapper.setBackground(Theme.BG_DARK_BLUE);
        deductionsWrapper.setPreferredSize(new Dimension(350, 0));
        deductionsWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JLabel dedHeading = new JLabel("DEDUCTIONS & STORY INTEL");
        dedHeading.setFont(Theme.SMALL_BOLD_FONT);
        dedHeading.setForeground(Theme.GOLD);
        deductionsWrapper.add(dedHeading, BorderLayout.NORTH);

        deductionsListPanel = new JPanel();
        deductionsListPanel.setLayout(new BoxLayout(deductionsListPanel, BoxLayout.Y_AXIS));
        deductionsListPanel.setBackground(Theme.BG_DARK_BLUE);

        JScrollPane dedScroll = new JScrollPane(deductionsListPanel);
        dedScroll.setBorder(null);
        dedScroll.getViewport().setBackground(Theme.BG_DARK_BLUE);
        dedScroll.getVerticalScrollBar().setUnitIncrement(14);
        deductionsWrapper.add(dedScroll, BorderLayout.CENTER);

        centerSplit.add(boardWrapper, BorderLayout.CENTER);
        centerSplit.add(deductionsWrapper, BorderLayout.EAST);
        add(centerSplit, BorderLayout.CENTER);

        // Bottom Navigation
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        JButton backInterrogateBtn = createSecondaryButton("<- Back to Interrogation");
        backInterrogateBtn.addActionListener(e -> app.showSuspectScreen());

        JButton toAccuseBtn = createPrimaryButton("Proceed to Final Accusation ->");
        toAccuseBtn.addActionListener(e -> app.showAccusationScreen());

        bottomBar.add(backInterrogateBtn, BorderLayout.WEST);
        bottomBar.add(toAccuseBtn, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);
    }

    private JLabel createSlotPill(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(Theme.SMALL_BOLD_FONT);
        lbl.setForeground(Theme.TEXT_PRIMARY);
        lbl.setBackground(Theme.BG_DARK_BLUE);
        lbl.setOpaque(true);
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        return lbl;
    }

    @Override
    public void refreshScreen() {
        Case currentCase = app.getCurrentCase();
        if (currentCase == null) {
            return;
        }
        caseTitleLabel.setText(currentCase.getTitle() + "  —  Evidence Board");

        ArrayList<Evidence> available = engine.getDiscoveredClues(currentCase);
        if (firstSelected != null && !available.contains(firstSelected)) {
            firstSelected = null;
        }
        if (secondSelected != null && !available.contains(secondSelected)) {
            secondSelected = null;
        }

        updateSelectionSlots();
        updateProgress(currentCase);
        rebuildClueCards(currentCase, available);
        rebuildDeductionsList(currentCase);
    }

    private void updateProgress(Case currentCase) {
        int found = currentCase.getDiscoveredDeductionsCount();
        int total = currentCase.getDeductions().size();
        deductionCountLabel.setText("Deductions: " + found + " / " + total);
        deductionCountLabel.setForeground(found == total && total > 0 ? Theme.SUCCESS_GREEN : Theme.GOLD);
        deductionProgressBar.setMaximum(Math.max(1, total));
        deductionProgressBar.setValue(found);
    }

    private void rebuildClueCards(Case currentCase, ArrayList<Evidence> available) {
        cluesPinGrid.removeAll();
        if (available.isEmpty()) {
            JPanel emptyCard = new JPanel(new BorderLayout(0, 8));
            emptyCard.setBackground(Theme.BG_CARD);
            emptyCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.WARNING_AMBER, 1, true),
                    BorderFactory.createEmptyBorder(16, 18, 16, 18)
            ));
            JLabel title = new JLabel("No Clues Pinned Yet");
            title.setFont(Theme.CARD_TITLE_FONT);
            title.setForeground(Theme.WARNING_AMBER);
            JTextArea note = createWrappedTextArea(
                    "Explore the Crime Scene (Step 1) and investigate items in the Evidence Locker (Step 2) to pin clues onto your board.",
                    Theme.BODY_FONT, Theme.TEXT_PRIMARY, Theme.BG_CARD
            );
            emptyCard.add(title, BorderLayout.NORTH);
            emptyCard.add(note, BorderLayout.CENTER);
            cluesPinGrid.add(emptyCard);
        } else {
            for (Evidence ev : available) {
                cluesPinGrid.add(createPinCard(currentCase, ev));
            }
        }
        cluesPinGrid.revalidate();
        cluesPinGrid.repaint();
    }

    private JPanel createPinCard(Case currentCase, Evidence ev) {
        boolean isFirst = ev == firstSelected;
        boolean isSecond = ev == secondSelected;
        boolean selected = isFirst || isSecond;

        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setBackground(selected ? Theme.BG_CARD_HOVER : Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        isFirst ? Theme.GOLD_BRIGHT : (isSecond ? Theme.INFO_BLUE : Theme.BORDER_BLUE),
                        selected ? 2 : 1, true),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JPanel top = new JPanel(new BorderLayout(6, 0));
        top.setOpaque(false);

        JLabel title = new JLabel(ev.getName());
        title.setFont(Theme.BODY_BOLD_FONT);
        title.setForeground(selected ? Theme.GOLD_BRIGHT : Theme.TEXT_PRIMARY);

        String tagText = isFirst ? "SLOT 1" : (isSecond ? "SLOT 2" : (ev.isHiddenClue() ? "SCENE" : "LAB"));
        Color tagFg = selected ? Theme.BG_BLACK : (ev.isHiddenClue() ? Theme.INFO_BLUE : Theme.GOLD);
        Color tagBg = isFirst ? Theme.GOLD : (isSecond ? Theme.INFO_BLUE : Theme.BG_INSET);
        JLabel tag = createBadgeLabel(tagText, tagFg, tagBg, Theme.BORDER_BLUE);

        top.add(title, BorderLayout.CENTER);
        top.add(tag, BorderLayout.EAST);

        JTextArea snippet = createWrappedTextArea(
                ev.getForensicNotes(),
                Theme.SMALL_FONT, Theme.TEXT_SECONDARY,
                selected ? Theme.BG_CARD_HOVER : Theme.BG_CARD
        );

        card.add(top, BorderLayout.NORTH);
        card.add(snippet, BorderLayout.CENTER);

        MouseAdapter clickHandler = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggleClueSelection(currentCase, ev);
            }
        };
        card.addMouseListener(clickHandler);
        snippet.addMouseListener(clickHandler);
        snippet.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return card;
    }

    private void toggleClueSelection(Case currentCase, Evidence ev) {
        if (ev == firstSelected) {
            firstSelected = secondSelected;
            secondSelected = null;
        } else if (ev == secondSelected) {
            secondSelected = null;
        } else if (firstSelected == null) {
            firstSelected = ev;
        } else if (secondSelected == null) {
            secondSelected = ev;
        } else {
            firstSelected = secondSelected;
            secondSelected = ev;
        }

        updateSelectionSlots();
        rebuildClueCards(currentCase, engine.getDiscoveredClues(currentCase));
    }

    private void clearSelection() {
        firstSelected = null;
        secondSelected = null;
        updateSelectionSlots();
        Case currentCase = app.getCurrentCase();
        if (currentCase != null) {
            rebuildClueCards(currentCase, engine.getDiscoveredClues(currentCase));
        }
    }

    private void updateSelectionSlots() {
        slot1Label.setText(firstSelected != null ? firstSelected.getName() : "Slot 1: [None]");
        slot1Label.setForeground(firstSelected != null ? Theme.GOLD_BRIGHT : Theme.TEXT_SECONDARY);
        slot2Label.setText(secondSelected != null ? secondSelected.getName() : "Slot 2: [None]");
        slot2Label.setForeground(secondSelected != null ? Theme.INFO_BLUE : Theme.TEXT_SECONDARY);
        connectBtn.setEnabled(firstSelected != null && secondSelected != null);
    }

    /**
     * Evaluates the selected clue pair through InvestigationEngine.
     */
    public void handleConnectEvidence() {
        Case currentCase = app.getCurrentCase();
        if (currentCase == null) {
            return;
        }
        ConnectionOutcome outcome = engine.connectEvidence(currentCase, firstSelected, secondSelected);
        if (outcome.getStatus() == ConnectionOutcome.Status.NEW_DEDUCTION) {
            Deduction d = outcome.getDeduction();
            feedbackArea.setText("DEDUCTION UNLOCKED — " + d.getName() + ": " + d.getDescription());
            feedbackArea.setForeground(Theme.SUCCESS_GREEN);
            feedbackBanner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.SUCCESS_GREEN, 1, true),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
            ));
            firstSelected = null;
            secondSelected = null;
            updateSelectionSlots();
            updateProgress(currentCase);
            rebuildClueCards(currentCase, engine.getDiscoveredClues(currentCase));
            rebuildDeductionsList(currentCase);
        } else if (outcome.getStatus() == ConnectionOutcome.Status.ALREADY_DISCOVERED) {
            feedbackArea.setText(outcome.getMessage());
            feedbackArea.setForeground(Theme.GOLD_BRIGHT);
            feedbackBanner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
            ));
        } else {
            feedbackArea.setText(outcome.getMessage());
            feedbackArea.setForeground(Theme.WARNING_AMBER);
            feedbackBanner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.WARNING_AMBER, 1, true),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
            ));
        }
    }

    private void rebuildDeductionsList(Case currentCase) {
        deductionsListPanel.removeAll();
        int unlocked = 0;
        for (Deduction d : currentCase.getDeductions()) {
            if (d.isDiscovered()) {
                unlocked++;
                deductionsListPanel.add(createDeductionCard(currentCase, d));
                deductionsListPanel.add(Box.createVerticalStrut(10));
            }
        }
        if (unlocked == 0) {
            JPanel placeholder = new JPanel(new BorderLayout(0, 6));
            placeholder.setBackground(Theme.BG_INSET);
            placeholder.setMaximumSize(new Dimension(320, 110));
            placeholder.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                    BorderFactory.createEmptyBorder(12, 12, 12, 12)
            ));
            JTextArea hint = createWrappedTextArea(
                    "Connect matching clue pairs on the pinboard to reveal case deductions and classified story intelligence.",
                    Theme.SMALL_FONT, Theme.TEXT_SECONDARY, Theme.BG_INSET
            );
            placeholder.add(hint, BorderLayout.CENTER);
            deductionsListPanel.add(placeholder);
        }
        deductionsListPanel.revalidate();
        deductionsListPanel.repaint();
    }

    private JPanel createDeductionCard(Case currentCase, Deduction d) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.BG_CARD);
        card.setMaximumSize(new Dimension(322, 230));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD, 1, true),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel title = new JLabel(d.getName());
        title.setFont(Theme.BODY_BOLD_FONT);
        title.setForeground(Theme.GOLD_BRIGHT);
        title.setAlignmentX(LEFT_ALIGNMENT);

        Evidence a = currentCase.findClueById(d.getClueIdA());
        Evidence b = currentCase.findClueById(d.getClueIdB());
        String pairText = (a != null ? a.getName() : d.getClueIdA())
                + "  +  " + (b != null ? b.getName() : d.getClueIdB());
        JLabel pairLbl = new JLabel(pairText);
        pairLbl.setFont(Theme.SMALL_FONT);
        pairLbl.setForeground(Theme.INFO_BLUE);
        pairLbl.setAlignmentX(LEFT_ALIGNMENT);

        JTextArea desc = createWrappedTextArea(d.getDescription(), Theme.SMALL_FONT, Theme.TEXT_PRIMARY, Theme.BG_CARD);
        desc.setAlignmentX(LEFT_ALIGNMENT);

        JPanel intelBox = new JPanel(new BorderLayout());
        intelBox.setBackground(Theme.BG_INSET);
        intelBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, Theme.SUCCESS_GREEN),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        intelBox.setAlignmentX(LEFT_ALIGNMENT);

        JTextArea intelArea = createWrappedTextArea(
                d.getStoryUnlockInfo(), Theme.SMALL_FONT, Theme.SUCCESS_GREEN, Theme.BG_INSET
        );
        intelBox.add(intelArea, BorderLayout.CENTER);

        card.add(title);
        card.add(Box.createVerticalStrut(3));
        card.add(pairLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(desc);
        card.add(Box.createVerticalStrut(8));
        card.add(intelBox);
        return card;
    }

    /**
     * Custom pinboard grid backdrop painted behind the clue cards.
     */
    private static class PinboardPanel extends JPanel {
        PinboardPanel() {
            setBackground(new Color(14, 21, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(26, 39, 66));
            int step = 28;
            for (int x = 0; x < getWidth(); x += step) {
                g2.drawLine(x, 0, x, getHeight());
            }
            for (int y = 0; y < getHeight(); y += step) {
                g2.drawLine(0, y, getWidth(), y);
            }
            g2.dispose();
        }
    }
}
