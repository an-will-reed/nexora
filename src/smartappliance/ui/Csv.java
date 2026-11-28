package smartappliance.ui;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** Exports a table model to a CSV file that opens correctly in Excel. */
public final class Csv {
    private Csv() { }

    public static void export(Component parent, String suggestedName, TableModel m) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(suggestedName + ".csv"));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".csv")) f = new File(f.getPath() + ".csv");
        if (f.exists() && !Ui.confirm(parent, f.getName() + " already exists. Replace it?")) return;
        try (Writer w = new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8)) {
            w.write('\uFEFF');
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < m.getColumnCount(); c++) {
                if (c > 0) sb.append(',');
                sb.append(quote(m.getColumnName(c)));
            }
            sb.append("\r\n");
            for (int r = 0; r < m.getRowCount(); r++) {
                for (int c = 0; c < m.getColumnCount(); c++) {
                    if (c > 0) sb.append(',');
                    Object v = m.getValueAt(r, c);
                    sb.append(quote(v == null ? "" : v.toString()));
                }
                sb.append("\r\n");
            }
            w.write(sb.toString());
            Ui.info(parent, "Report saved to:\n" + f.getAbsolutePath());
        } catch (IOException e) {
            Ui.warn(parent, "Could not save the file: " + e.getMessage());
        }
    }

    private static String quote(String s) {
        // Prefix formula-like cells so spreadsheet programs do not execute them.
        if (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0 && !s.matches("-?[0-9.,]+")) s = "'" + s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
