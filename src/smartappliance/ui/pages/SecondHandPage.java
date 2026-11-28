package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;

public class SecondHandPage extends Page {
    private static final String[] CATEGORIES = {"Refrigerator", "Washing Machine", "Air Conditioner", "Television",
            "Microwave Oven", "Fan", "Kitchen Appliance", "Home Appliance", "Other"};

    private final CardLayout cards = new CardLayout();
    private final JPanel views = transparent(cards);

    private final JTextField search = Ui.field(22, "Search used appliances");
    private final DataTable browse = new DataTable();
    private final JLabel contactInfo = Ui.label("Select a listing to see how to contact the seller.", Font.PLAIN, 13.5f, Ui.MUTED);

    private final JTextField name = Ui.field(18);
    private final JComboBox<String> category = Ui.combo(CATEGORIES);
    private final JComboBox<String> condition = Ui.combo(SecondHandDao.CONDITIONS);
    private final JTextField price = Ui.field(10);
    private final JTextField contact = Ui.field(14);
    private final JTextArea description = Ui.textArea(4);

    private final DataTable mine = new DataTable();

    public SecondHandPage(User user, Navigator nav) {
        super(user, nav, "Second-hand marketplace", "Buy affordable used appliances or sell yours and help reduce e-waste.");
        contact.setText(user.phone());

        JPanel seg = Ui.segmented(new String[]{"Browse listings", "Sell an appliance", "My listings"}, i -> {
            cards.show(views, "v" + i);
            refresh();
        });

        // Browse
        JButton go = Ui.primary("Search");
        go.addActionListener(e -> refresh());
        search.addActionListener(e -> refresh());
        JPanel bar = Ui.row(search, go);
        JPanel browseView = transparent(new BorderLayout(0, 12));
        browseView.add(bar, BorderLayout.NORTH);
        browseView.add(section("Available appliances", browse), BorderLayout.CENTER);
        Ui.Card info = Ui.card(new BorderLayout());
        info.add(contactInfo, BorderLayout.CENTER);
        browseView.add(info, BorderLayout.SOUTH);
        browse.onSelect(() -> {
            if (browse.selectedId() < 0) {
                contactInfo.setText("Select a listing to see how to contact the seller.");
                return;
            }
            contactInfo.setText("<html><b>" + browse.selected("Appliance") + "</b> - " + browse.selected("Condition")
                    + ", " + browse.selected("Price") + ".  Contact <b>" + browse.selected("Seller") + "</b> on <b>"
                    + browse.selected("Contact") + "</b>.</html>");
            contactInfo.setForeground(Ui.TEXT);
        });

        // Sell
        Ui.Form form = new Ui.Form(2);
        form.add("Appliance name", name).add("Category", category)
            .add("Condition", condition).add("Asking price (" + Ui.RUPEE + ")", price)
            .add("Contact number", contact).add("", new JLabel())
            .addWide("Description (age, usage, defects)", Ui.areaScroll(description));
        JButton publish = Ui.primary("Publish listing");
        publish.addActionListener(e -> safely(() -> {
            SecondHandDao.add(user.id(), name.getText(), (String) category.getSelectedItem(), description.getText(),
                    (String) condition.getSelectedItem(), price.getText(), contact.getText());
            Ui.info(this, "Your appliance is now listed for buyers to see.");
            name.setText(""); price.setText(""); description.setText("");
        }));
        JPanel sellInner = transparent(new BorderLayout(0, 16));
        sellInner.add(form, BorderLayout.NORTH);
        sellInner.add(Ui.row(publish), BorderLayout.CENTER);
        JPanel sellView = transparent(new BorderLayout());
        sellView.add(section("List a used appliance", sellInner), BorderLayout.NORTH);

        // Mine
        JButton sold = Ui.primary("Mark as sold");
        JButton remove = Ui.danger("Remove listing");
        JButton relist = Ui.secondary("Relist");
        sold.addActionListener(e -> change("Sold"));
        remove.addActionListener(e -> change("Removed"));
        relist.addActionListener(e -> change("Available"));
        JPanel mineView = transparent(new BorderLayout(0, 12));
        mineView.add(section("Your listings", mine), BorderLayout.CENTER);
        mineView.add(Ui.row(sold, relist, remove), BorderLayout.SOUTH);

        views.add(browseView, "v0");
        views.add(sellView, "v1");
        views.add(mineView, "v2");

        JPanel body = transparent(new BorderLayout(0, 14));
        body.add(seg, BorderLayout.NORTH);
        body.add(views, BorderLayout.CENTER);
        setBody(body);
    }

    private void change(String status) {
        safely(() -> {
            int id = mine.selectedId();
            if (id < 0) throw new IllegalArgumentException("Select one of your listings first.");
            SecondHandDao.setStatusByOwner(id, user.id(), status);
            refresh();
        });
    }

    @Override public void refresh() {
        safely(() -> {
            browse.load(SecondHandDao.browse(search.getText(), user.id()));
            mine.load(SecondHandDao.mine(user.id()));
        });
    }
}
