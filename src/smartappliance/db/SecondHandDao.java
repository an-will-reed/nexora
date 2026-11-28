package smartappliance.db;

import javax.swing.table.DefaultTableModel;
import java.math.BigDecimal;

public final class SecondHandDao {
    public static final String[] CONDITIONS = {"Like New", "Good", "Fair", "Needs Repair"};
    public static final String[] STATUSES = {"Available", "Sold", "Removed"};

    private SecondHandDao() { }

    public static void add(int sellerId, String name, String category, String description,
                           String condition, String price, String contact) {
        String n = Validate.text("Appliance name", name, 120);
        String cat = Validate.text("Category", category, 60);
        String d = Validate.optional("Description", description, 500);
        BigDecimal pr = Validate.money("Price", price);
        String ph = Validate.phone("Contact number", contact);
        Sql.exec("INSERT INTO second_hand (seller_id, appliance_name, category, description, item_condition, price, contact) VALUES (?,?,?,?,?,?,?)",
                sellerId, n, cat, d, condition, pr, ph);
    }

    public static DefaultTableModel browse(String search, int viewerId) {
        String like = "%" + (search == null ? "" : search.trim()) + "%";
        return Sql.table("""
            SELECT s.listing_id AS ID, s.appliance_name AS Appliance, s.category AS Category,
                   s.item_condition AS `Condition`, CONCAT('\u20B9 ', FORMAT(s.price,2)) AS Price,
                   u.full_name AS Seller, s.contact AS Contact,
                   COALESCE(s.description,'') AS Description,
                   DATE_FORMAT(s.listed_at,'%d %b %Y') AS Listed
            FROM second_hand s JOIN users u ON u.user_id=s.seller_id
            WHERE s.status='Available' AND s.seller_id<>?
              AND (s.appliance_name LIKE ? OR s.category LIKE ? OR s.description LIKE ?)
            ORDER BY s.listing_id DESC""", viewerId, like, like, like);
    }

    public static DefaultTableModel mine(int userId) {
        return Sql.table("""
            SELECT listing_id AS ID, appliance_name AS Appliance, item_condition AS `Condition`,
                   CONCAT('\u20B9 ', FORMAT(price,2)) AS Price, DATE_FORMAT(listed_at,'%d %b %Y') AS Listed, status AS Status
            FROM second_hand WHERE seller_id=? ORDER BY listing_id DESC""", userId);
    }

    /** Seller marks their own listing as Sold or Removed (or Available again). */
    public static void setStatusByOwner(int listingId, int userId, String status) {
        int n = Sql.exec("UPDATE second_hand SET status=? WHERE listing_id=? AND seller_id=?", status, listingId, userId);
        if (n == 0) throw new IllegalArgumentException("Listing not found.");
    }

    public static DefaultTableModel all() {
        return Sql.table("""
            SELECT s.listing_id AS ID, s.appliance_name AS Appliance, s.item_condition AS `Condition`,
                   CONCAT('\u20B9 ', FORMAT(s.price,2)) AS Price, u.full_name AS Seller, s.contact AS Contact,
                   DATE_FORMAT(s.listed_at,'%d %b %Y') AS Listed, s.status AS Status
            FROM second_hand s JOIN users u ON u.user_id=s.seller_id ORDER BY s.listing_id DESC""");
    }

    public static void setStatus(int listingId, String status) {
        Sql.exec("UPDATE second_hand SET status=? WHERE listing_id=?", status, listingId);
    }
}
