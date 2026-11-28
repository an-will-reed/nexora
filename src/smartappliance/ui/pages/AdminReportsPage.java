package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;

public class AdminReportsPage extends AdminPage {
    private final BarChart byProduct = new BarChart("Sales by product", true);
    private final BarChart byMonth = new BarChart("Sales by month (last 6)", true);
    private final BarChart repairs = new BarChart("Repairs by status", false);
    private final BarChart complaints = new BarChart("Complaints by status", false);

    public AdminReportsPage(User user, Navigator nav) {
        super(user, nav, "Reports", "Sales, repair and complaint summaries. Export the full detail to CSV for Excel.");
        JPanel charts = transparent(new GridLayout(2, 2, 14, 14));
        for (BarChart c : new BarChart[]{byProduct, byMonth, repairs, complaints}) {
            Ui.Card card = Ui.card(new BorderLayout());
            card.add(c, BorderLayout.CENTER);
            charts.add(card);
        }
        JButton sales = Ui.primary("Export sales report");
        JButton rep = Ui.secondary("Export repairs report");
        JButton comp = Ui.secondary("Export complaints report");
        sales.addActionListener(e -> safely(() -> Csv.export(this, "sales_report", OrderDao.all())));
        rep.addActionListener(e -> safely(() -> Csv.export(this, "repairs_report", RepairDao.all())));
        comp.addActionListener(e -> safely(() -> Csv.export(this, "complaints_report", ComplaintDao.all())));
        JPanel body = transparent(new BorderLayout(0, 14));
        body.add(charts, BorderLayout.CENTER);
        body.add(Ui.row(sales, rep, comp), BorderLayout.SOUTH);
        setBody(body);
    }

    @Override public void refresh() {
        safely(() -> {
            byProduct.setData(ReportDao.revenueByProduct());
            byMonth.setData(ReportDao.revenueByMonth());
            repairs.setData(ReportDao.repairsByStatus());
            complaints.setData(ReportDao.complaintsByStatus());
        });
    }
}
