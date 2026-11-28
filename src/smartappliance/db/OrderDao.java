package smartappliance.db;

import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

public final class OrderDao {
    public static final String[] STATUSES = {"Placed", "Confirmed", "Shipped", "Delivered", "Cancelled"};

    private OrderDao() { }

    private static int rank(String s) {
        for (int i = 0; i < 4; i++) if (STATUSES[i].equals(s)) return i;
        return -1;
    }

    /** Places an order atomically: stock is checked, reduced and the order stored in one transaction. */
    public static long place(int userId, int productId, int qty, String address) {
        String addr = Validate.text("Shipping address", address, 255);
        if (qty < 1) throw new IllegalArgumentException("Quantity must be at least 1.");
        try (Connection c = Database.get()) {
            c.setAutoCommit(false);
            try {
                BigDecimal price;
                int stock;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT price, stock FROM products WHERE product_id=? AND active=1 FOR UPDATE")) {
                    ps.setInt(1, productId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("This product is no longer available.");
                        price = rs.getBigDecimal(1);
                        stock = rs.getInt(2);
                    }
                }
                if (stock < qty) {
                    throw new IllegalArgumentException(stock == 0 ? "Sorry, this product is out of stock."
                            : "Only " + stock + " unit(s) left in stock.");
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE products SET stock = stock - ? WHERE product_id=?")) {
                    ps.setInt(1, qty);
                    ps.setInt(2, productId);
                    ps.executeUpdate();
                }
                long id;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO orders (user_id, product_id, quantity, unit_price, total_amount, shipping_address) VALUES (?,?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, productId);
                    ps.setInt(3, qty);
                    ps.setBigDecimal(4, price);
                    ps.setBigDecimal(5, price.multiply(BigDecimal.valueOf(qty)));
                    ps.setString(6, addr);
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); id = k.getLong(1); }
                }
                c.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    /**
     * Moves an order to a new status. Status can only move forward
     * (Placed > Confirmed > Shipped > Delivered) or to Cancelled before delivery.
     * Cancelling returns the stock; delivering starts the warranty.
     * When ownerId is not null the order must belong to that customer and only Placed/Confirmed orders can be cancelled.
     */
    public static void changeStatus(int orderId, String newStatus, Integer ownerId) {
        try (Connection c = Database.get()) {
            c.setAutoCommit(false);
            try {
                int userId, productId, qty, months;
                String current;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT o.user_id, o.product_id, o.quantity, o.status, p.warranty_months " +
                        "FROM orders o JOIN products p ON p.product_id=o.product_id WHERE o.order_id=? FOR UPDATE")) {
                    ps.setInt(1, orderId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("Order not found.");
                        userId = rs.getInt(1); productId = rs.getInt(2); qty = rs.getInt(3);
                        current = rs.getString(4); months = rs.getInt(5);
                    }
                }
                if (ownerId != null) {
                    if (userId != ownerId) throw new IllegalArgumentException("This order does not belong to you.");
                    if (!newStatus.equals("Cancelled")) throw new IllegalArgumentException("Customers can only cancel orders.");
                    if (!current.equals("Placed") && !current.equals("Confirmed")) {
                        throw new IllegalArgumentException("Only orders that are not yet shipped can be cancelled.");
                    }
                }
                if (current.equals("Delivered") || current.equals("Cancelled")) {
                    throw new IllegalArgumentException("A " + current.toLowerCase() + " order can no longer be changed.");
                }
                if (newStatus.equals("Cancelled")) {
                    try (PreparedStatement ps = c.prepareStatement("UPDATE products SET stock = stock + ? WHERE product_id=?")) {
                        ps.setInt(1, qty); ps.setInt(2, productId); ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement("UPDATE orders SET status='Cancelled' WHERE order_id=?")) {
                        ps.setInt(1, orderId); ps.executeUpdate();
                    }
                } else {
                    if (rank(newStatus) <= rank(current)) {
                        throw new IllegalArgumentException("Order is already " + current + ". Choose a later status.");
                    }
                    if (newStatus.equals("Delivered")) {
                        try (PreparedStatement ps = c.prepareStatement(
                                "UPDATE orders SET status='Delivered', delivered_on=CURDATE(), " +
                                "warranty_end=DATE_ADD(CURDATE(), INTERVAL ? MONTH) WHERE order_id=?")) {
                            ps.setInt(1, months); ps.setInt(2, orderId); ps.executeUpdate();
                        }
                    } else {
                        try (PreparedStatement ps = c.prepareStatement("UPDATE orders SET status=? WHERE order_id=?")) {
                            ps.setString(1, newStatus); ps.setInt(2, orderId); ps.executeUpdate();
                        }
                    }
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    public static DefaultTableModel forUser(int userId) {
        return Sql.table("""
            SELECT o.order_id AS ID, DATE_FORMAT(o.order_date,'%d %b %Y') AS Date, p.name AS Product,
                   o.quantity AS Qty, CONCAT('\u20B9 ', FORMAT(o.total_amount,2)) AS Total, o.status AS Status
            FROM orders o JOIN products p ON p.product_id=o.product_id
            WHERE o.user_id=? ORDER BY o.order_id DESC""", userId);
    }

    public static DefaultTableModel all() {
        return Sql.table("""
            SELECT o.order_id AS ID, DATE_FORMAT(o.order_date,'%d %b %Y %H:%i') AS Date, u.full_name AS Customer,
                   p.name AS Product, o.quantity AS Qty, CONCAT('\u20B9 ', FORMAT(o.total_amount,2)) AS Total,
                   o.shipping_address AS `Ship to`, o.status AS Status
            FROM orders o JOIN users u ON u.user_id=o.user_id JOIN products p ON p.product_id=o.product_id
            ORDER BY o.order_id DESC""");
    }

    public static DefaultTableModel warranty(int userId) {
        return Sql.table("""
            SELECT o.order_id AS `Order`, p.name AS Product, CONCAT(p.warranty_months,' months') AS Warranty,
                   IFNULL(DATE_FORMAT(o.delivered_on,'%d %b %Y'),'-') AS `Delivered on`,
                   IFNULL(DATE_FORMAT(o.warranty_end,'%d %b %Y'),'-') AS `Valid until`,
                   CASE WHEN o.status='Cancelled' THEN 'Not applicable'
                        WHEN o.warranty_end IS NULL THEN 'Starts on delivery'
                        WHEN o.warranty_end >= CURDATE() THEN CONCAT('Active (', DATEDIFF(o.warranty_end, CURDATE()), ' days left)')
                        ELSE 'Expired' END AS Status
            FROM orders o JOIN products p ON p.product_id=o.product_id
            WHERE o.user_id=? ORDER BY o.order_id DESC""", userId);
    }

    public static String statusOf(int orderId) {
        Object s = Sql.scalar("SELECT status FROM orders WHERE order_id=?", orderId);
        return s == null ? null : s.toString();
    }

    public static List<Item> deliveredItems(int userId) {
        return Sql.items("SELECT o.order_id, CONCAT('Order #', o.order_id, ' - ', p.name) FROM orders o " +
                "JOIN products p ON p.product_id=o.product_id WHERE o.user_id=? AND o.status='Delivered' ORDER BY o.order_id DESC", userId);
    }

    public static List<Item> itemsForUser(int userId) {
        return Sql.items("SELECT o.order_id, CONCAT('Order #', o.order_id, ' - ', p.name) FROM orders o " +
                "JOIN products p ON p.product_id=o.product_id WHERE o.user_id=? ORDER BY o.order_id DESC", userId);
    }
}
