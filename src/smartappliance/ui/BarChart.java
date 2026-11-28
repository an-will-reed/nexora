package smartappliance.ui;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.*;
import java.math.BigDecimal;

/** Simple horizontal bar chart fed by a two-column model (label, number). */
public class BarChart extends JComponent {
    private final String title;
    private final boolean money;
    private String[] labels = new String[0];
    private double[] values = new double[0];

    public BarChart(String title, boolean money) {
        this.title = title;
        this.money = money;
        setPreferredSize(new Dimension(320, 220));
    }

    public void setData(TableModel m) {
        int n = m.getRowCount();
        labels = new String[n];
        values = new double[n];
        for (int i = 0; i < n; i++) {
            labels[i] = String.valueOf(m.getValueAt(i, 0));
            Object v = m.getValueAt(i, 1);
            values[i] = v instanceof BigDecimal b ? b.doubleValue() : v instanceof Number x ? x.doubleValue() : 0;
        }
        repaint();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(Ui.font(Font.BOLD, 14f));
        g2.setColor(Ui.TEXT);
        g2.drawString(title, 0, 16);
        if (values.length == 0) {
            g2.setFont(Ui.body());
            g2.setColor(Ui.MUTED);
            g2.drawString("No data yet", 0, 50);
            g2.dispose();
            return;
        }
        double max = 0;
        for (double v : values) max = Math.max(max, v);
        if (max <= 0) max = 1;
        int labelW = 110, valueW = 90, top = 32, rowH = 26;
        int barMax = Math.max(40, getWidth() - labelW - valueW - 10);
        g2.setFont(Ui.font(Font.PLAIN, 12.5f));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < values.length; i++) {
            int y = top + i * rowH;
            String lab = labels[i];
            while (fm.stringWidth(lab) > labelW - 8 && lab.length() > 3) lab = lab.substring(0, lab.length() - 2);
            if (!lab.equals(labels[i])) lab += "..";
            g2.setColor(Ui.MUTED);
            g2.drawString(lab, 0, y + 14);
            int bw = (int) Math.max(3, values[i] / max * barMax);
            g2.setColor(new Color(0xE0E7FF));
            g2.fillRoundRect(labelW, y + 2, barMax, 16, 8, 8);
            g2.setColor(Ui.PRIMARY);
            g2.fillRoundRect(labelW, y + 2, bw, 16, 8, 8);
            g2.setColor(Ui.TEXT);
            String val = money ? Ui.RUPEE + " " + String.format("%,.0f", values[i]) : String.valueOf((long) values[i]);
            g2.drawString(val, labelW + barMax + 8, y + 14);
        }
        g2.dispose();
    }
}
