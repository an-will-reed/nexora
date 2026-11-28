package smartappliance.ui;

import smartappliance.db.User;
import smartappliance.db.UserDao;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel right = new JPanel(cards);

    private final JTextField loginEmail = Ui.field(20);
    private final JPasswordField loginPw = Ui.password(20);
    private final JButton signIn = Ui.primary("Sign in");
    private int failures;

    private final JTextField regName = Ui.field(16);
    private final JTextField regEmail = Ui.field(16);
    private final JTextField regPhone = Ui.field(16);
    private final JTextField regAddress = Ui.field(16);
    private final JPasswordField regPw = Ui.password(16);
    private final JPasswordField regPw2 = Ui.password(16);

    public LoginFrame() {
        super("NEXORA - Electrical Appliance Management System");
        setIconImage(Ui.appIcon());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1020, 660);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(brandPanel(), BorderLayout.WEST);

        right.setBackground(Color.WHITE);
        right.add(wrap(signInForm()), "login");
        right.add(wrap(registerForm()), "register");
        add(right, BorderLayout.CENTER);
        add(Ui.footerBar(), BorderLayout.SOUTH);
        getRootPane().setDefaultButton(signIn);
    }

    private JComponent brandPanel() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x4F46E5), getWidth(), getHeight(), new Color(0x0F172A)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillOval(-80, getHeight() - 220, 320, 320);
                g2.fillOval(getWidth() - 140, -90, 260, 260);
                g2.dispose();
            }
        };
        p.setPreferredSize(new Dimension(430, 100));
        p.setLayout(new GridBagLayout());
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel(new ImageIcon(Ui.appIcon().getScaledInstance(56, 56, Image.SCALE_SMOOTH)));
        box.add(left(logo));
        box.add(Box.createVerticalStrut(18));
        box.add(left(Ui.label("NEXORA", Font.BOLD, 40f, Color.WHITE)));
        box.add(left(Ui.label("Electrical Appliance Management System", Font.PLAIN, 15f, new Color(0xC7D2FE))));
        box.add(Box.createVerticalStrut(30));
        String[] points = {"Shop new electrical appliances", "Buy and sell used appliances", "Book repairs and track them",
                "Find nearby service centres", "Warranty, orders and complaints in one place"};
        for (String s : points) {
            box.add(left(Ui.label("\u2713  " + s, Font.PLAIN, 14.5f, new Color(0xE0E7FF))));
            box.add(Box.createVerticalStrut(10));
        }
        p.add(box);
        return p;
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private JComponent wrap(JComponent form) {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Color.WHITE);
        form.setPreferredSize(new Dimension(360, form.getPreferredSize().height));
        outer.add(form);
        return outer;
    }

    private JComponent signInForm() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(left(Ui.label("Welcome back", Font.BOLD, 28f, Ui.TEXT)));
        p.add(Box.createVerticalStrut(4));
        p.add(left(Ui.label("Sign in to continue", Font.PLAIN, 14f, Ui.MUTED)));
        p.add(Box.createVerticalStrut(24));
        Ui.Form f = new Ui.Form(1);
        f.add("Email", loginEmail).add("Password", loginPw);
        p.add(left(f));
        p.add(Box.createVerticalStrut(20));
        signIn.setAlignmentX(Component.LEFT_ALIGNMENT);
        signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        signIn.addActionListener(e -> doLogin());
        p.add(signIn);
        p.add(Box.createVerticalStrut(14));
        JButton toRegister = Ui.button("New here? Create an account", Ui.Kind.GHOST);
        toRegister.setForeground(Ui.PRIMARY);
        toRegister.addActionListener(e -> cards.show(right, "register"));
        p.add(left(toRegister));
        JButton db = Ui.button("Database settings", Ui.Kind.GHOST);
        db.setForeground(Ui.MUTED);
        db.addActionListener(e -> DbSettingsDialog.show(this, "You can change where the data is stored. Restart the application after saving."));
        p.add(left(db));
        return p;
    }

    private JComponent registerForm() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(left(Ui.label("Create your account", Font.BOLD, 26f, Ui.TEXT)));
        p.add(Box.createVerticalStrut(4));
        p.add(left(Ui.label("It only takes a minute", Font.PLAIN, 14f, Ui.MUTED)));
        p.add(Box.createVerticalStrut(18));
        Ui.Form f = new Ui.Form(2);
        f.addWide("Full name", regName).add("Email", regEmail).add("Phone", regPhone)
         .addWide("Address", regAddress).add("Password", regPw).add("Confirm password", regPw2);
        p.add(left(f));
        p.add(Box.createVerticalStrut(6));
        p.add(left(Ui.muted("Password: at least 8 characters with letters and numbers")));
        p.add(Box.createVerticalStrut(16));
        JButton create = Ui.primary("Create account");
        create.setAlignmentX(Component.LEFT_ALIGNMENT);
        create.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        create.addActionListener(e -> doRegister());
        p.add(create);
        p.add(Box.createVerticalStrut(10));
        JButton back = Ui.button("Back to sign in", Ui.Kind.GHOST);
        back.setForeground(Ui.PRIMARY);
        back.addActionListener(e -> cards.show(right, "login"));
        p.add(left(back));
        return p;
    }

    private void doLogin() {
        Ui.guard(this, () -> {
            User u = UserDao.login(loginEmail.getText(), new String(loginPw.getPassword()));
            if (u == null) {
                failures++;
                loginPw.setText("");
                if (failures >= 5) {
                    signIn.setEnabled(false);
                    Timer t = new Timer(15000, ev -> { signIn.setEnabled(true); failures = 0; });
                    t.setRepeats(false);
                    t.start();
                    throw new IllegalArgumentException("Too many failed attempts. Please wait 15 seconds and try again.");
                }
                throw new IllegalArgumentException("Incorrect email or password.");
            }
            dispose();
            new MainFrame(u).setVisible(true);
        });
    }

    private void doRegister() {
        Ui.guard(this, () -> {
            String pw = new String(regPw.getPassword());
            if (!pw.equals(new String(regPw2.getPassword()))) throw new IllegalArgumentException("The two passwords do not match.");
            UserDao.register(regName.getText(), regEmail.getText(), regPhone.getText(), regAddress.getText(), pw);
            Ui.info(this, "Your account has been created. Please sign in.");
            loginEmail.setText(regEmail.getText().trim());
            loginPw.setText("");
            for (JTextField f : new JTextField[]{regName, regEmail, regPhone, regAddress, regPw, regPw2}) f.setText("");
            cards.show(right, "login");
        });
    }
}
