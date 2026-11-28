package smartappliance.db;

import javax.swing.table.DefaultTableModel;

public final class FeedbackDao {
    public static final String[] TYPES = {"Product", "Repair Service"};

    private FeedbackDao() { }

    public static void add(int userId, String category, String subject, int rating, String comments) {
        if (rating < 1 || rating > 5) throw new IllegalArgumentException("Please choose a rating from 1 to 5.");
        String s = Validate.text("Subject", subject, 150);
        String c = Validate.optional("Comments", comments, 500);
        try {
            Sql.exec("INSERT INTO feedback (user_id, category, subject, rating, comments) VALUES (?,?,?,?,?)",
                    userId, category, s, rating, c);
        } catch (DbException e) {
            if (e.isDuplicate()) throw new IllegalArgumentException("You have already reviewed this item.");
            throw e;
        }
    }

    public static DefaultTableModel forUser(int userId) {
        return Sql.table("""
            SELECT feedback_id AS ID, DATE_FORMAT(created_at,'%d %b %Y') AS Date, category AS Type, subject AS Subject,
                   CONCAT(rating,' / 5') AS Rating, COALESCE(comments,'') AS Comments
            FROM feedback WHERE user_id=? ORDER BY feedback_id DESC""", userId);
    }

    public static DefaultTableModel all() {
        return Sql.table("""
            SELECT f.feedback_id AS ID, DATE_FORMAT(f.created_at,'%d %b %Y') AS Date, u.full_name AS Customer,
                   f.category AS Type, f.subject AS Subject, CONCAT(f.rating,' / 5') AS Rating, COALESCE(f.comments,'') AS Comments
            FROM feedback f JOIN users u ON u.user_id=f.user_id ORDER BY f.feedback_id DESC""");
    }
}
