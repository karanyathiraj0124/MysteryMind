package mysterymind.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import mysterymind.Main;
import mysterymind.Theme;

/**
 * Welcome screen featuring a custom-drawn detective badge, project title,
 * Start Investigation button, and Exit button.
 */
public class WelcomeScreen extends BaseScreen {

    public WelcomeScreen(Main app) {
        super(app);
        buildUI();
    }

    private void buildUI() {
        setLayout(new GridBagLayout());

        JPanel centerCard = new JPanel();
        centerCard.setLayout(new BoxLayout(centerCard, BoxLayout.Y_AXIS));
        centerCard.setBackground(Theme.BG_DARK_BLUE);
        centerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 2, true),
                BorderFactory.createEmptyBorder(36, 52, 36, 52)
        ));
        centerCard.setMaximumSize(new Dimension(620, 520));

        // Custom-painted detective magnifying glass emblem
        DetectiveEmblem emblem = new DetectiveEmblem();
        emblem.setAlignmentX(CENTER_ALIGNMENT);
        centerCard.add(emblem);
        centerCard.add(Box.createVerticalStrut(14));

        JLabel titleLabel = new JLabel("MYSTERYMIND", SwingConstants.CENTER);
        titleLabel.setFont(Theme.HERO_TITLE_FONT);
        titleLabel.setForeground(Theme.GOLD);
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);
        centerCard.add(titleLabel);
        centerCard.add(Box.createVerticalStrut(6));

        JLabel subtitleLabel = new JLabel("Detective Puzzle & Crime Investigation", SwingConstants.CENTER);
        subtitleLabel.setFont(Theme.SUBTITLE_FONT);
        subtitleLabel.setForeground(Theme.TEXT_SECONDARY);
        subtitleLabel.setAlignmentX(CENTER_ALIGNMENT);
        centerCard.add(subtitleLabel);
        centerCard.add(Box.createVerticalStrut(20));

        // Atmospheric briefing box
        JPanel quotePanel = new JPanel(new BorderLayout());
        quotePanel.setBackground(Theme.BG_INSET);
        quotePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_BLUE, 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));
        quotePanel.setMaximumSize(new Dimension(480, 95));

        var area = createWrappedTextArea(
                "Every locked room hides a mistake. Inspect forensic clues one by one, "
                        + "scrutinize suspicious alibis, and expose the true culprit.",
                Theme.BODY_FONT,
                Theme.TEXT_PRIMARY,
                Theme.BG_INSET
        );
        quotePanel.add(area, BorderLayout.CENTER);
        quotePanel.setAlignmentX(CENTER_ALIGNMENT);
        centerCard.add(quotePanel);
        centerCard.add(Box.createVerticalStrut(28));

        // Action buttons
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        buttonRow.setOpaque(false);

        JButton startBtn = createPrimaryButton("Start Investigation");
        startBtn.setPreferredSize(new Dimension(210, 44));
        startBtn.addActionListener(e -> app.showCaseSelection());

        JButton exitBtn = createDangerButton("Exit");
        exitBtn.setPreferredSize(new Dimension(130, 44));
        exitBtn.addActionListener(e -> System.exit(0));

        buttonRow.add(startBtn);
        buttonRow.add(exitBtn);
        buttonRow.setAlignmentX(CENTER_ALIGNMENT);
        centerCard.add(buttonRow);

        centerCard.add(Box.createVerticalStrut(20));
        JLabel footerHint = new JLabel("Core Java & Swing Desktop Edition  |  4 Active Case Files");
        footerHint.setFont(Theme.SMALL_FONT);
        footerHint.setForeground(Theme.TEXT_SECONDARY);
        footerHint.setAlignmentX(CENTER_ALIGNMENT);
        centerCard.add(footerHint);

        add(centerCard);
    }

    @Override
    public void refreshScreen() {
        // Welcome screen is static; nothing dynamic to reload.
    }

    /**
     * Custom Swing component drawing a gold magnifying glass emblem with Graphics2D.
     */
    private static class DetectiveEmblem extends JPanel {
        DetectiveEmblem() {
            setPreferredSize(new Dimension(96, 96));
            setMaximumSize(new Dimension(96, 96));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Outer badge circle
            g2.setColor(Theme.BG_INSET);
            g2.fillOval(4, 4, 88, 88);
            g2.setColor(Theme.GOLD_DIM);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(4, 4, 88, 88);

            // Magnifying glass handle
            g2.setColor(Theme.GOLD);
            g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(55, 55, 72, 72);

            // Magnifying glass lens
            g2.setColor(new Color(30, 48, 82));
            g2.fillOval(22, 20, 38, 38);
            g2.setColor(Theme.GOLD_BRIGHT);
            g2.setStroke(new BasicStroke(3.5f));
            g2.drawOval(22, 20, 38, 38);

            // Subtle lens gleam
            g2.setColor(new Color(242, 204, 92, 140));
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(28, 26, 20, 20, 110, 65);

            g2.dispose();
        }
    }
}
