package smartappliance.ui;

import smartappliance.db.User;
import smartappliance.ui.pages.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/** Main window: dark sidebar (menu depends on the user's role) and a content area. */
public class MainFrame extends JFrame implements Navigator {
    private final User user;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final Map<String, NavButton> buttons = new LinkedHashMap<>();

    public MainFrame(User user) {
        super("NEXORA - Electrical Appliance Management System");
        this.user = user;
        setIconImage(Ui.appIcon());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1300, 800);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        content.setBackground(Ui.BG);
        add(sidebar(), BorderLayout.WEST);
        JPanel centre = new JPanel(new BorderLayout());
        centre.add(content, BorderLayout.CENTER);
        centre.add(Ui.footerBar(), BorderLayout.SOUTH);
        add(centre, BorderLayout.CENTER);
        go(user.isAdmin() ? "a_dashboard" : "dashboard");
    }

    private String[][] menu() {
        if (user.isAdmin()) {
            return new String[][]{
                {"a_dashboard", "Dashboard"}, {"a_products", "Products"}, {"a_customers", "Customers"},
                {"a_orders", "Orders"}, {"a_listings", "Second-hand listings"}, {"a_repairs", "Repair requests"},
                {"a_complaints", "Complaints"}, {"a_centres", "Service centres"}, {"a_feedback", "Feedback"},
                {"a_reports", "Reports"}};
        }
        return new String[][]{
            {"dashboard", "Home"}, {"shop", "Shop appliances"}, {"orders", "My orders"}, {"warranty", "Warranty"},
            {"secondhand", "Second-hand market"}, {"repair", "Book a repair"}, {"history", "Repair history"},
            {"complaints", "Complaints"}, {"centres", "Service centres"}, {"feedback", "Feedback"}};
    }

    private JComponent sidebar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Ui.SIDEBAR);
        p.setPreferredSize(new Dimension(250, 100));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(Ui.pad(22, 20, 14, 20));
        JLabel brand = Ui.label("NEXORA", Font.BOLD, 21f, Color.WHITE);
        brand.setIcon(new ImageIcon(Ui.appIcon().getScaledInstance(30, 30, Image.SCALE_SMOOTH)));
        brand.setIconTextGap(10);
        top.add(brand);
        top.add(Box.createVerticalStrut(4));
        top.add(Ui.label(user.isAdmin() ? "Administrator console" : "Customer portal", Font.PLAIN, 12f, new Color(0x94A3B8)));
        p.add(top, BorderLayout.NORTH);

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(Ui.pad(4, 12, 4, 12));
        for (String[] m : menu()) {
            NavButton b = new NavButton(m[1]);
            b.addActionListener(e -> go(m[0]));
            buttons.put(m[0], b);
            nav.add(b);
            nav.add(Box.createVerticalStrut(2));
        }
        p.add(nav, BorderLayout.CENTER);

        JPanel foot = new JPanel();
        foot.setOpaque(false);
        foot.setLayout(new BoxLayout(foot, BoxLayout.Y_AXIS));
        foot.setBorder(Ui.pad(10, 20, 18, 20));
        JLabel who = Ui.label(user.name(), Font.BOLD, 13.5f, Color.WHITE);
        JLabel mail = Ui.label(user.email(), Font.PLAIN, 11.5f, new Color(0x94A3B8));
        foot.add(who);
        foot.add(mail);
        foot.add(Box.createVerticalStrut(10));
        JButton pw = Ui.button("Change password", Ui.Kind.GHOST);
        pw.setForeground(new Color(0xCBD5E1));
        pw.addActionListener(e -> ChangePasswordDialog.show(this, user));
        JButton out = Ui.button("Sign out", Ui.Kind.GHOST);
        out.setForeground(new Color(0xFCA5A5));
        out.addActionListener(e -> {
            if (Ui.confirm(this, "Sign out of your account?")) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
        pw.setAlignmentX(Component.LEFT_ALIGNMENT);
        out.setAlignmentX(Component.LEFT_ALIGNMENT);
        pw.setBorder(Ui.pad(6, 0, 6, 0));
        out.setBorder(Ui.pad(6, 0, 6, 0));
        pw.setHorizontalAlignment(SwingConstants.LEFT);
        out.setHorizontalAlignment(SwingConstants.LEFT);
        foot.add(pw);
        foot.add(out);
        who.setAlignmentX(Component.LEFT_ALIGNMENT);
        mail.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(foot, BorderLayout.SOUTH);
        return p;
    }

    @Override public void go(String key) {
        Page page = pages.get(key);
        if (page == null) {
            try {
                page = create(key);
            } catch (RuntimeException e) {
                Ui.warn(this, "This page is not available: " + e.getMessage());
                return;
            }
            pages.put(key, page);
            content.add(page, key);
        }
        cards.show(content, key);
        buttons.forEach((k, b) -> b.setSelectedItem(k.equals(key)));
        page.refresh();
    }

    private Page create(String key) {
        return switch (key) {
            case "dashboard" -> new DashboardPage(user, this);
            case "shop" -> new ShopPage(user, this);
            case "orders" -> new OrdersPage(user, this);
            case "warranty" -> new WarrantyPage(user, this);
            case "secondhand" -> new SecondHandPage(user, this);
            case "repair" -> new RepairBookingPage(user, this);
            case "history" -> new RepairHistoryPage(user, this);
            case "complaints" -> new ComplaintsPage(user, this);
            case "centres" -> new CentresPage(user, this);
            case "feedback" -> new FeedbackPage(user, this);
            case "a_dashboard" -> new AdminDashboardPage(user, this);
            case "a_products" -> new AdminProductsPage(user, this);
            case "a_customers" -> new AdminCustomersPage(user, this);
            case "a_orders" -> new AdminOrdersPage(user, this);
            case "a_listings" -> new AdminListingsPage(user, this);
            case "a_repairs" -> new AdminRepairsPage(user, this);
            case "a_complaints" -> new AdminComplaintsPage(user, this);
            case "a_centres" -> new AdminCentresPage(user, this);
            case "a_feedback" -> new AdminFeedbackPage(user, this);
            case "a_reports" -> new AdminReportsPage(user, this);
            default -> throw new IllegalArgumentException("Unknown page " + key);
        };
    }

    /** Sidebar menu entry with hover and selected states. */
    private static class NavButton extends JButton {
        private boolean selected;
        private boolean hover;

        NavButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(Ui.font(Font.PLAIN, 14f));
            setForeground(new Color(0xCBD5E1));
            setBorder(Ui.pad(0, 18, 0, 10));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(200, 40));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setSelectedItem(boolean s) {
            selected = s;
            setForeground(s ? Color.WHITE : new Color(0xCBD5E1));
            setFont(Ui.font(s ? Font.BOLD : Font.PLAIN, 14f));
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected || hover) {
                g2.setColor(selected ? new Color(0x312E81) : Ui.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            if (selected) {
                g2.setColor(new Color(0x818CF8));
                g2.fillRoundRect(0, 9, 4, getHeight() - 18, 4, 4);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
