package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;

public class AdminCustomersPage extends AdminPage {
    private final DataTable table = new DataTable();

    public AdminCustomersPage(User user, Navigator nav) {
        super(user, nav, "Customers", "View registered customers and control account access.");
        JButton off = Ui.danger("Deactivate account");
        JButton on = Ui.secondary("Reactivate account");
        off.addActionListener(e -> toggle(false));
        on.addActionListener(e -> toggle(true));
        JPanel body = transparent(new BorderLayout(0, 12));
        body.add(section("Registered customers", table), BorderLayout.CENTER);
        body.add(Ui.row(off, on), BorderLayout.SOUTH);
        setBody(body);
    }

    private void toggle(boolean active) {
        safely(() -> {
            int id = table.selectedId();
            if (id < 0) throw new IllegalArgumentException("Select a customer first.");
            if (!active && !Ui.confirm(this, "Deactivate " + table.selected("Name") + "? They will not be able to sign in.")) return;
            UserDao.setActive(id, active);
            refresh();
        });
    }

    @Override public void refresh() { safely(() -> table.load(UserDao.customers())); }
}
