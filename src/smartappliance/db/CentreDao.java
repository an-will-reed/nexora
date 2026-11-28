package smartappliance.db;

import javax.swing.table.DefaultTableModel;
import java.util.List;

public final class CentreDao {
    private CentreDao() { }

    public static DefaultTableModel search(String text) {
        String like = "%" + (text == null ? "" : text.trim()) + "%";
        return Sql.table("""
            SELECT centre_id AS ID, name AS Name, city AS City, address AS Address, phone AS Phone, services AS Services
            FROM service_centres WHERE name LIKE ? OR city LIKE ? OR address LIKE ? OR services LIKE ?
            ORDER BY city, name""", like, like, like, like);
    }

    public static List<Item> items() {
        return Sql.items("SELECT centre_id, CONCAT(name, ' (', city, ')') FROM service_centres ORDER BY city, name");
    }

    public static void save(Integer id, String name, String city, String address, String phone, String services) {
        String n = Validate.text("Name", name, 150);
        String c = Validate.text("City", city, 100);
        String a = Validate.text("Address", address, 255);
        String p = Validate.text("Phone", phone, 30);
        String s = Validate.text("Services", services, 255);
        if (id == null) {
            Sql.exec("INSERT INTO service_centres (name, city, address, phone, services) VALUES (?,?,?,?,?)", n, c, a, p, s);
        } else {
            Sql.exec("UPDATE service_centres SET name=?, city=?, address=?, phone=?, services=? WHERE centre_id=?", n, c, a, p, s, id);
        }
    }

    public static void delete(int id) {
        Sql.exec("DELETE FROM service_centres WHERE centre_id=?", id);
    }
}
