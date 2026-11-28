package smartappliance.ui;

import smartappliance.db.User;
import smartappliance.db.UserDao;

import javax.swing.*;
import java.awt.*;

public final class ChangePasswordDialog {
    private ChangePasswordDialog() { }

    public static void show(Component parent, User user) {
        JPasswordField oldPw = Ui.password(18);
        JPasswordField newPw = Ui.password(18);
        JPasswordField confirm = Ui.password(18);
        Ui.Form form = new Ui.Form(1);
        form.add("Current password", oldPw).add("New password (8+ characters, letters and numbers)", newPw)
            .add("Confirm new password", confirm);
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(Ui.pad(6, 6, 0, 6));
        p.add(form, BorderLayout.CENTER);
        while (true) {
            int r = JOptionPane.showConfirmDialog(parent, p, "Change password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) return;
            try {
                if (!new String(newPw.getPassword()).equals(new String(confirm.getPassword()))) {
                    throw new IllegalArgumentException("The new passwords do not match.");
                }
                UserDao.changePassword(user.id(), new String(oldPw.getPassword()), new String(newPw.getPassword()));
                Ui.info(parent, "Your password has been changed.");
                return;
            } catch (IllegalArgumentException e) {
                Ui.warn(parent, e.getMessage());
            } catch (RuntimeException e) {
                Ui.guard(parent, () -> { throw e; });
                return;
            }
        }
    }
}
