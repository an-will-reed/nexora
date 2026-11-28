package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;

public class AdminComplaintsPage extends AdminPage {
    private final DataTable table = new DataTable();
    private final JComboBox<String> status = Ui.combo(ComplaintDao.STATUSES);
    private final JTextArea resolution = Ui.textArea(3);

    public AdminComplaintsPage(User user, Navigator nav) {
        super(user, nav, "Complaints", "Review customer complaints and record the resolution.");
        Ui.Form form = new Ui.Form(2);
        form.add("Status", status).add("", new JLabel()).addWide("Resolution / update for the customer", Ui.areaScroll(resolution));
        JButton update = Ui.primary("Save update");
        update.addActionListener(e -> safely(() -> {
            int id = table.selectedId();
            if (id < 0) throw new IllegalArgumentException("Select a complaint first.");
            ComplaintDao.update(id, (String) status.getSelectedItem(), resolution.getText());
            refresh();
        }));
        JPanel inner = transparent(new BorderLayout(0, 12));
        inner.add(form, BorderLayout.NORTH);
        inner.add(Ui.row(update), BorderLayout.CENTER);
        JPanel body = transparent(new BorderLayout(0, 14));
        body.add(section("All complaints", table), BorderLayout.CENTER);
        body.add(section("Respond to selected complaint", inner), BorderLayout.SOUTH);
        setBody(body);

        table.onSelect(() -> {
            if (table.selectedId() < 0) return;
            status.setSelectedItem(table.selected("Status"));
            resolution.setText(table.selected("Resolution"));
        });
    }

    @Override public void refresh() { safely(() -> table.load(ComplaintDao.all())); }
}
