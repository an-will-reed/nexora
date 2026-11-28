package smartappliance.db;

import javax.swing.table.DefaultTableModel;
import java.time.LocalDate;
import java.util.List;

public final class RepairDao {
    public static final String[] STATUSES = {"Booked", "In Progress", "Completed", "Cancelled"};

    private RepairDao() { }

    public static long book(int userId, String appliance, String problem, Integer centreId, String preferredDate) {
        String a = Validate.text("Appliance", appliance, 120);
        String p = Validate.text("Problem description", problem, 500);
        LocalDate d = Validate.futureDate("Preferred date", preferredDate);
        return Sql.insert("INSERT INTO repairs (user_id, appliance_name, problem, centre_id, preferred_date) VALUES (?,?,?,?,?)",
                userId, a, p, centreId, d == null ? null : java.sql.Date.valueOf(d));
    }

    public static DefaultTableModel history(int userId) {
        return Sql.table("""
            SELECT r.repair_id AS ID, DATE_FORMAT(r.booking_date,'%d %b %Y') AS Booked, r.appliance_name AS Appliance,
                   r.problem AS Problem, COALESCE(c.name,'Any centre') AS `Service centre`,
                   IFNULL(DATE_FORMAT(r.preferred_date,'%d %b %Y'),'-') AS `Preferred date`,
                   r.status AS Status, COALESCE(r.admin_notes,'') AS Notes
            FROM repairs r LEFT JOIN service_centres c ON c.centre_id=r.centre_id
            WHERE r.user_id=? ORDER BY r.repair_id DESC""", userId);
    }

    public static void cancelByOwner(int repairId, int userId) {
        int n = Sql.exec("UPDATE repairs SET status='Cancelled' WHERE repair_id=? AND user_id=? AND status='Booked'", repairId, userId);
        if (n == 0) throw new IllegalArgumentException("Only repairs that are still 'Booked' can be cancelled.");
    }

    public static DefaultTableModel all() {
        return Sql.table("""
            SELECT r.repair_id AS ID, DATE_FORMAT(r.booking_date,'%d %b %Y') AS Booked, u.full_name AS Customer,
                   u.phone AS Phone, r.appliance_name AS Appliance, r.problem AS Problem,
                   COALESCE(c.name,'Any centre') AS `Service centre`, r.status AS Status, COALESCE(r.admin_notes,'') AS Notes
            FROM repairs r JOIN users u ON u.user_id=r.user_id LEFT JOIN service_centres c ON c.centre_id=r.centre_id
            ORDER BY r.repair_id DESC""");
    }

    public static void update(int repairId, String status, Integer centreId, String notes) {
        String current = String.valueOf(Sql.scalar("SELECT status FROM repairs WHERE repair_id=?", repairId));
        if (current.equals("Completed") || current.equals("Cancelled")) {
            throw new IllegalArgumentException("A " + current.toLowerCase() + " repair can no longer be changed.");
        }
        Sql.exec("UPDATE repairs SET status=?, centre_id=?, admin_notes=? WHERE repair_id=?",
                status, centreId, Validate.optional("Notes", notes, 255), repairId);
    }

    public static List<Item> itemsForUser(int userId) {
        return Sql.items("SELECT repair_id, CONCAT('Repair #', repair_id, ' - ', appliance_name) FROM repairs WHERE user_id=? ORDER BY repair_id DESC", userId);
    }

    public static List<Item> completedItems(int userId) {
        return Sql.items("SELECT repair_id, CONCAT('Repair #', repair_id, ' - ', appliance_name) FROM repairs WHERE user_id=? AND status='Completed' ORDER BY repair_id DESC", userId);
    }
}
