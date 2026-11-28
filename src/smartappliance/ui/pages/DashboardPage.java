package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;

public class DashboardPage extends Page {
    private final JPanel stats = transparent(new GridLayout(1, 4, 14, 0));
    private final DataTable recent = new DataTable();

    public DashboardPage(User user, Navigator nav) {
        super(user, nav, "Welcome back, " + user.name().split(" ")[0],
                "Shop new appliances, trade second-hand ones and get them repaired, all in one place.");
        JPanel body = transparent(new BorderLayout(0, 16));
        body.add(stats, BorderLayout.NORTH);
        recent.setPreferredSize(new Dimension(400, 200));
        body.add(section("Your recent orders", recent), BorderLayout.CENTER);

        JButton shop = Ui.primary("Shop appliances");
        JButton repair = Ui.secondary("Book a repair");
        JButton sell = Ui.secondary("Sell a used appliance");
        shop.addActionListener(e -> nav.go("shop"));
        repair.addActionListener(e -> nav.go("repair"));
        sell.addActionListener(e -> nav.go("secondhand"));
        body.add(Ui.row(shop, repair, sell), BorderLayout.SOUTH);
        setBody(body);
    }

    @Override public void refresh() {
        safely(() -> {
            stats.removeAll();
            stats.add(Ui.statCard("Orders in progress",
                    String.valueOf(Sql.count("SELECT COUNT(*) FROM orders WHERE user_id=? AND status IN ('Placed','Confirmed','Shipped')", user.id())), Ui.PRIMARY));
            stats.add(Ui.statCard("Open repair requests",
                    String.valueOf(Sql.count("SELECT COUNT(*) FROM repairs WHERE user_id=? AND status IN ('Booked','In Progress')", user.id())), Ui.WARN));
            stats.add(Ui.statCard("Open complaints",
                    String.valueOf(Sql.count("SELECT COUNT(*) FROM complaints WHERE user_id=? AND status IN ('Registered','In Review')", user.id())), Ui.DANGER));
            stats.add(Ui.statCard("Used appliances for sale",
                    String.valueOf(Sql.count("SELECT COUNT(*) FROM second_hand WHERE status='Available' AND seller_id<>?", user.id())), Ui.SUCCESS));
            stats.revalidate();
            stats.repaint();
            javax.swing.table.DefaultTableModel m = OrderDao.forUser(user.id());
            while (m.getRowCount() > 5) m.removeRow(m.getRowCount() - 1);
            recent.load(m);
        });
    }
}
