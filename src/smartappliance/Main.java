package smartappliance;

import smartappliance.db.Database;
import smartappliance.ui.DbSettingsDialog;
import smartappliance.ui.LoginFrame;
import smartappliance.ui.Ui;

import javax.swing.*;
import java.sql.SQLException;

/** Entry point. Prepares the database (first run) and opens the login window. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Ui.install();
            while (true) {
                try {
                    Database.initialize();
                    break;
                } catch (SQLException | RuntimeException e) {
                    if (!DbSettingsDialog.show(null, e.getMessage())) System.exit(0);
                }
            }
            new LoginFrame().setVisible(true);
        });
    }
}
