package smartappliance.db;

import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class ProductDao {
    private ProductDao() { }

    public static List<String> categories() {
        DefaultTableModel m = Sql.table("SELECT DISTINCT category FROM products WHERE active=1 ORDER BY category");
        List<String> out = new ArrayList<>();
        for (int i = 0; i < m.getRowCount(); i++) out.add(String.valueOf(m.getValueAt(i, 0)));
        return out;
    }

    public static DefaultTableModel browse(String search, String category) {
        String like = "%" + (search == null ? "" : search.trim()) + "%";
        String cat = (category == null || category.equals("All categories")) ? "%" : category;
        return Sql.table("""
            SELECT product_id AS ID, name AS Product, category AS Category,
                   CONCAT('\u20B9 ', FORMAT(price,2)) AS Price,
                   CONCAT(warranty_months,' months') AS Warranty,
                   IF(stock>0,'In stock','Out of stock') AS Availability
            FROM products
            WHERE active=1 AND category LIKE ? AND (name LIKE ? OR category LIKE ? OR description LIKE ?)
            ORDER BY name""", cat, like, like, like);
    }

    public static DefaultTableModel adminList() {
        return Sql.table("""
            SELECT product_id AS ID, name AS Product, category AS Category,
                   CONCAT('\u20B9 ', FORMAT(price,2)) AS Price, stock AS Stock,
                   CONCAT(warranty_months,' months') AS Warranty,
                   IF(active=1,'Active','Inactive') AS Status
            FROM products ORDER BY product_id DESC""");
    }

    public static Product get(int id) {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT product_id, name, category, description, specifications, price, stock, warranty_months, active FROM products WHERE product_id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Product(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                        rs.getBigDecimal(6), rs.getInt(7), rs.getInt(8), rs.getInt(9) == 1);
            }
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    public static void save(Integer id, String name, String category, String description, String specs,
                            String price, String stock, String warranty) {
        String n = Validate.text("Product name", name, 120);
        String cat = Validate.text("Category", category, 60);
        String d = Validate.optional("Description", description, 255);
        String sp = Validate.optional("Specifications", specs, 500);
        BigDecimal pr = Validate.money("Price", price);
        int st = Validate.integer("Stock", stock, 0, 1_000_000);
        int w = Validate.integer("Warranty (months)", warranty, 0, 120);
        if (id == null) {
            Sql.exec("INSERT INTO products (name, category, description, specifications, price, stock, warranty_months) VALUES (?,?,?,?,?,?,?)",
                    n, cat, d, sp, pr, st, w);
        } else {
            Sql.exec("UPDATE products SET name=?, category=?, description=?, specifications=?, price=?, stock=?, warranty_months=? WHERE product_id=?",
                    n, cat, d, sp, pr, st, w, id);
        }
    }

    /** Products with order history are never deleted (keeps order records intact); they are switched off instead. */
    public static void setActive(int id, boolean active) {
        Sql.exec("UPDATE products SET active=? WHERE product_id=?", active ? 1 : 0, id);
    }
}
