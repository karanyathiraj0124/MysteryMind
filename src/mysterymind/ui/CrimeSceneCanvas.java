package mysterymind.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.Timer;
import mysterymind.Theme;
import mysterymind.model.Case;
import mysterymind.model.CrimeSceneObject;

/**
 * Custom Graphics2D interactive crime scene illustration panel.
 * Renders a moody noir detective environment tailored to the active case theme
 * and draws 6 clickable forensic objects with hover highlights and pulsing cues.
 */
public class CrimeSceneCanvas extends JPanel {
    private Case currentCase;
    private CrimeSceneObject hoveredObject;
    private Consumer<CrimeSceneObject> onObjectClick;
    private float pulsePhase = 0f;
    private Timer pulseTimer;

    public CrimeSceneCanvas(Consumer<CrimeSceneObject> onObjectClick) {
        this.onObjectClick = onObjectClick;
        setBackground(Theme.BG_INSET);
        setOpaque(true);

        pulseTimer = new Timer(60, e -> {
            pulsePhase += 0.14f;
            if (pulsePhase > Math.PI * 2) {
                pulsePhase -= (float) (Math.PI * 2);
            }
            if (isShowing()) {
                repaint();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                CrimeSceneObject hit = findObjectAt(e.getX(), e.getY());
                if (hit != hoveredObject) {
                    hoveredObject = hit;
                    setCursor(Cursor.getPredefinedCursor(
                            hit != null ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repaint();
                }
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                CrimeSceneObject hit = findObjectAt(e.getX(), e.getY());
                if (hit != null && onObjectClick != null) {
                    onObjectClick.accept(hit);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hoveredObject != null) {
                    hoveredObject = null;
                    setCursor(Cursor.getDefaultCursor());
                    repaint();
                }
            }
        });
    }

    public void setCase(Case currentCase) {
        this.currentCase = currentCase;
        this.hoveredObject = null;
        if (currentCase != null && !pulseTimer.isRunning()) {
            pulseTimer.start();
        }
        repaint();
    }

    public void stopAnimation() {
        if (pulseTimer.isRunning()) {
            pulseTimer.stop();
        }
    }

    private Rectangle getScaledBounds(CrimeSceneObject obj) {
        int w = Math.max(1, getWidth());
        int h = Math.max(1, getHeight());
        int x = Math.round(obj.getRelX() * w / 1000f);
        int y = Math.round(obj.getRelY() * h / 1000f);
        int bw = Math.max(44, Math.round(obj.getRelWidth() * w / 1000f));
        int bh = Math.max(36, Math.round(obj.getRelHeight() * h / 1000f));
        return new Rectangle(x, y, bw, bh);
    }

    private CrimeSceneObject findObjectAt(int mx, int my) {
        if (currentCase == null) {
            return null;
        }
        ArrayList<CrimeSceneObject> objects = currentCase.getCrimeSceneObjects();
        for (int i = objects.size() - 1; i >= 0; i--) {
            CrimeSceneObject obj = objects.get(i);
            Rectangle r = getScaledBounds(obj);
            r.grow(6, 6);
            if (r.contains(mx, my)) {
                return obj;
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        drawRoomBackdrop(g2, w, h);

        if (currentCase != null) {
            drawThemeProps(g2, w, h, currentCase.getSceneTheme());
            drawCrimeSceneTape(g2, w, h);
            for (CrimeSceneObject obj : currentCase.getCrimeSceneObjects()) {
                drawInteractiveObject(g2, obj, obj == hoveredObject);
            }
            if (hoveredObject != null) {
                drawHoverTooltip(g2, hoveredObject);
            }
        }

        g2.dispose();
    }

    private void drawRoomBackdrop(Graphics2D g2, int w, int h) {
        int horizonY = (int) (h * 0.56);

        // Upper wall gradient
        GradientPaint wallGrad = new GradientPaint(
                0, 0, new Color(10, 14, 24),
                0, horizonY, new Color(20, 32, 56)
        );
        g2.setPaint(wallGrad);
        g2.fillRect(0, 0, w, horizonY);

        // Wainscoting panels on wall
        g2.setColor(new Color(14, 22, 40));
        g2.fillRect(0, horizonY - 58, w, 58);
        g2.setColor(new Color(38, 56, 92));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(0, horizonY - 58, w, horizonY - 58);

        // Floor perspective gradient
        GradientPaint floorGrad = new GradientPaint(
                0, horizonY, new Color(18, 22, 34),
                0, h, new Color(9, 11, 17)
        );
        g2.setPaint(floorGrad);
        g2.fillRect(0, horizonY, w, h - horizonY);

        // Floorboard perspective lines
        g2.setColor(new Color(28, 37, 58));
        g2.setStroke(new BasicStroke(1f));
        for (int i = -6; i <= 6; i++) {
            int topX = w / 2 + i * (w / 14);
            int botX = w / 2 + i * (w / 7);
            g2.drawLine(topX, horizonY, botX, h);
        }

        // Moonlight window on the left
        int winX = (int) (w * 0.08);
        int winY = (int) (h * 0.09);
        int winW = (int) (w * 0.16);
        int winH = (int) (h * 0.36);

        GradientPaint nightSky = new GradientPaint(
                winX, winY, new Color(18, 32, 62),
                winX, winY + winH, new Color(34, 58, 98)
        );
        g2.setPaint(nightSky);
        g2.fillRoundRect(winX, winY, winW, winH, 16, 16);

        // Moon
        g2.setColor(new Color(235, 222, 175, 210));
        g2.fillOval(winX + winW - 42, winY + 18, 24, 24);

        // Window panes
        g2.setColor(new Color(12, 16, 26));
        g2.setStroke(new BasicStroke(4f));
        g2.drawRoundRect(winX, winY, winW, winH, 16, 16);
        g2.drawLine(winX + winW / 2, winY, winX + winW / 2, winY + winH);
        g2.drawLine(winX, winY + winH / 2, winX + winW, winY + winH / 2);

        // Translucent moonlight beam across floor
        Polygon beam = new Polygon();
        beam.addPoint(winX, winY + winH);
        beam.addPoint(winX + winW, winY + winH);
        beam.addPoint(winX + winW + (int) (w * 0.14), h);
        beam.addPoint(winX - (int) (w * 0.03), h);
        g2.setColor(new Color(95, 136, 204, 24));
        g2.fillPolygon(beam);

        // Persian rug / central floor zone
        int rugX = (int) (w * 0.25);
        int rugY = (int) (h * 0.62);
        int rugW = (int) (w * 0.50);
        int rugH = (int) (h * 0.27);
        g2.setColor(new Color(38, 22, 34));
        g2.fillRoundRect(rugX, rugY, rugW, rugH, 12, 12);
        g2.setColor(new Color(138, 110, 42, 140));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(rugX + 8, rugY + 8, rugW - 16, rugH - 16, 8, 8);

        // Central Desk & Side Table
        int deskX = (int) (w * 0.23);
        int deskY = (int) (h * 0.42);
        int deskW = (int) (w * 0.36);
        int deskH = (int) (h * 0.16);
        g2.setColor(new Color(44, 30, 24));
        g2.fillRoundRect(deskX, deskY, deskW, deskH, 8, 8);
        g2.setColor(new Color(92, 66, 44));
        g2.fillRect(deskX, deskY, deskW, 12);
        g2.setColor(new Color(115, 86, 52));
        g2.drawRoundRect(deskX, deskY, deskW, deskH, 8, 8);

        // Warm golden desk lamp pool of light
        int lampX = deskX + (int) (deskW * 0.72);
        int lampY = deskY - 26;
        RadialGradientPaint lampGlow = new RadialGradientPaint(
                new Point2D.Float(lampX, lampY + 26),
                Math.max(80f, w * 0.19f),
                new float[]{0f, 1f},
                new Color[]{new Color(242, 204, 92, 65), new Color(242, 204, 92, 0)}
        );
        g2.setPaint(lampGlow);
        g2.fillOval(lampX - 150, lampY - 80, 300, 240);

        // Desk lamp silhouette
        g2.setColor(Theme.GOLD_DIM);
        g2.setStroke(new BasicStroke(3f));
        g2.drawLine(lampX, lampY + 28, lampX, lampY + 6);
        g2.setColor(Theme.GOLD);
        Polygon shade = new Polygon();
        shade.addPoint(lampX - 16, lampY + 8);
        shade.addPoint(lampX + 16, lampY + 8);
        shade.addPoint(lampX + 10, lampY - 6);
        shade.addPoint(lampX - 10, lampY - 6);
        g2.fillPolygon(shade);

        // Armchair / Side Cabinet on right
        int chairX = (int) (w * 0.65);
        int chairY = (int) (h * 0.40);
        int chairW = (int) (w * 0.22);
        int chairH = (int) (h * 0.19);
        g2.setColor(new Color(28, 38, 62));
        g2.fillRoundRect(chairX, chairY, chairW, chairH, 12, 12);
        g2.setColor(Theme.BORDER_BLUE);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawRoundRect(chairX, chairY, chairW, chairH, 12, 12);
    }

    private void drawThemeProps(Graphics2D g2, int w, int h, String sceneTheme) {
        if ("TECH_LAB".equals(sceneTheme)) {
            // Glowing Server Rack silhouette in back
            int rx = (int) (w * 0.66);
            int ry = (int) (h * 0.10);
            int rw = (int) (w * 0.21);
            int rh = (int) (h * 0.28);
            g2.setColor(new Color(14, 20, 34));
            g2.fillRect(rx, ry, rw, rh);
            g2.setColor(Theme.BORDER_BLUE);
            g2.drawRect(rx, ry, rw, rh);
            for (int row = 0; row < 6; row++) {
                int ly = ry + 12 + row * (rh / 7);
                g2.setColor(row % 2 == 0 ? Theme.INFO_BLUE : Theme.SUCCESS_GREEN);
                g2.fillOval(rx + 14, ly, 6, 6);
                g2.setColor(new Color(40, 62, 102));
                g2.fillRect(rx + 28, ly + 1, rw - 42, 4);
            }
        } else if ("OPERA_BACKSTAGE".equals(sceneTheme)) {
            // Velvet stage curtain + vanity mirror
            int cx = (int) (w * 0.68);
            int cy = (int) (h * 0.08);
            int cw = (int) (w * 0.22);
            int ch = (int) (h * 0.30);
            g2.setColor(new Color(88, 22, 34, 190));
            g2.fillRoundRect(cx, cy, cw, ch, 10, 10);
            g2.setColor(Theme.GOLD_DIM);
            g2.drawRoundRect(cx, cy, cw, ch, 10, 10);

            int mx = (int) (w * 0.36);
            int my = (int) (h * 0.11);
            g2.setColor(new Color(28, 42, 70));
            g2.fillOval(mx, my, 82, 100);
            g2.setColor(Theme.GOLD);
            g2.drawOval(mx, my, 82, 100);
        } else if ("TRAIN_CABIN".equals(sceneTheme)) {
            // Overhead luggage rack & compartment door outline
            int dx = (int) (w * 0.68);
            int dy = (int) (h * 0.10);
            int dw = (int) (w * 0.18);
            int dh = (int) (h * 0.32);
            g2.setColor(new Color(28, 22, 20));
            g2.fillRect(dx, dy, dw, dh);
            g2.setColor(Theme.GOLD_DIM);
            g2.drawRect(dx, dy, dw, dh);
            g2.fillOval(dx + 12, dy + dh / 2, 8, 8);
        } else {
            // MANOR_STUDY: Wall Safe behind painting frame
            int sx = (int) (w * 0.68);
            int sy = (int) (h * 0.12);
            int sw = (int) (w * 0.16);
            int sh = (int) (h * 0.22);
            g2.setColor(new Color(22, 28, 42));
            g2.fillRoundRect(sx, sy, sw, sh, 6, 6);
            g2.setColor(Theme.GOLD_DIM);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(sx, sy, sw, sh, 6, 6);
            g2.fillOval(sx + sw - 26, sy + sh / 2 - 8, 16, 16);
        }
    }

    private void drawCrimeSceneTape(Graphics2D g2, int w, int h) {
        AffineTransform old = g2.getTransform();
        g2.rotate(-0.18, w - 120, 40);
        g2.setColor(new Color(218, 175, 55, 190));
        g2.fillRect(w - 220, 26, 250, 20);
        g2.setColor(Theme.BG_BLACK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.drawString("CRIME SCENE  //  DO NOT CROSS", w - 205, 40);
        g2.setTransform(old);
    }

    private void drawInteractiveObject(Graphics2D g2, CrimeSceneObject obj, boolean hovered) {
        Rectangle r = getScaledBounds(obj);
        int cx = r.x + r.width / 2;
        int cy = r.y + r.height / 2;

        // Subtle pulse ring for uninspected objects, bright glow on hover
        if (!obj.isInspected() || hovered) {
            float alpha = hovered ? 0.78f : (0.25f + 0.22f * (float) Math.sin(pulsePhase));
            int pad = hovered ? 7 : 4;
            g2.setColor(new Color(
                    Theme.GOLD_BRIGHT.getRed(),
                    Theme.GOLD_BRIGHT.getGreen(),
                    Theme.GOLD_BRIGHT.getBlue(),
                    Math.min(255, Math.max(25, (int) (alpha * 255)))
            ));
            g2.setStroke(new BasicStroke(hovered ? 2.5f : 1.5f));
            g2.drawRoundRect(r.x - pad, r.y - pad, r.width + pad * 2, r.height + pad * 2, 12, 12);
        }

        // Subtle dark backing pad so each item stands out cleanly
        g2.setColor(new Color(10, 14, 24, 155));
        g2.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);

        switch (obj.getObjectType()) {
            case LETTER:
                drawLetterIcon(g2, r);
                break;
            case GLASS:
                drawGlassIcon(g2, r);
                break;
            case PHOTO:
                drawPhotoIcon(g2, r);
                break;
            case FOOTPRINTS:
                drawFootprintsIcon(g2, r);
                break;
            case KEY:
                drawKeyIcon(g2, r);
                break;
            case WATCH:
                drawWatchIcon(g2, r);
                break;
            default:
                break;
        }

        // Inspected check badge
        if (obj.isInspected()) {
            int bx = r.x + r.width - 14;
            int by = r.y - 4;
            g2.setColor(obj.isHiddenClueClaimed() ? Theme.GOLD : Theme.SUCCESS_GREEN);
            g2.fillOval(bx, by, 16, 16);
            g2.setColor(Theme.BG_BLACK);
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(bx + 4, by + 8, bx + 7, by + 11);
            g2.drawLine(bx + 7, by + 11, bx + 12, by + 5);
        }

        // Small number/label marker underneath
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        String tag = obj.getName();
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(tag);
        int tx = cx - tw / 2;
        int ty = r.y + r.height + 13;
        g2.setColor(new Color(11, 13, 18, 200));
        g2.fillRoundRect(tx - 5, ty - 10, tw + 10, 13, 6, 6);
        g2.setColor(hovered ? Theme.GOLD_BRIGHT : Theme.TEXT_SECONDARY);
        g2.drawString(tag, tx, ty);
    }

    private void drawLetterIcon(Graphics2D g2, Rectangle r) {
        int x = r.x + 10;
        int y = r.y + 8;
        int w = r.width - 20;
        int h = r.height - 16;
        g2.setColor(new Color(236, 224, 198));
        g2.fillRoundRect(x, y, w, h, 4, 4);
        g2.setColor(new Color(140, 120, 92));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(x, y, x + w / 2, y + h / 2);
        g2.drawLine(x + w, y, x + w / 2, y + h / 2);
        // Crimson stain + wax seal
        g2.setColor(new Color(176, 36, 46, 215));
        g2.fillOval(x + w - 18, y + h - 14, 11, 9);
        g2.fillOval(x + w / 2 - 5, y + h / 2 - 4, 10, 10);
    }

    private void drawGlassIcon(Graphics2D g2, Rectangle r) {
        int cx = r.x + r.width / 2;
        int cy = r.y + r.height / 2;
        g2.setColor(new Color(165, 215, 245, 210));
        Polygon p1 = new Polygon(new int[]{cx - 22, cx - 6, cx - 14}, new int[]{cy + 8, cy - 10, cy + 12}, 3);
        Polygon p2 = new Polygon(new int[]{cx - 2, cx + 16, cx + 6}, new int[]{cy - 12, cy + 2, cy + 12}, 3);
        Polygon p3 = new Polygon(new int[]{cx + 12, cx + 26, cx + 16}, new int[]{cy + 10, cy - 6, cy + 14}, 3);
        g2.fillPolygon(p1);
        g2.fillPolygon(p2);
        g2.fillPolygon(p3);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawPolygon(p1);
        g2.drawPolygon(p2);
    }

    private void drawPhotoIcon(Graphics2D g2, Rectangle r) {
        AffineTransform old = g2.getTransform();
        int cx = r.x + r.width / 2;
        int cy = r.y + r.height / 2;
        g2.rotate(-0.14, cx, cy);
        int pw = r.width - 24;
        int ph = r.height - 12;
        g2.setColor(new Color(235, 235, 232));
        g2.fillRect(cx - pw / 2, cy - ph / 2, pw, ph);
        g2.setColor(new Color(42, 48, 66));
        g2.fillRect(cx - pw / 2 + 4, cy - ph / 2 + 4, pw - 8, ph - 12);
        g2.setColor(Theme.GOLD_DIM);
        g2.fillOval(cx - 5, cy - ph / 2 + 7, 10, 10);
        g2.fillRect(cx - 8, cy - ph / 2 + 17, 16, 10);
        g2.setTransform(old);
    }

    private void drawFootprintsIcon(Graphics2D g2, Rectangle r) {
        g2.setColor(new Color(156, 98, 68, 225));
        int x1 = r.x + 16;
        int y1 = r.y + 12;
        g2.fillOval(x1, y1, 18, 12);
        g2.fillOval(x1 + 18, y1 + 2, 10, 10);

        int x2 = r.x + r.width / 2 + 2;
        int y2 = r.y + r.height - 22;
        g2.fillOval(x2, y2, 18, 12);
        g2.fillOval(x2 + 18, y2 + 2, 10, 10);
    }

    private void drawKeyIcon(Graphics2D g2, Rectangle r) {
        int cy = r.y + r.height / 2;
        int x = r.x + 14;
        g2.setColor(Theme.GOLD_BRIGHT);
        g2.setStroke(new BasicStroke(3f));
        g2.drawOval(x, cy - 7, 14, 14);
        g2.drawLine(x + 14, cy, r.x + r.width - 14, cy);
        g2.drawLine(r.x + r.width - 22, cy, r.x + r.width - 22, cy + 7);
        g2.drawLine(r.x + r.width - 15, cy, r.x + r.width - 15, cy + 7);
    }

    private void drawWatchIcon(Graphics2D g2, Rectangle r) {
        int cx = r.x + r.width / 2;
        int cy = r.y + r.height / 2;
        g2.setColor(new Color(88, 58, 38));
        g2.fillRect(cx - 5, r.y + 5, 10, r.height - 10);
        g2.setColor(Theme.GOLD);
        g2.fillOval(cx - 11, cy - 11, 22, 22);
        g2.setColor(Theme.BG_INSET);
        g2.fillOval(cx - 8, cy - 8, 16, 16);
        g2.setColor(Theme.GOLD_BRIGHT);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(cx, cy, cx, cy - 5);
        g2.drawLine(cx, cy, cx + 4, cy + 2);
    }

    private void drawHoverTooltip(Graphics2D g2, CrimeSceneObject obj) {
        Rectangle r = getScaledBounds(obj);
        String msg = "Click to inspect: " + obj.getName();
        g2.setFont(Theme.SMALL_BOLD_FONT);
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(msg);
        int tx = Math.max(10, Math.min(getWidth() - tw - 22, r.x + r.width / 2 - tw / 2));
        int ty = Math.max(24, r.y - 12);

        g2.setColor(Theme.BG_DARK_BLUE);
        g2.fillRoundRect(tx - 8, ty - 15, tw + 16, 20, 8, 8);
        g2.setColor(Theme.GOLD);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(tx - 8, ty - 15, tw + 16, 20, 8, 8);
        g2.setColor(Theme.GOLD_BRIGHT);
        g2.drawString(msg, tx, ty);
    }
}
