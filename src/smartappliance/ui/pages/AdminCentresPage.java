package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;

public class AdminCentresPage extends AdminPage {
    private final DataTable table = new DataTable();
    private final JTextField name = Ui.field(16);
    private final JTextField city = Ui.field(10);
    private final JTextField phone = Ui.field(10);
    private final JTextField address = Ui.field(18);
    private final JTextField services = Ui.field(18);
    private Integer editingId;

    public AdminCentresPage(User user, Navigator nav) {
        super(user, nav, "Shops and service centres", "Keep the locator that customers see accurate and up to date.");
        Ui.Form form = new Ui.Form(3);
        form.add("Name", name).add("City", city).add("Phone", phone).addWide("Address", address).addWide("Services offered", services);
        JButton add = Ui.primary("Add as new");
        JButton save = Ui.secondary("Save changes to selected");
        JButton del = Ui.danger("Delete selected");
        JButton clear = Ui.button("Clear form", Ui.Kind.GHOST);
        add.addActionListener(e -> safely(() -> write(null)));
        save.addActionListener(e -> safely(() -> {
            if (editingId == null) throw new IllegalArgumentException("Select a centre in the table first.");
            write(editingId);
        }));
        del.addActionListener(e -> safely(() -> {
            if (editingId == null) throw new IllegalArgumentException("Select a centre in the table first.");
            if (!Ui.confirm(this, "Delete this service centre? Existing repair requests keep their history.")) return;
            CentreDao.delete(editingId);
            clearForm();
            refresh();
        }));
        clear.addActionListener(e -> clearForm());
        JPanel inner = transparent(new BorderLayout(0, 12));
        inner.add(form, BorderLayout.NORTH);
        inner.add(Ui.row(add, save, del, clear), BorderLayout.CENTER);
        JPanel body = transparent(new BorderLayout(0, 14));
        body.add(section("Service centres", table), BorderLayout.CENTER);
        body.add(section("Centre details", inner), BorderLayout.SOUTH);
        setBody(body);

        table.onSelect(() -> {
            int id = table.selectedId();
            if (id < 0) return;
            editingId = id;
            name.setText(table.selected("Name"));
            city.setText(table.selected("City"));
            phone.setText(table.selected("Phone"));
            address.setText(table.selected("Address"));
            services.setText(table.selected("Services"));
        });
    }

    private void write(Integer id) {
        CentreDao.save(id, name.getText(), city.getText(), address.getText(), phone.getText(), services.getText());
        clearForm();
        refresh();
    }

    private void clearForm() {
        editingId = null;
        for (JTextField f : new JTextField[]{name, city, phone, address, services}) f.setText("");
        table.table().clearSelection();
    }

    @Override public void refresh() { safely(() -> table.load(CentreDao.search(""))); }
}
