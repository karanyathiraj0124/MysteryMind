package mysterymind;

import java.awt.Color;
import java.awt.Font;

/**
 * Centralizes the dark detective color palette and typography
 * so every screen maintains a consistent look and feel.
 */
public final class Theme {
    // Color Palette: Black, Dark Blue, and Gold
    public static final Color BG_BLACK = new Color(11, 13, 18);
    public static final Color BG_DARK_BLUE = new Color(18, 28, 48);
    public static final Color BG_CARD = new Color(24, 36, 61);
    public static final Color BG_CARD_HOVER = new Color(33, 50, 84);
    public static final Color BG_INSET = new Color(14, 20, 34);

    public static final Color GOLD = new Color(218, 175, 55);
    public static final Color GOLD_BRIGHT = new Color(242, 204, 92);
    public static final Color GOLD_DIM = new Color(138, 110, 42);

    public static final Color TEXT_PRIMARY = new Color(235, 239, 247);
    public static final Color TEXT_SECONDARY = new Color(166, 176, 198);
    public static final Color BORDER_BLUE = new Color(47, 70, 112);

    public static final Color SUCCESS_GREEN = new Color(76, 175, 118);
    public static final Color WARNING_AMBER = new Color(230, 162, 60);
    public static final Color DANGER_CRIMSON = new Color(214, 78, 88);
    public static final Color INFO_BLUE = new Color(88, 156, 224);

    // Typography
    public static final Font HERO_TITLE_FONT = new Font("Georgia", Font.BOLD, 42);
    public static final Font HEADER_FONT = new Font("Georgia", Font.BOLD, 24);
    public static final Font SUBTITLE_FONT = new Font("Georgia", Font.ITALIC, 15);
    public static final Font CARD_TITLE_FONT = new Font("SansSerif", Font.BOLD, 16);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BODY_BOLD_FONT = new Font("SansSerif", Font.BOLD, 14);
    public static final Font SMALL_FONT = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font SMALL_BOLD_FONT = new Font("SansSerif", Font.BOLD, 12);
    public static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 14);

    private Theme() {
        // Prevent instantiation of utility class
    }

    public static Color getDifficultyColor(String difficulty) {
        if ("Easy".equalsIgnoreCase(difficulty)) {
            return SUCCESS_GREEN;
        } else if ("Medium".equalsIgnoreCase(difficulty)) {
            return WARNING_AMBER;
        } else {
            return DANGER_CRIMSON;
        }
    }
}
