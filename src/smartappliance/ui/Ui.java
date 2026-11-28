package smartappliance.ui;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.IntConsumer;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.*;

/** Theme colours, fonts and small factory methods that give every screen the same modern look. */
public final class Ui {
    public static final Color BG = new Color(0xF1F5F9);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SIDEBAR = new Color(0x0F172A);
    public static final Color SIDEBAR_HOVER = new Color(0x1E293B);
    public static final Color PRIMARY = new Color(0x4F46E5);
    public static final Color PRIMARY_DARK = new Color(0x4338CA);
    public static final Color PRIMARY_SOFT = new Color(0xE0E7FF);
    public static final Color TEXT = new Color(0x0F172A);
    public static final Color MUTED = new Color(0x64748B);
    public static final Color BORDER = new Color(0xE2E8F0);
    public static final Color DANGER = new Color(0xDC2626);
    public static final Color SUCCESS = new Color(0x16A34A);
    public static final Color WARN = new Color(0xD97706);
    public static final String RUPEE = "\u20B9";

    private static final String FAMILY = pickFamily();

    private Ui() { }

    private static String pickFamily() {
        String[] wanted = {"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Ubuntu", "Noto Sans", "Roboto"};
        java.util.Set<String> have = new java.util.HashSet<>(java.util.Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String w : wanted) if (have.contains(w)) return w;
        return Font.SANS_SERIF;
    }

    public static Font font(int style, float size) { return new Font(FAMILY, style, 1).deriveFont(style, size); }
    public static Font body() { return font(Font.PLAIN, 13.5f); }

    /** Call once before creating any window. */
    public static void install() {
        UIManager.put("OptionPane.messageFont", body());
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 13f));
        UIManager.put("Label.font", body());
        UIManager.put("TextField.font", body());
        UIManager.put("ComboBox.font", body());
        UIManager.put("Table.font", body());
        UIManager.put("ToolTip.font", font(Font.PLAIN, 12f));
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("Panel.background", SURFACE);
        UIManager.put("Button.background", SURFACE);
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
    }

    // ------------------------------------------------------------------ labels
    public static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    public static JLabel muted(String text) { return label(text, Font.PLAIN, 12.5f, MUTED); }

    public static JPanel header(String title, String subtitle) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = label(title, Font.BOLD, 24f, TEXT);
        JLabel s = label(subtitle, Font.PLAIN, 13.5f, MUTED);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        return p;
    }

    // ------------------------------------------------------------------ cards
    public static class Card extends JPanel {
        private final Color fill;

        public Card() { this(SURFACE); }

        public Card(Color fill) {
            this.fill = fill;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static Card card(LayoutManager lm) {
        Card c = new Card();
        c.setLayout(lm);
        return c;
    }

    /** Big number with a caption, used on dashboards. */
    public static JComponent statCard(String caption, String value, Color accent) {
        Card c = new Card();
        c.setLayout(new BorderLayout(0, 4));
        JLabel v = label(value, Font.BOLD, 28f, accent);
        JLabel k = label(caption, Font.PLAIN, 12.5f, MUTED);
        c.add(v, BorderLayout.CENTER);
        c.add(k, BorderLayout.SOUTH);
        c.setPreferredSize(new Dimension(190, 92));
        return c;
    }

    // ------------------------------------------------------------------ buttons
    public enum Kind { PRIMARY, SECONDARY, DANGER, GHOST }

    public static class RoundButton extends JButton {
        private Kind kind;
        private boolean hover;

        void setKind(Kind k) {
            this.kind = k;
            setForeground(k == Kind.PRIMARY || k == Kind.DANGER ? Color.WHITE : TEXT);
            repaint();
        }

        RoundButton(String text, Kind kind) {
            super(text);
            this.kind = kind;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(font(Font.BOLD, 13f));
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
            setForeground(kind == Kind.PRIMARY || kind == Kind.DANGER ? Color.WHITE : TEXT);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean on = isEnabled();
            Color bg;
            switch (kind) {
                case PRIMARY -> bg = hover && on ? PRIMARY_DARK : PRIMARY;
                case DANGER -> bg = hover && on ? DANGER.darker() : DANGER;
                case SECONDARY -> bg = hover && on ? new Color(0xF1F5F9) : SURFACE;
                default -> bg = hover && on ? new Color(0xE2E8F0) : new Color(0, 0, 0, 0);
            }
            if (!on) bg = kind == Kind.PRIMARY || kind == Kind.DANGER ? new Color(0xCBD5E1) : new Color(0xF8FAFC);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            if (kind == Kind.SECONDARY) {
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JButton button(String text, Kind kind) { return new RoundButton(text, kind); }
    public static JButton primary(String text) { return button(text, Kind.PRIMARY); }
    public static JButton secondary(String text) { return button(text, Kind.SECONDARY); }
    public static JButton danger(String text) { return button(text, Kind.DANGER); }

    /** Row of toggle buttons that switches between named views. */
    public static JPanel segmented(String[] names, IntConsumer onChange) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        RoundButton[] btns = new RoundButton[names.length];
        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            btns[i] = new RoundButton(names[i], i == 0 ? Kind.PRIMARY : Kind.SECONDARY);
            btns[i].addActionListener(e -> {
                for (int j = 0; j < btns.length; j++) btns[j].setKind(j == idx ? Kind.PRIMARY : Kind.SECONDARY);
                onChange.accept(idx);
            });
            p.add(btns[i]);
        }
        return p;
    }

    // ------------------------------------------------------------------ inputs
    static class FieldBorder extends AbstractBorder {
        private final Component focusSource;
        private final Insets insets;

        FieldBorder(Component focusSource) { this(focusSource, new Insets(8, 11, 8, 11)); }

        FieldBorder(Component focusSource, Insets insets) { this.focusSource = focusSource; this.insets = insets; }

        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean focus = focusSource.hasFocus();
            g2.setColor(focus ? PRIMARY : new Color(0xCBD5E1));
            g2.setStroke(new BasicStroke(focus ? 1.8f : 1f));
            g2.drawRoundRect(x, y, w - 1, h - 1, 10, 10);
            g2.dispose();
        }

        @Override public Insets getBorderInsets(Component c) { return insets; }
    }

    private static void style(JComponent c, Component focusSource) {
        c.setFont(body());
        c.setBackground(Color.WHITE);
        c.setForeground(TEXT);
        c.setBorder(new FieldBorder(focusSource));
        focusSource.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { c.repaint(); }
            @Override public void focusLost(FocusEvent e) { c.repaint(); }
        });
    }

    public static JTextField field(int columns) {
        JTextField f = new JTextField(columns) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Object ph = getClientProperty("placeholder");
                if (ph != null && getText().isEmpty() && !hasFocus()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(0x94A3B8));
                    g2.setFont(getFont());
                    Insets in = getInsets();
                    g2.drawString(ph.toString(), in.left, in.top + g2.getFontMetrics().getAscent() + 1);
                    g2.dispose();
                }
            }
        };
        style(f, f);
        f.setCaretColor(PRIMARY);
        return f;
    }

    public static JTextField field(int columns, String placeholder) {
        JTextField f = field(columns);
        f.putClientProperty("placeholder", placeholder);
        return f;
    }

    public static JPasswordField password(int columns) {
        JPasswordField f = new JPasswordField(columns);
        style(f, f);
        f.setCaretColor(PRIMARY);
        return f;
    }

    public static JTextArea textArea(int rows) {
        JTextArea a = new JTextArea(rows, 20);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setFont(body());
        a.setForeground(TEXT);
        a.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        return a;
    }

    /** Scroll pane with the same rounded border as text fields. */
    public static JScrollPane areaScroll(JTextArea a) {
        JScrollPane sp = new JScrollPane(a);
        style(sp, a);
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUI(new ThinScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        return sp;
    }

    public static <T> JComboBox<T> combo(T[] items) {
        JComboBox<T> c = new JComboBox<>(items);
        styleCombo(c);
        return c;
    }

    public static <T> JComboBox<T> combo(java.util.List<T> items) {
        JComboBox<T> c = new JComboBox<>();
        for (T t : items) c.addItem(t);
        styleCombo(c);
        return c;
    }

    private static void styleCombo(JComboBox<?> c) {
        c.setUI(new FlatComboUI());
        style(c, c);
        c.setBorder(new FieldBorder(c, new Insets(4, 4, 4, 2)));
        c.setOpaque(true);
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foc) {
                JLabel r = (JLabel) super.getListCellRendererComponent(l, v, i, sel, false);
                r.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                r.setBackground(sel ? PRIMARY_SOFT : Color.WHITE);
                r.setForeground(TEXT);
                r.setFont(body());
                return r;
            }
        });
    }

    static class FlatComboUI extends BasicComboBoxUI {
        @Override protected JButton createArrowButton() {
            JButton b = new JButton("\u25BE");
            b.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 8));
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setForeground(MUTED);
            return b;
        }

        @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(Color.WHITE);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    // ------------------------------------------------------------------ form layout
    /** Label-above-field grid. */
    public static class Form extends JPanel {
        private final int cols;
        private int cell = 0;
        private int row = 0;

        public Form(int cols) {
            this.cols = cols;
            setOpaque(false);
            setLayout(new GridBagLayout());
        }

        public Form add(String label, JComponent comp) { return place(label, comp, 1); }
        public Form addWide(String label, JComponent comp) { return place(label, comp, cols); }

        private Form place(String label, JComponent comp, int span) {
            if (cell % cols != 0 && cell % cols + span > cols) { cell += cols - cell % cols; }
            if (cell % cols == 0) row = cell / cols;
            int col = cell % cols;
            GridBagConstraints g = new GridBagConstraints();
            g.gridx = col;
            g.gridy = row * 2;
            g.gridwidth = span;
            g.weightx = span / (double) cols;
            g.fill = GridBagConstraints.HORIZONTAL;
            g.anchor = GridBagConstraints.WEST;
            g.insets = new Insets(row == 0 ? 0 : 10, 0, 4, col + span < cols ? 14 : 0);
            comp.setPreferredSize(new Dimension(80, comp.getPreferredSize().height));
            JLabel l = label(label, Font.BOLD, 12f, new Color(0x334155));
            super.add(l, g);
            GridBagConstraints g2 = (GridBagConstraints) g.clone();
            g2.gridy = row * 2 + 1;
            g2.insets = new Insets(0, 0, 0, col + span < cols ? 14 : 0);
            super.add(comp, g2);
            cell += span;
            return this;
        }
    }

    // ------------------------------------------------------------------ tables
    public static JTable table(TableModel model) {
        JTable t = new JTable(model) {
            @Override public String getToolTipText(java.awt.event.MouseEvent e) {
                int r = rowAtPoint(e.getPoint());
                int c = columnAtPoint(e.getPoint());
                if (r < 0 || c < 0) return null;
                Object v = getValueAt(r, c);
                return v == null || String.valueOf(v).length() < 18 ? null : "<html><body style='width:280px'>" + String.valueOf(v).replace("<", "&lt;") + "</body></html>";
            }

            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(MUTED);
                    g2.setFont(body());
                    String msg = "No records to show";
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, 50);
                    g2.dispose();
                }
            }
        };
        t.setRowHeight(36);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(0xF1F5F9));
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(PRIMARY_SOFT);
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setFont(body());
        t.setAutoCreateRowSorter(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(100, 38));
        t.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        t.setDefaultRenderer(Object.class, new CellRenderer());
        t.setDefaultRenderer(Number.class, new CellRenderer());
        t.setDefaultRenderer(String.class, new CellRenderer());
        return t;
    }

    static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, r, c);
            l.setFont(font(Font.BOLD, 12f));
            l.setForeground(MUTED);
            l.setBackground(new Color(0xF8FAFC));
            l.setOpaque(true);
            l.setHorizontalAlignment(SwingConstants.LEFT);
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER), BorderFactory.createEmptyBorder(0, 12, 0, 8)));
            return l;
        }
    }

    static class CellRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, false, r, c);
            l.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
            l.setHorizontalAlignment(SwingConstants.LEFT);
            l.setFont(body());
            l.setForeground(TEXT);
            if (!sel) l.setBackground(r % 2 == 0 ? Color.WHITE : new Color(0xFAFBFD));
            String col = t.getColumnName(c);
            if (v != null && (col.equals("Status") || col.equals("Availability"))) {
                l.setFont(font(Font.BOLD, 12.5f));
                l.setForeground(statusColor(String.valueOf(v)));
            }
            return l;
        }
    }

    public static Color statusColor(String s) {
        String x = s.toLowerCase();
        if (x.startsWith("cancel") || x.startsWith("reject") || x.startsWith("expired") || x.startsWith("out of")
                || x.startsWith("removed") || x.startsWith("deactiv") || x.startsWith("inactive")) return DANGER;
        if (x.startsWith("deliver") || x.startsWith("complet") || x.startsWith("resolv") || x.startsWith("active")
                || x.startsWith("in stock") || x.startsWith("available") || x.startsWith("sold")) return SUCCESS;
        if (x.startsWith("not appl")) return MUTED;
        return WARN;
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUI(new ThinScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new ThinScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(9, 0));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 9));
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }

    static class ThinScrollBarUI extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            thumbColor = new Color(0xCBD5E1);
            trackColor = Color.WHITE;
        }

        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }

        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }

        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 8, 8);
            g2.dispose();
        }

        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }

    // ------------------------------------------------------------------ dialogs
    @FunctionalInterface
    public interface Action { void run() throws Exception; }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "NEXORA", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warn(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Please confirm", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Runs an action; validation problems become friendly warnings and database problems readable errors. */
    public static void guard(Component parent, Action a) {
        Window w = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        Cursor old = w == null ? null : w.getCursor();
        try {
            if (w != null) w.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            a.run();
        } catch (IllegalArgumentException e) {
            warn(parent, e.getMessage());
        } catch (smartappliance.db.DbException e) {
            if (e.isForeignKey()) {
                warn(parent, "This record is linked to other records and cannot be changed that way.");
            } else {
                JOptionPane.showMessageDialog(parent, "The database reported a problem:\n" + e.getMessage(),
                        "Database error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, "Something went wrong:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            if (w != null) w.setCursor(old);
        }
    }

    public static JPanel row(Component... comps) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        for (int i = 0; i < comps.length; i++) {
            if (i > 0) p.add(Box.createHorizontalStrut(8));
            p.add(comps[i]);
        }
        return p;
    }

    public static Border pad(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    /** Small generated application icon (indigo rounded square with a lightning bolt). */
    public static Image appIcon() {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(64, 64, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, new Color(0x6366F1), 64, 64, new Color(0x4338CA)));
        g.fillRoundRect(2, 2, 60, 60, 18, 18);
        g.setColor(Color.WHITE);
        g.fillPolygon(new int[]{36, 18, 31, 27, 46, 33, 38}, new int[]{8, 35, 35, 56, 28, 28, 8}, 7);
        g.dispose();
        return img;
    }

    /** Thin footer shown at the bottom of every window. */
    public static JComponent footerBar() {
        JLabel l = new JLabel("NEXORA  |  Electrical Appliance Management System", SwingConstants.CENTER);
        l.setFont(font(Font.PLAIN, 12f));
        l.setForeground(MUTED);
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER), BorderFactory.createEmptyBorder(7, 0, 7, 0)));
        p.add(l, BorderLayout.CENTER);
        return p;
    }
}
