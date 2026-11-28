package smartappliance.ui;

import javax.swing.*;
import java.awt.*;

/** Visual order progress: Placed - Confirmed - Shipped - Delivered. */
public class StepTracker extends JComponent {
    private static final String[] STEPS = {"Placed", "Confirmed", "Shipped", "Delivered"};
    private String status;

    public StepTracker() { setPreferredSize(new Dimension(400, 78)); }

    public void setStatus(String status) { this.status = status; repaint(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        if (status == null) {
            g2.setColor(Ui.MUTED);
            g2.setFont(Ui.body());
            g2.drawString("Select an order to see its progress", 4, 30);
            g2.dispose();
            return;
        }
        if (status.equals("Cancelled")) {
            g2.setColor(Ui.DANGER);
            g2.setFont(Ui.font(Font.BOLD, 14f));
            g2.drawString("This order was cancelled.", 4, 30);
            g2.dispose();
            return;
        }
        int current = 0;
        for (int i = 0; i < STEPS.length; i++) if (STEPS[i].equals(status)) current = i;
        int pad = 50;
        int gap = (w - 2 * pad) / (STEPS.length - 1);
        int y = 24;
        for (int i = 0; i < STEPS.length; i++) {
            int x = pad + i * gap;
            if (i > 0) {
                g2.setColor(i <= current ? Ui.PRIMARY : new Color(0xCBD5E1));
                g2.setStroke(new BasicStroke(3f));
                g2.drawLine(x - gap + 11, y, x - 11, y);
            }
        }
        for (int i = 0; i < STEPS.length; i++) {
            int x = pad + i * gap;
            boolean done = i <= current;
            g2.setColor(done ? Ui.PRIMARY : new Color(0xE2E8F0));
            g2.fillOval(x - 11, y - 11, 22, 22);
            if (done) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x - 4, y, x - 1, y + 3);
                g2.drawLine(x - 1, y + 3, x + 5, y - 3);
            }
            g2.setFont(Ui.font(i == current ? Font.BOLD : Font.PLAIN, 12.5f));
            g2.setColor(done ? Ui.TEXT : Ui.MUTED);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(STEPS[i], x - fm.stringWidth(STEPS[i]) / 2, y + 34);
        }
        g2.dispose();
    }
}
