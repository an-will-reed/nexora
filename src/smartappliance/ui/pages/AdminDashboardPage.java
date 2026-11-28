package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;

public class AdminDashboardPage extends AdminPage {
    private final JPanel stats = transparent(new GridLayout(2, 3, 14, 14));
    private final DataTable lowStock = new DataTable();
    private final DataTable openRepairs = new DataTable();

    public AdminDashboardPage(User user, Navigator nav) {
        super(user, nav, "Administrator dashboard", "A live overview of the whole business.");
        lowStock.setPreferredSize(new Dimension(300, 190));
        openRepairs.setPreferredSize(new Dimension(300, 190));
        JPanel tables = transparent(new GridLayout(1, 2, 14, 0));
        tables.add(section("Products running low (5 or fewer)", lowStock));
        tables.add(section("Open repair requests", openRepairs));
        JPanel body = transparent(new BorderLayout(0, 16));
        body.add(stats, BorderLayout.NORTH);
        body.add(tables, BorderLayout.CENTER);
        setBody(body);
    }

    @Override public void refresh() {
        safely(() -> {
            stats.removeAll();
            stats.add(Ui.statCard("Total sales", Ui.RUPEE + " " + String.format("%,.0f", ReportDao.revenue()), Ui.SUCCESS));
            stats.add(Ui.statCard("Orders awaiting delivery", String.valueOf(ReportDao.pendingOrders()), Ui.PRIMARY));
            stats.add(Ui.statCard("Registered customers", String.valueOf(ReportDao.customers()), Ui.TEXT));
            stats.add(Ui.statCard("Open repair requests", String.valueOf(ReportDao.openRepairs()), Ui.WARN));
            stats.add(Ui.statCard("Open complaints", String.valueOf(ReportDao.openComplaints()), Ui.DANGER));
            stats.add(Ui.statCard("Second-hand listings", String.valueOf(ReportDao.availableListings()), Ui.PRIMARY));
            stats.revalidate();
            stats.repaint();
            lowStock.load(ReportDao.lowStock());
            openRepairs.load(Sql.table("""
                SELECT r.repair_id AS ID, u.full_name AS Customer, r.appliance_name AS Appliance, r.status AS Status
                FROM repairs r JOIN users u ON u.user_id=r.user_id
                WHERE r.status IN ('Booked','In Progress') ORDER BY r.repair_id DESC LIMIT 10"""));
        });
    }
}
