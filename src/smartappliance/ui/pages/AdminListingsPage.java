package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;

public class AdminListingsPage extends AdminPage {
    private final DataTable table = new DataTable();

    public AdminListingsPage(User user, Navigator nav) {
        super(user, nav, "Second-hand listings", "Moderate listings posted by customers.");
        JButton remove = Ui.danger("Remove listing");
        JButton avail = Ui.secondary("Make available");
        JButton sold = Ui.secondary("Mark as sold");
        remove.addActionListener(e -> set("Removed"));
        avail.addActionListener(e -> set("Available"));
        sold.addActionListener(e -> set("Sold"));
        JPanel body = transparent(new BorderLayout(0, 12));
        body.add(section("All listings", table), BorderLayout.CENTER);
        body.add(Ui.row(remove, avail, sold), BorderLayout.SOUTH);
        setBody(body);
    }

    private void set(String status) {
        safely(() -> {
            int id = table.selectedId();
            if (id < 0) throw new IllegalArgumentException("Select a listing first.");
            SecondHandDao.setStatus(id, status);
            refresh();
        });
    }

    @Override public void refresh() { safely(() -> table.load(SecondHandDao.all())); }
}
