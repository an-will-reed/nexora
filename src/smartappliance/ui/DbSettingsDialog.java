package smartappliance.ui;

import smartappliance.db.Database;

import javax.swing.*;
import java.awt.*;

/** Shown when the database cannot be reached, so settings can be fixed without editing code. */
public final class DbSettingsDialog {
    private DbSettingsDialog() { }

    /** Returns true when the user chose to retry with the entered settings. */
    public static boolean show(Component parent, String problem) {
        JTextField host = Ui.field(18);
        JTextField port = Ui.field(6);
        JTextField db = Ui.field(18);
        JTextField user = Ui.field(12);
        JPasswordField pw = Ui.password(12);
        host.setText(Database.host());
        port.setText(Database.port());
        db.setText(Database.name());
        user.setText(Database.user());
        pw.setText(Database.password());

        Ui.Form form = new Ui.Form(2);
        form.add("MySQL host", host).add("Port", port).add("Database name", db).add("User", user).addWide("Password", pw);

        JLabel msg = new JLabel("<html><body style='width:380px'><b>Could not connect to MySQL.</b><br>"
                + hint(problem) + "</body></html>");
        msg.setFont(Ui.body());
        msg.setBorder(Ui.pad(0, 0, 12, 0));

        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(Ui.pad(6, 6, 0, 6));
        p.add(msg, BorderLayout.NORTH);
        p.add(form, BorderLayout.CENTER);

        while (true) {
            int r = JOptionPane.showOptionDialog(parent, p, "Database settings", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, new Object[]{"Connect and save", "Quit"}, "Connect and save");
            if (r != 0) return false;
            try {
                Database.configure(host.getText(), port.getText(), db.getText(), user.getText(),
                        new String(pw.getPassword()), true);
                return true;
            } catch (IllegalArgumentException e) {
                Ui.warn(parent, e.getMessage());
            }
        }
    }

    private static String hint(String problem) {
        String p = problem == null ? "" : problem;
        String safe = p.replace("<", "&lt;");
        if (p.contains("No suitable driver") || p.contains("ClassNotFound")) {
            return "The MySQL Connector/J library (mysql-connector-j jar) is missing from the classpath. "
                    + "Place it in the lib folder and start the program again.";
        }
        if (p.contains("Access denied")) return "MySQL rejected the user name or password. Please correct them below.<br><i>" + safe + "</i>";
        if (p.contains("Communications link failure") || p.contains("refused")) {
            return "Is the MySQL server running? Check the host and port below.<br><i>" + safe + "</i>";
        }
        return safe;
    }
}
