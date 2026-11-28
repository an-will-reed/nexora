package smartappliance.db;

import javax.swing.table.DefaultTableModel;

public final class ComplaintDao {
    public static final String[] STATUSES = {"Registered", "In Review", "Resolved", "Rejected"};
    public static final String[] TYPES = {"Product", "Repair Service"};

    private ComplaintDao() { }

    public static long register(int userId, String type, Integer referenceId, String description) {
        String d = Validate.text("Complaint description", description, 500);
        if (d.length() < 10) throw new IllegalArgumentException("Please describe the problem in a little more detail.");
        if (referenceId != null) {
            String table = type.equals("Product") ? "orders" : "repairs";
            String key = type.equals("Product") ? "order_id" : "repair_id";
            if (Sql.count("SELECT COUNT(*) FROM " + table + " WHERE " + key + "=? AND user_id=?", referenceId, userId) == 0) {
                throw new IllegalArgumentException("The selected reference does not belong to your account.");
            }
        }
        return Sql.insert("INSERT INTO complaints (user_id, complaint_type, reference_id, description) VALUES (?,?,?,?)",
                userId, type, referenceId, d);
    }

    public static DefaultTableModel forUser(int userId) {
        return Sql.table("""
            SELECT complaint_id AS ID, DATE_FORMAT(created_at,'%d %b %Y') AS Date, complaint_type AS Type,
                   IFNULL(CONCAT('#', reference_id),'-') AS Ref, description AS Complaint,
                   status AS Status, COALESCE(resolution,'') AS Resolution
            FROM complaints WHERE user_id=? ORDER BY complaint_id DESC""", userId);
    }

    public static DefaultTableModel all() {
        return Sql.table("""
            SELECT c.complaint_id AS ID, DATE_FORMAT(c.created_at,'%d %b %Y') AS Date, u.full_name AS Customer,
                   c.complaint_type AS Type, IFNULL(CONCAT('#', c.reference_id),'-') AS Ref,
                   c.description AS Complaint, c.status AS Status, COALESCE(c.resolution,'') AS Resolution
            FROM complaints c JOIN users u ON u.user_id=c.user_id ORDER BY c.complaint_id DESC""");
    }

    public static void update(int id, String status, String resolution) {
        String r = Validate.optional("Resolution", resolution, 500);
        if ((status.equals("Resolved") || status.equals("Rejected")) && r == null) {
            throw new IllegalArgumentException("Please write a resolution note before closing a complaint.");
        }
        Sql.exec("UPDATE complaints SET status=?, resolution=? WHERE complaint_id=?", status, r, id);
    }
}
