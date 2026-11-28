package smartappliance.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;

/** A styled, sortable table inside a scroll pane. The first column is expected to hold a numeric ID. */
public class DataTable extends JPanel {
    private final JTable table = Ui.table(new DefaultTableModel());

    public DataTable() {
        super(new BorderLayout());
        setOpaque(false);
        JScrollPane sp = Ui.scroll(table);
        sp.setBorder(BorderFactory.createLineBorder(Ui.BORDER));
        add(sp, BorderLayout.CENTER);
        setPreferredSize(new Dimension(400, 260));
    }

    public JTable table() { return table; }

    public void load(DefaultTableModel model) {
        table.setModel(model);
        TableColumnModel cm = table.getColumnModel();
        FontMetrics fm = table.getFontMetrics(Ui.body());
        FontMetrics hm = table.getFontMetrics(Ui.font(Font.BOLD, 12f));
        for (int i = 0; i < cm.getColumnCount(); i++) {
            int w = hm.stringWidth(String.valueOf(model.getColumnName(i))) + 44;
            for (int r = 0; r < Math.min(60, model.getRowCount()); r++) {
                Object v = model.getValueAt(r, i);
                if (v != null) w = Math.max(w, fm.stringWidth(v.toString()) + 34);
            }
            w = Math.max(56, Math.min(340, w));
            cm.getColumn(i).setPreferredWidth(w);
        }
    }

    /** ID in the first column of the selected row, or -1. */
    public int selectedId() {
        int r = table.getSelectedRow();
        if (r < 0) return -1;
        Object v = table.getValueAt(r, 0);
        return v instanceof Number n ? n.intValue() : -1;
    }

    public String selected(String column) {
        int r = table.getSelectedRow();
        if (r < 0) return null;
        for (int c = 0; c < table.getColumnCount(); c++) {
            if (table.getColumnName(c).equals(column)) {
                Object v = table.getValueAt(r, c);
                return v == null ? "" : v.toString();
            }
        }
        return null;
    }

    public void onSelect(Runnable r) {
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) r.run(); });
    }

    public DefaultTableModel model() { return (DefaultTableModel) table.getModel(); }
}
