package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RepairBookingPage extends Page {
    private final JTextField appliance = Ui.field(18);
    private final JComboBox<Item> centre = Ui.combo(new Item[]{new Item(0, "Any available centre")});
    private final JTextField date = Ui.field(10);
    private final JTextArea problem = Ui.textArea(4);
    private final DataTable recent = new DataTable();

    public RepairBookingPage(User user, Navigator nav) {
        super(user, nav, "Book a repair", "Tell us what is wrong and we will arrange a service visit.");
        Ui.Form form = new Ui.Form(2);
        form.add("Appliance (brand and type)", appliance).add("Preferred service centre", centre)
            .add("Preferred date (YYYY-MM-DD, optional)", date).add("", new JLabel())
            .addWide("Describe the problem", Ui.areaScroll(problem));
        JButton book = Ui.primary("Book repair");
        book.addActionListener(e -> safely(this::book));
        JPanel inner = transparent(new BorderLayout(0, 14));
        inner.add(form, BorderLayout.NORTH);
        inner.add(Ui.row(book), BorderLayout.CENTER);

        recent.setPreferredSize(new Dimension(400, 170));
        JPanel body = transparent(new BorderLayout(0, 14));
        body.add(section("New repair request", inner), BorderLayout.NORTH);
        body.add(section("Your latest requests", recent), BorderLayout.CENTER);
        setBody(body);
    }

    private void book() {
        Item c = (Item) centre.getSelectedItem();
        long id = RepairDao.book(user.id(), appliance.getText(), problem.getText(),
                c == null || c.id() == 0 ? null : c.id(), date.getText());
        Ui.info(this, "Repair request #" + id + " has been booked.\nYou can follow its progress under Repair History.");
        appliance.setText(""); problem.setText(""); date.setText("");
        refresh();
    }

    @Override public void refresh() {
        safely(() -> {
            List<Item> items = new ArrayList<>();
            items.add(new Item(0, "Any available centre"));
            items.addAll(CentreDao.items());
            Item keep = (Item) centre.getSelectedItem();
            centre.removeAllItems();
            for (Item i : items) centre.addItem(i);
            if (keep != null) for (Item i : items) if (i.id() == keep.id()) centre.setSelectedItem(i);
            javax.swing.table.DefaultTableModel m = RepairDao.history(user.id());
            while (m.getRowCount() > 5) m.removeRow(m.getRowCount() - 1);
            recent.load(m);
        });
    }
}
