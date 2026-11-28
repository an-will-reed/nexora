package smartappliance.db;

import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Tiny helper around JDBC: every statement is parameterised (no string concatenation of user input). */
public final class Sql {
    private Sql() { }

    private static void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
    }

    /** Runs a SELECT and returns a read-only table model whose headers are the column aliases. */
    public static DefaultTableModel table(String sql, Object... params) {
        try (Connection c = Database.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int n = md.getColumnCount();
                String[] names = new String[n];
                for (int i = 0; i < n; i++) names[i] = md.getColumnLabel(i + 1);
                List<Object[]> rows = new ArrayList<>();
                Class<?>[] types = new Class<?>[n];
                while (rs.next()) {
                    Object[] row = new Object[n];
                    for (int i = 0; i < n; i++) {
                        row[i] = rs.getObject(i + 1);
                        if (row[i] instanceof Boolean b) row[i] = b ? "Yes" : "No";
                        if (types[i] == null && row[i] != null) types[i] = row[i].getClass();
                    }
                    rows.add(row);
                }
                DefaultTableModel m = new DefaultTableModel(names, 0) {
                    @Override public boolean isCellEditable(int r, int c2) { return false; }
                    @Override public Class<?> getColumnClass(int col) {
                        return types[col] == null ? String.class : types[col];
                    }
                };
                for (Object[] r : rows) m.addRow(r);
                return m;
            }
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    /** First column of the first row, or null. */
    public static Object scalar(String sql, Object... params) {
        try (Connection c = Database.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getObject(1) : null;
            }
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    public static long count(String sql, Object... params) {
        Object o = scalar(sql, params);
        return o instanceof Number n ? n.longValue() : 0L;
    }

    /** INSERT / UPDATE / DELETE. Returns affected rows. */
    public static int exec(String sql, Object... params) {
        try (Connection c = Database.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    /** INSERT that returns the generated key. */
    public static long insert(String sql, Object... params) {
        try (Connection c = Database.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, params);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                return k.next() ? k.getLong(1) : -1L;
            }
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    public static List<Item> items(String sql, Object... params) {
        DefaultTableModel m = table(sql, params);
        List<Item> out = new ArrayList<>();
        for (int i = 0; i < m.getRowCount(); i++) {
            out.add(new Item(((Number) m.getValueAt(i, 0)).intValue(), String.valueOf(m.getValueAt(i, 1))));
        }
        return out;
    }
}
