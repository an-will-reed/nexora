package smartappliance.db;

import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;

public final class ReportDao {
    private ReportDao() { }

    public static long customers()          { return Sql.count("SELECT COUNT(*) FROM users WHERE role='CUSTOMER'"); }
    public static long activeProducts()     { return Sql.count("SELECT COUNT(*) FROM products WHERE active=1"); }
    public static long pendingOrders()      { return Sql.count("SELECT COUNT(*) FROM orders WHERE status IN ('Placed','Confirmed','Shipped')"); }
    public static long openRepairs()        { return Sql.count("SELECT COUNT(*) FROM repairs WHERE status IN ('Booked','In Progress')"); }
    public static long openComplaints()     { return Sql.count("SELECT COUNT(*) FROM complaints WHERE status IN ('Registered','In Review')"); }
    public static long availableListings()  { return Sql.count("SELECT COUNT(*) FROM second_hand WHERE status='Available'"); }

    public static BigDecimal revenue() {
        Object o = Sql.scalar("SELECT COALESCE(SUM(total_amount),0) FROM orders WHERE status<>'Cancelled'");
        return o instanceof BigDecimal b ? b : BigDecimal.ZERO;
    }

    public static DefaultTableModel lowStock() {
        return Sql.table("SELECT product_id AS ID, name AS Product, category AS Category, stock AS Stock " +
                "FROM products WHERE active=1 AND stock<=5 ORDER BY stock, name");
    }

    public static DefaultTableModel revenueByProduct() {
        return Sql.table("SELECT p.name AS Product, SUM(o.total_amount) AS Revenue FROM orders o " +
                "JOIN products p ON p.product_id=o.product_id WHERE o.status<>'Cancelled' " +
                "GROUP BY p.product_id, p.name ORDER BY Revenue DESC LIMIT 8");
    }

    public static DefaultTableModel revenueByMonth() {
        return Sql.table("SELECT DATE_FORMAT(order_date,'%Y-%m') AS Month, SUM(total_amount) AS Revenue FROM orders " +
                "WHERE status<>'Cancelled' GROUP BY Month ORDER BY Month DESC LIMIT 6");
    }

    public static DefaultTableModel repairsByStatus() {
        return Sql.table("SELECT status AS Status, COUNT(*) AS Total FROM repairs GROUP BY status ORDER BY Total DESC");
    }

    public static DefaultTableModel complaintsByStatus() {
        return Sql.table("SELECT status AS Status, COUNT(*) AS Total FROM complaints GROUP BY status ORDER BY Total DESC");
    }
}
