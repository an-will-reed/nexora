package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;

public class AdminOrdersPage extends AdminPage {
    private final DataTable table = new DataTable();
    private final JComboBox<String> status = Ui.combo(new String[]{"Confirmed", "Shipped", "Delivered", "Cancelled"});

    public AdminOrdersPage(User user, Navigator nav) {
        super(user, nav, "Orders", "Move orders through confirmation, shipping and delivery.");
        JButton update = Ui.primary("Update status");
        update.addActionListener(e -> safely(() -> {
            int id = table.selectedId();
            if (id < 0) throw new IllegalArgumentException("Select an order first.");
            String s = (String) status.getSelectedItem();
            if (!Ui.confirm(this, "Change order #" + id + " to '" + s + "'?")) return;
            OrderDao.changeStatus(id, s, null);
            refresh();
        }));
        status.setPreferredSize(new Dimension(170, 38));
        JPanel bar = Ui.row(Ui.label("New status", Font.BOLD, 12f, Ui.MUTED), status, update,
                Ui.muted("Delivering starts the warranty. Cancelling returns the items to stock."));
        JPanel body = transparent(new BorderLayout(0, 12));
        body.add(section("All orders", table), BorderLayout.CENTER);
        body.add(bar, BorderLayout.SOUTH);
        setBody(body);
    }

    @Override public void refresh() { safely(() -> table.load(OrderDao.all())); }
}
