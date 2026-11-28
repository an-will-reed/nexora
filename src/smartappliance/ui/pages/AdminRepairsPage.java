package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AdminRepairsPage extends AdminPage {
    private final DataTable table = new DataTable();
    private final JComboBox<String> status = Ui.combo(RepairDao.STATUSES);
    private final JComboBox<Item> centre = Ui.combo(new Item[]{new Item(0, "No centre assigned")});
    private final JTextField notes = Ui.field(24);

    public AdminRepairsPage(User user, Navigator nav) {
        super(user, nav, "Repair requests", "Assign service centres and keep customers informed.");
        Ui.Form form = new Ui.Form(3);
        form.add("Status", status).add("Service centre", centre).add("Note for customer", notes);
        JButton update = Ui.primary("Update request");
        update.addActionListener(e -> safely(() -> {
            int id = table.selectedId();
            if (id < 0) throw new IllegalArgumentException("Select a repair request first.");
            Item c = (Item) centre.getSelectedItem();
            RepairDao.update(id, (String) status.getSelectedItem(), c == null || c.id() == 0 ? null : c.id(), notes.getText());
            notes.setText("");
            refresh();
        }));
        JPanel inner = transparent(new BorderLayout(0, 12));
        inner.add(form, BorderLayout.NORTH);
        inner.add(Ui.row(update), BorderLayout.CENTER);
        JPanel body = transparent(new BorderLayout(0, 14));
        body.add(section("All repair requests", table), BorderLayout.CENTER);
        body.add(section("Update selected request", inner), BorderLayout.SOUTH);
        setBody(body);

        table.onSelect(() -> {
            if (table.selectedId() < 0) return;
            status.setSelectedItem(table.selected("Status"));
            notes.setText(table.selected("Notes"));
            String cn = table.selected("Service centre");
            centre.setSelectedIndex(0);
            for (int i = 0; i < centre.getItemCount(); i++) {
                if (centre.getItemAt(i).label().startsWith(cn + " (")) centre.setSelectedIndex(i);
            }
        });
    }

    @Override public void refresh() {
        safely(() -> {
            List<Item> items = new ArrayList<>();
            items.add(new Item(0, "No centre assigned"));
            items.addAll(CentreDao.items());
            centre.removeAllItems();
            for (Item i : items) centre.addItem(i);
            table.load(RepairDao.all());
        });
    }
}
