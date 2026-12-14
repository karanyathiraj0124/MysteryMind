package mysterymind.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.Border;
import mysterymind.Main;
import mysterymind.Theme;

/**
 * Base parent class for all screens in MysteryMind.
 * Demonstrates Inheritance by providing shared dark-detective styling,
 * reusable component builders, and screen lifecycle hooks.
 */
public abstract class BaseScreen extends JPanel {
    protected Main app;

    public BaseScreen(Main app) {
        this.app = app;
        setBackground(Theme.BG_BLACK);
        setLayout(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
    }

    /**
     * Called by Main whenever this screen becomes visible so it can load fresh case data.
     */
    public abstract void refreshScreen();

    /**
     * Creates a primary gold-filled detective action button with hover highlight.
     */
    protected JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, Theme.GOLD, Theme.BG_BLACK, Theme.GOLD_BRIGHT, Theme.GOLD_BRIGHT);
        return button;
    }

    /**
     * Creates a secondary dark-blue button with gold text and border.
     */
    protected JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, Theme.BG_DARK_BLUE, Theme.GOLD, Theme.BG_CARD_HOVER, Theme.GOLD);
        return button;
    }

    /**
     * Creates a subtle danger/exit button.
     */
    protected JButton createDangerButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, new Color(56, 22, 28), Theme.TEXT_PRIMARY, new Color(92, 32, 40), Theme.DANGER_CRIMSON);
        return button;
    }

    private void styleButton(JButton button, Color normalBg, Color fg, Color hoverBg, Color borderColor) {
        button.setFont(Theme.BUTTON_FONT);
        button.setForeground(fg);
        button.setBackground(normalBg);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Border line = BorderFactory.createLineBorder(borderColor, 1, true);
        Border pad = BorderFactory.createEmptyBorder(10, 20, 10, 20);
        button.setBorder(BorderFactory.createCompoundBorder(line, pad));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(hoverBg);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(normalBg);
            }
        });
    }

    /**
     * Creates a non-editable, word-wrapped JTextArea styled to match dark panels.
     */
    protected JTextArea createWrappedTextArea(String text, Font font, Color fg, Color bg) {
        JTextArea area = new JTextArea(text);
        area.setFont(font);
        area.setForeground(fg);
        area.setBackground(bg);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setBorder(null);
        return area;
    }

    /**
     * Builds a consistent top header bar with title, subtitle, and optional right-side badge/button.
     */
    protected JPanel createHeaderBar(String title, String subtitle, JPanel rightPanel) {
        JPanel header = new JPanel(new BorderLayout(12, 6));
        header.setBackground(Theme.BG_DARK_BLUE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.GOLD_DIM, 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JPanel titleStack = new JPanel(new BorderLayout(0, 4));
        titleStack.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.HEADER_FONT);
        titleLabel.setForeground(Theme.GOLD);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(Theme.SUBTITLE_FONT);
        subLabel.setForeground(Theme.TEXT_SECONDARY);

        titleStack.add(titleLabel, BorderLayout.NORTH);
        titleStack.add(subLabel, BorderLayout.SOUTH);

        header.add(titleStack, BorderLayout.CENTER);
        if (rightPanel != null) {
            rightPanel.setOpaque(false);
            header.add(rightPanel, BorderLayout.EAST);
        }
        return header;
    }

    /**
     * Builds the 5-step investigation breadcrumb bar:
     * 1. Crime Scene -> 2. Evidence -> 3. Interrogation -> 4. Evidence Board -> 5. Accusation
     * Clicking any step navigates directly to that screen when a case is active.
     */
    protected JPanel createStepBar(int activeStep) {
        JPanel stepPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        stepPanel.setOpaque(false);

        String[] steps = {
            "1. Crime Scene",
            "2. Evidence Locker",
            "3. Interrogation",
            "4. Evidence Board",
            "5. Accusation"
        };
        for (int i = 0; i < steps.length; i++) {
            final int stepNum = i + 1;
            JLabel badge = new JLabel(steps[i]);
            badge.setFont(Theme.SMALL_BOLD_FONT);
            boolean isActive = stepNum == activeStep;
            badge.setForeground(isActive ? Theme.BG_BLACK : Theme.TEXT_SECONDARY);
            badge.setBackground(isActive ? Theme.GOLD : Theme.BG_INSET);
            badge.setOpaque(true);
            badge.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            badge.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(isActive ? Theme.GOLD_BRIGHT : Theme.BORDER_BLUE, 1, true),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            badge.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    navigateToStep(stepNum);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!isActive) {
                        badge.setForeground(Theme.GOLD_BRIGHT);
                        badge.setBackground(Theme.BG_CARD_HOVER);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (!isActive) {
                        badge.setForeground(Theme.TEXT_SECONDARY);
                        badge.setBackground(Theme.BG_INSET);
                    }
                }
            });
            stepPanel.add(badge);
        }
        stepPanel.setPreferredSize(new Dimension(680, 32));
        return stepPanel;
    }

    private void navigateToStep(int stepNum) {
        if (app.getCurrentCase() == null) {
            return;
        }
        switch (stepNum) {
            case 1:
                app.showCrimeSceneScreen();
                break;
            case 2:
                app.showEvidenceScreen();
                break;
            case 3:
                app.showSuspectScreen();
                break;
            case 4:
                app.showEvidenceBoardScreen();
                break;
            case 5:
                app.showAccusationScreen();
                break;
            default:
                break;
        }
    }

    /**
     * Creates a reusable styled status pill/badge label.
     */
    protected JLabel createBadgeLabel(String text, Color fg, Color bg, Color border) {
        JLabel badge = new JLabel(text);
        badge.setFont(Theme.SMALL_BOLD_FONT);
        badge.setForeground(fg);
        badge.setBackground(bg);
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border, 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        return badge;
    }
}
