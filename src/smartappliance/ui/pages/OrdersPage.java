package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;

public class OrdersPage extends Page {
    private final DataTable table = new DataTable();
    private final StepTracker tracker = new StepTracker();
    private final JButton cancel = Ui.danger("Cancel order");

    public OrdersPage(User user, Navigator nav) {
        super(user, nav, "My orders", "Track every purchase from placement to delivery.");
        JPanel top = transparent(new BorderLayout());
        top.add(tracker, BorderLayout.CENTER);
        cancel.setEnabled(false);
        JPanel btn = transparent(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btn.add(cancel);
        top.add(btn, BorderLayout.EAST);

        JPanel body = transparent(new BorderLayout(0, 14));
        body.add(section("Order progress", top), BorderLayout.NORTH);
        body.add(section("All orders", table), BorderLayout.CENTER);
        setBody(body);

        table.onSelect(() -> {
            String s = table.selected("Status");
            tracker.setStatus(s);
            cancel.setEnabled("Placed".equals(s) || "Confirmed".equals(s));
        });
        cancel.addActionListener(e -> safely(() -> {
            int id = table.selectedId();
            if (id < 0) throw new IllegalArgumentException("Select an order first.");
            if (!Ui.confirm(this, "Cancel order #" + id + "?")) return;
            OrderDao.changeStatus(id, "Cancelled", user.id());
            Ui.info(this, "Order #" + id + " has been cancelled.");
            refresh();
        }));
    }

    @Override public void refresh() {
        safely(() -> {
            table.load(OrderDao.forUser(user.id()));
            tracker.setStatus(null);
            cancel.setEnabled(false);
        });
    }
}
