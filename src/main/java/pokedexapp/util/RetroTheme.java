package pokedexapp.util;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;

public class RetroTheme {

    public static final Color BG_DARK = new Color(80, 120, 180);
    public static final Color BG_PANEL = new Color(45, 78, 128);
    public static final Color FG_TEXT = new Color(20, 20, 24);
    public static final Color ACCENT_RED = new Color(255, 92, 92);
    public static final Color ACCENT_BLUE = new Color(92, 200, 255);
    public static final Color FIELD_BG = new Color(250, 252, 255);
    public static final Color FIELD_FG = new Color(20, 20, 24);
    public static final Color TABLE_BG = new Color(245, 247, 252);
    public static final Color TABLE_SEL = new Color(92, 200, 255);
    private static Font baseFont;
    private static final float UI_FONT_SIZE = 10f;

    static {
        try {
            Font f = Font.createFont(Font.TRUETYPE_FONT,
                    new File("assets/fonts/Pokemon_Classic.ttf"));
            baseFont = f;
        } catch (Exception ignored) {
            baseFont = new Font("Consolas", Font.PLAIN, 12);
        }
    }

    public static Font getFont(float size) {
        if (baseFont == null) {
            baseFont = new Font("Consolas", Font.PLAIN, 12);
        }
        return baseFont.deriveFont(size);
    }

    public static void applyToFrame(JFrame frame) {
        frame.getContentPane().setBackground(BG_DARK);
        frame.getRootPane().setBorder(BorderFactory.createLineBorder(ACCENT_RED, 2));

        applyRecursive(frame.getContentPane());

        frame.revalidate();
        frame.repaint();
    }

    private static void applyRecursive(Container c) {
        for (Component comp : c.getComponents()) {

            comp.setFont(getFont(UI_FONT_SIZE));

            if (comp instanceof JPanel p) {
                p.setBackground(BG_PANEL);
                p.setOpaque(true);
            }

            if (comp instanceof JLabel l) {
                l.setForeground(FG_TEXT);
            }

            if (comp instanceof JMenu m) {
                m.setForeground(FG_TEXT);
                m.setFont(getFont(UI_FONT_SIZE));
            }
            if (comp instanceof JMenuItem mi) {
                mi.setForeground(FG_TEXT);
                mi.setFont(getFont(UI_FONT_SIZE));
            }

            if (comp instanceof JTextField tf) {
                styleTextField(tf);
            }
            if (comp instanceof JPasswordField pf) {
                stylePasswordField(pf);
            }

            if (comp instanceof JButton b) {
                stylePrimaryButton(b);
            }
            if (comp instanceof JToggleButton tb) {
                styleToggle(tb);
            }

            if (comp instanceof JTable t) {
                styleTable(t);
            }

            if (comp instanceof JScrollPane sp) {
                styleScrollPane(sp);
            }

            if (comp instanceof Container child) {
                applyRecursive(child);
            }
        }
    }

    public static void styleTextField(JTextField tf) {
        tf.setBackground(FIELD_BG);
        tf.setForeground(FIELD_FG);
        tf.setCaretColor(FIELD_FG);
        tf.setBorder(BorderFactory.createLineBorder(ACCENT_BLUE, 2));
        tf.setFont(getFont(UI_FONT_SIZE));
    }

    public static void stylePasswordField(JPasswordField pf) {
        pf.setBackground(FIELD_BG);
        pf.setForeground(FIELD_FG);
        pf.setCaretColor(FIELD_FG);
        pf.setBorder(BorderFactory.createLineBorder(ACCENT_BLUE, 2));
        pf.setFont(getFont(UI_FONT_SIZE));
    }

    public static void stylePrimaryButton(AbstractButton btn) {
        btn.setBackground(ACCENT_BLUE);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_RED, 2),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
    }

    public static void styleDeleteButton(AbstractButton btn) {
        btn.setBackground(ACCENT_RED);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 2),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
    }

    public static void styleToggle(JToggleButton tb) {
        tb.setFocusPainted(false);
        tb.setOpaque(true);
        tb.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_RED, 2),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
    }

    public static void styleTable(JTable t) {
        t.setBackground(TABLE_BG);
        t.setForeground(FG_TEXT);
        t.setSelectionBackground(TABLE_SEL);
        t.setSelectionForeground(Color.BLACK);
        t.setGridColor(new Color(200, 205, 215));
        t.setRowHeight(40);

        t.setFont(getFont(UI_FONT_SIZE));

        JTableHeader h = t.getTableHeader();
        if (h != null) {
            h.setBackground(BG_PANEL);
            h.setForeground(FG_TEXT);
            h.setFont(getFont(UI_FONT_SIZE));
            h.setReorderingAllowed(false);
        }
    }

    public static void styleScrollPane(JScrollPane sp) {
        sp.getViewport().setBackground(BG_PANEL);
        sp.setBorder(BorderFactory.createLineBorder(ACCENT_RED, 2));
    }

    public static void pad(JComponent c, int top, int left, int bottom, int right) {
        c.setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
    }
}
