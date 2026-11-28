package smartappliance.db;

import javax.swing.table.DefaultTableModel;
import java.sql.*;

public final class UserDao {
    private UserDao() { }

    public static User register(String name, String email, String phone, String address, String password) {
        String n = Validate.text("Full name", name, 100);
        String e = Validate.email(email);
        String ph = Validate.phone("Phone number", phone);
        String ad = Validate.text("Address", address, 255);
        Validate.password(password);
        try {
            long id = Sql.insert("INSERT INTO users (full_name, email, phone, address, password_hash, role) VALUES (?,?,?,?,?,'CUSTOMER')",
                    n, e, ph, ad, Security.hash(password));
            return new User((int) id, n, e, ph, ad, "CUSTOMER");
        } catch (DbException ex) {
            if (ex.isDuplicate()) throw new IllegalArgumentException("An account with this email already exists.");
            throw ex;
        }
    }

    /** Returns the user, or null when the email/password combination is wrong. */
    public static User login(String email, String password) {
        String e = Validate.email(email);
        if (password == null || password.isEmpty()) throw new IllegalArgumentException("Please enter your password.");
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT user_id, full_name, email, phone, address, password_hash, role, active FROM users WHERE email=?")) {
            ps.setString(1, e);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !Security.verify(password, rs.getString("password_hash"))) return null;
                if (rs.getInt("active") == 0) {
                    throw new IllegalArgumentException("This account has been deactivated. Please contact the administrator.");
                }
                return new User(rs.getInt("user_id"), rs.getString("full_name"), rs.getString("email"),
                        rs.getString("phone"), rs.getString("address"), rs.getString("role"));
            }
        } catch (SQLException ex) {
            throw new DbException(ex);
        }
    }

    public static void changePassword(int userId, String oldPw, String newPw) {
        Validate.password(newPw);
        Object stored = Sql.scalar("SELECT password_hash FROM users WHERE user_id=?", userId);
        if (stored == null || !Security.verify(oldPw, stored.toString())) {
            throw new IllegalArgumentException("Your current password is incorrect.");
        }
        Sql.exec("UPDATE users SET password_hash=? WHERE user_id=?", Security.hash(newPw), userId);
    }

    public static DefaultTableModel customers() {
        return Sql.table("""
            SELECT u.user_id AS ID, u.full_name AS Name, u.email AS Email, u.phone AS Phone,
                   COALESCE(u.address,'') AS Address,
                   (SELECT COUNT(*) FROM orders o WHERE o.user_id=u.user_id) AS Orders,
                   DATE_FORMAT(u.created_at,'%d %b %Y') AS Joined,
                   IF(u.active=1,'Active','Deactivated') AS Status
            FROM users u WHERE u.role='CUSTOMER' ORDER BY u.user_id DESC""");
    }

    public static void setActive(int userId, boolean active) {
        Sql.exec("UPDATE users SET active=? WHERE user_id=? AND role='CUSTOMER'", active ? 1 : 0, userId);
    }
}
