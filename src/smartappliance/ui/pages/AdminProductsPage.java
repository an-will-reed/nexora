package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;

public class AdminProductsPage extends AdminPage {
    private final DataTable table = new DataTable();
    private final JTextField name = Ui.field(16);
    private final JTextField category = Ui.field(12);
    private final JTextField price = Ui.field(8);
    private final JTextField stock = Ui.field(6);
    private final JTextField warranty = Ui.field(6);
    private final JTextField description = Ui.field(20);
    private final JTextField specs = Ui.field(20);
    private final JButton toggle = Ui.secondary("Deactivate");
    private Integer editingId;

    public AdminProductsPage(User user, Navigator nav) {
        super(user, nav, "Manage products", "Add appliances, update prices and stock, or take items off sale.");
        Ui.Form form = new Ui.Form(4);
        form.add("Product name", name).add("Category", category).add("Price (" + Ui.RUPEE + ")", price).add("Stock", stock)
            .add("Warranty (months)", warranty).add("Short description", description).addWide("Specifications", specs);
        JButton add = Ui.primary("Add as new product");
        JButton save = Ui.secondary("Save changes to selected");
        JButton clear = Ui.button("Clear form", Ui.Kind.GHOST);
        add.addActionListener(e -> safely(() -> { write(null); }));
        save.addActionListener(e -> safely(() -> {
            if (editingId == null) throw new IllegalArgumentException("Select a product in the table first.");
            write(editingId);
        }));
        clear.addActionListener(e -> clearForm());
        toggle.addActionListener(e -> safely(() -> {
            if (editingId == null) throw new IllegalArgumentException("Select a product in the table first.");
            Product p = ProductDao.get(editingId);
            ProductDao.setActive(editingId, !p.active());
            refresh();
        }));
        JPanel inner = transparent(new BorderLayout(0, 12));
        inner.add(form, BorderLayout.NORTH);
        inner.add(Ui.row(add, save, toggle, clear), BorderLayout.CENTER);

        JPanel body = transparent(new BorderLayout(0, 14));
        body.add(section("All products", table), BorderLayout.CENTER);
        body.add(section("Product details", inner), BorderLayout.SOUTH);
        setBody(body);

        table.onSelect(() -> {
            int id = table.selectedId();
            if (id < 0) return;
            Product p = ProductDao.get(id);
            if (p == null) return;
            editingId = p.id();
            name.setText(p.name());
            category.setText(p.category());
            price.setText(p.price().toPlainString());
            stock.setText(String.valueOf(p.stock()));
            warranty.setText(String.valueOf(p.warrantyMonths()));
            description.setText(p.description() == null ? "" : p.description());
            specs.setText(p.specs() == null ? "" : p.specs());
            toggle.setText(p.active() ? "Deactivate" : "Activate");
        });
    }

    private void write(Integer id) {
        ProductDao.save(id, name.getText(), category.getText(), description.getText(), specs.getText(),
                price.getText(), stock.getText(), warranty.getText());
        Ui.info(this, id == null ? "Product added." : "Product updated.");
        clearForm();
        refresh();
    }

    private void clearForm() {
        editingId = null;
        for (JTextField f : new JTextField[]{name, category, price, stock, warranty, description, specs}) f.setText("");
        toggle.setText("Deactivate");
        table.table().clearSelection();
    }

    @Override public void refresh() { safely(() -> table.load(ProductDao.adminList())); }
}
