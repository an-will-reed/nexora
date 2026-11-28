package smartappliance.db;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/** Connection settings (stored in db.properties, never in source code) and first-run setup. */
public final class Database {
    private static final File CONFIG = new File("db.properties");
    private static String host = "localhost";
    private static String port = "3306";
    private static String name = "smart_appliance_db";
    private static String user = "root";
    private static String password = "";

    static { load(); }

    private Database() { }

    public static String host() { return host; }
    public static String port() { return port; }
    public static String name() { return name; }
    public static String user() { return user; }
    public static String password() { return password; }

    private static void load() {
        if (!CONFIG.exists()) return;
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream(CONFIG)) {
            p.load(in);
            host = p.getProperty("host", host);
            port = p.getProperty("port", port);
            name = p.getProperty("database", name);
            user = p.getProperty("user", user);
            password = p.getProperty("password", password);
        } catch (IOException ignored) { }
    }

    public static void configure(String h, String pt, String db, String u, String pw, boolean persist) {
        if (!db.matches("[A-Za-z0-9_]{1,64}")) {
            throw new IllegalArgumentException("Database name may contain only letters, digits and underscore.");
        }
        if (!pt.matches("\\d{2,5}")) {
            throw new IllegalArgumentException("Port must be a number.");
        }
        host = h.trim(); port = pt.trim(); name = db.trim(); user = u.trim(); password = pw;
        if (persist) {
            Properties p = new Properties();
            p.setProperty("host", host); p.setProperty("port", port);
            p.setProperty("database", name); p.setProperty("user", user);
            p.setProperty("password", password);
            try (FileOutputStream out = new FileOutputStream(CONFIG)) {
                p.store(out, "NEXORA - database settings (keep private)");
            } catch (IOException e) {
                throw new IllegalArgumentException("Could not save db.properties: " + e.getMessage());
            }
        }
    }

    private static String options() {
        return "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8";
    }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://" + host + ":" + port + "/" + name + options(), user, password);
    }

    /** Creates the database, tables and starter data when they are missing. */
    public static void initialize() throws SQLException {
        try (Connection c = DriverManager.getConnection(
                "jdbc:mysql://" + host + ":" + port + "/" + options(), user, password);
             Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + name + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }
        try (Connection c = get(); Statement st = c.createStatement()) {
            for (String ddl : Schema.TABLES) st.executeUpdate(ddl);
        }
        SeedData.insertIfEmpty();
    }
}
