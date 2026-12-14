package mysterymind.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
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

/**
 * Displays available mystery cases with title, description, difficulty badge,
 * and a button to launch the investigation.
 */
public class CaseSelection extends BaseScreen {
    private JPanel cardsGrid;

    public CaseSelection(Main app) {
        super(app);
        buildUI();
    }

    private void buildUI() {
        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        JButton backBtn = createSecondaryButton("<- Back to Welcome");
        backBtn.addActionListener(e -> app.showWelcomeScreen());
        rightActions.add(backBtn);

        JPanel header = createHeaderBar(
                "Active Case Dossiers",
                "Choose a mystery file to begin your investigation",
                rightActions
        );
        add(header, BorderLayout.NORTH);

        cardsGrid = new JPanel(new GridLayout(0, 2, 18, 18));
        cardsGrid.setBackground(Theme.BG_BLACK);
        cardsGrid.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));

        JScrollPane scrollPane = new JScrollPane(cardsGrid);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(Theme.BG_BLACK);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    @Override
    public void refreshScreen() {
        cardsGrid.removeAll();
        ArrayList<Case> cases = app.getCases();

        for (Case c : cases) {
            cardsGrid.add(createCaseCard(c));
        }

        cardsGrid.revalidate();
        cardsGrid.repaint();
    }

    private JPanel createCaseCard(Case mysteryCase) {
        JPanel card = new JPanel(new BorderLayout(10, 12));
        card.setBackground(Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        // Top row: Case ID + Difficulty pill
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel idLabel = new JLabel(mysteryCase.getCaseId());
        idLabel.setFont(Theme.SMALL_BOLD_FONT);
        idLabel.setForeground(Theme.GOLD);

        Color diffColor = Theme.getDifficultyColor(mysteryCase.getDifficulty());
        JLabel diffBadge = new JLabel("Difficulty: " + mysteryCase.getDifficulty());
        diffBadge.setFont(Theme.SMALL_BOLD_FONT);
        diffBadge.setForeground(diffColor);
        diffBadge.setBackground(Theme.BG_INSET);
        diffBadge.setOpaque(true);
        diffBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(diffColor, 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        topRow.add(idLabel, BorderLayout.WEST);
        topRow.add(diffBadge, BorderLayout.EAST);

        // Middle: Title + Description
        JPanel centerStack = new JPanel();
        centerStack.setLayout(new BoxLayout(centerStack, BoxLayout.Y_AXIS));
        centerStack.setOpaque(false);

        JLabel titleLabel = new JLabel(mysteryCase.getTitle());
        titleLabel.setFont(Theme.CARD_TITLE_FONT);
        titleLabel.setForeground(Theme.TEXT_PRIMARY);
        titleLabel.setAlignmentX(LEFT_ALIGNMENT);

        JTextArea descArea = createWrappedTextArea(
                mysteryCase.getDescription(),
                Theme.BODY_FONT,
                Theme.TEXT_SECONDARY,
                Theme.BG_CARD
        );
        descArea.setAlignmentX(LEFT_ALIGNMENT);

        centerStack.add(titleLabel);
        centerStack.add(Box.createVerticalStrut(10));
        centerStack.add(descArea);

        // Bottom: Metadata + Investigate button
        JPanel bottomRow = new JPanel(new BorderLayout());
        bottomRow.setOpaque(false);

        JLabel metaLabel = new JLabel(
                mysteryCase.getEvidenceList().size() + " Clues  |  "
                        + mysteryCase.getSuspectList().size() + " Suspects"
        );
        metaLabel.setFont(Theme.SMALL_FONT);
        metaLabel.setForeground(Theme.TEXT_SECONDARY);

        JButton openBtn = createPrimaryButton("Investigate Case");
        openBtn.setPreferredSize(new Dimension(165, 38));
        openBtn.addActionListener(e -> app.startCase(mysteryCase));

        bottomRow.add(metaLabel, BorderLayout.WEST);
        bottomRow.add(openBtn, BorderLayout.EAST);

        card.add(topRow, BorderLayout.NORTH);
        card.add(centerStack, BorderLayout.CENTER);
        card.add(bottomRow, BorderLayout.SOUTH);

        return card;
    }
}
