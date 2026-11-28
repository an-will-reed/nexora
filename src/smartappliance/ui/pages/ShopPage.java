package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class ShopPage extends Page {
    private final JTextField search = Ui.field(20, "Search by name, category or feature");
    private final JComboBox<String> category = Ui.combo(new String[]{"All categories"});
    private final DataTable table = new DataTable();
    private final JLabel name = Ui.label("Select a product", Font.BOLD, 18f, Ui.TEXT);
    private final JLabel price = Ui.label(" ", Font.BOLD, 22f, Ui.PRIMARY);
    private final JLabel meta = Ui.muted(" ");
    private final JTextArea specs = Ui.textArea(4);
    private final JComboBox<Integer> qty = Ui.combo(new Integer[]{1});
    private final JTextField address = Ui.field(18);
    private final JLabel total = Ui.label(" ", Font.BOLD, 14f, Ui.TEXT);
    private final JButton order = Ui.primary("Place order");
    private Product current;
    private boolean adjusting;

    public ShopPage(User user, Navigator nav) {
        super(user, nav, "Shop new appliances", "Browse products, compare prices and specifications, then place your order.");
        address.setText(user.address() == null ? "" : user.address());
        specs.setEditable(false);
        specs.setOpaque(false);

        JButton go = Ui.primary("Search");
        go.addActionListener(e -> safely(this::runSearch));
        search.addActionListener(e -> safely(this::runSearch));
        category.setPreferredSize(new Dimension(190, 38));
        JPanel bar = Ui.row(search, category, go);

        JPanel left = transparent(new BorderLayout(0, 12));
        left.add(bar, BorderLayout.NORTH);
        left.add(table, BorderLayout.CENTER);

        JPanel detail = new JPanel();
        detail.setOpaque(false);
        detail.setLayout(new BoxLayout(detail, BoxLayout.Y_AXIS));
        for (JComponent c : new JComponent[]{name, price, meta}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            detail.add(c);
            detail.add(Box.createVerticalStrut(6));
        }
        JScrollPane specScroll = Ui.areaScroll(specs);
        specScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        detail.add(specScroll);
        detail.add(Box.createVerticalStrut(14));
        Ui.Form f = new Ui.Form(1);
        f.add("Quantity", qty);
        f.add("Shipping address", address);
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        detail.add(f);
        detail.add(Box.createVerticalStrut(12));
        total.setAlignmentX(Component.LEFT_ALIGNMENT);
        detail.add(total);
        detail.add(Box.createVerticalStrut(4));
        JLabel pay = Ui.muted("Payment: cash on delivery");
        pay.setAlignmentX(Component.LEFT_ALIGNMENT);
        detail.add(pay);
        detail.add(Box.createVerticalStrut(12));
        order.setAlignmentX(Component.LEFT_ALIGNMENT);
        detail.add(order);

        Ui.Card right = Ui.card(new BorderLayout());
        right.add(detail, BorderLayout.NORTH);
        right.setPreferredSize(new Dimension(330, 100));

        JPanel body = transparent(new BorderLayout(16, 0));
        body.add(left, BorderLayout.CENTER);
        body.add(right, BorderLayout.EAST);
        setBody(body);

        table.onSelect(this::showSelected);
        qty.addActionListener(e -> updateTotal());
        order.addActionListener(e -> safely(this::placeOrder));
        order.setEnabled(false);
    }

    @Override public void refresh() {
        safely(() -> {
            Object keep = category.getSelectedItem();
            category.removeAllItems();
            category.addItem("All categories");
            for (String c : ProductDao.categories()) category.addItem(c);
            if (keep != null) category.setSelectedItem(keep);
            runSearch();
        });
    }

    private void runSearch() {
        table.load(ProductDao.browse(search.getText(), (String) category.getSelectedItem()));
        current = null;
        showSelected();
    }

    private void showSelected() {
        int id = table.selectedId();
        applyProduct(id > 0 ? ProductDao.get(id) : null);
    }

    private void applyProduct(Product p) {
        current = p;
        if (current == null) {
            name.setText("Select a product");
            price.setText(" ");
            meta.setText(" ");
            specs.setText("");
            total.setText(" ");
            order.setEnabled(false);
            return;
        }
        name.setText("<html>" + current.name() + "</html>");
        price.setText(Ui.RUPEE + " " + String.format("%,.2f", current.price()));
        meta.setText(current.category() + "  |  " + current.warrantyMonths() + " months warranty  |  "
                + (current.stock() > 0 ? current.stock() + " in stock" : "Out of stock"));
        specs.setText((current.description() == null ? "" : current.description() + "\n\n")
                + (current.specs() == null ? "" : current.specs()));
        specs.setCaretPosition(0);
        int max = Math.max(1, Math.min(10, current.stock()));
        adjusting = true;
        try {
            qty.removeAllItems();
            for (int i = 1; i <= max; i++) qty.addItem(i);
            qty.setSelectedIndex(0);
        } finally {
            adjusting = false;
        }
        order.setEnabled(current.stock() > 0);
        updateTotal();
    }

    private int chosenQuantity() {
        Object q = qty.getSelectedItem();
        if (!(q instanceof Integer n)) throw new IllegalArgumentException("Please choose a quantity.");
        return n;
    }

    private void updateTotal() {
        if (current == null || adjusting || !(qty.getSelectedItem() instanceof Integer n)) return;
        BigDecimal t = current.price().multiply(BigDecimal.valueOf(n));
        total.setText("Total: " + Ui.RUPEE + " " + String.format("%,.2f", t));
    }

    private void placeOrder() {
        if (current == null) throw new IllegalArgumentException("Please select a product first.");
        int q = chosenQuantity();
        BigDecimal t = current.price().multiply(BigDecimal.valueOf(q));
        if (!Ui.confirm(this, "Order " + q + " x " + current.name() + "?\nTotal: " + Ui.RUPEE + " " + String.format("%,.2f", t)
                + "\nShipping to: " + address.getText().trim())) return;
        long id = OrderDao.place(user.id(), current.id(), q, address.getText());
        Ui.info(this, "Thank you! Your order #" + id + " has been placed.\nYou can follow it under My Orders.");
        runSearch();
    }
}
