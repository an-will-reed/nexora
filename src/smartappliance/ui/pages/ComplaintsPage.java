package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ComplaintsPage extends Page {
    private static final Item NONE = new Item(0, "Not linked to a specific item");

    private final CardLayout cards = new CardLayout();
    private final JPanel views = transparent(cards);
    private final JComboBox<String> type = Ui.combo(ComplaintDao.TYPES);
    private final JComboBox<Item> reference = Ui.combo(new Item[]{NONE});
    private final JTextArea description = Ui.textArea(5);
    private final DataTable mine = new DataTable();
    private final JLabel resolution = Ui.label("Select a complaint to read the latest update.", Font.PLAIN, 13.5f, Ui.MUTED);

    public ComplaintsPage(User user, Navigator nav) {
        super(user, nav, "Complaints", "Register a problem with a product or a repair and follow its progress.");
        JPanel seg = Ui.segmented(new String[]{"New complaint", "Track my complaints"}, i -> {
            cards.show(views, "v" + i);
            refresh();
        });

        Ui.Form form = new Ui.Form(2);
        form.add("Complaint about", type).add("Related order / repair", reference)
            .addWide("What went wrong?", Ui.areaScroll(description));
        JButton submit = Ui.primary("Submit complaint");
        submit.addActionListener(e -> safely(() -> {
            Item r = (Item) reference.getSelectedItem();
            long id = ComplaintDao.register(user.id(), (String) type.getSelectedItem(),
                    r == null || r.id() == 0 ? null : r.id(), description.getText());
            Ui.info(this, "Complaint #" + id + " has been registered. We will update its status soon.");
            description.setText("");
        }));
        type.addActionListener(e -> safely(this::loadReferences));
        JPanel inner = transparent(new BorderLayout(0, 14));
        inner.add(form, BorderLayout.NORTH);
        inner.add(Ui.row(submit), BorderLayout.CENTER);
        JPanel newView = transparent(new BorderLayout());
        newView.add(section("Register a complaint", inner), BorderLayout.NORTH);

        JPanel trackView = transparent(new BorderLayout(0, 12));
        trackView.add(section("Your complaints", mine), BorderLayout.CENTER);
        Ui.Card note = Ui.card(new BorderLayout());
        note.add(resolution, BorderLayout.CENTER);
        trackView.add(note, BorderLayout.SOUTH);
        mine.onSelect(() -> {
            if (mine.selectedId() < 0) return;
            String r = mine.selected("Resolution");
            resolution.setText("<html><b>Status: " + mine.selected("Status") + "</b>  -  "
                    + (r == null || r.isEmpty() ? "No update from our team yet." : r.replace("<", "&lt;")) + "</html>");
            resolution.setForeground(Ui.TEXT);
        });

        views.add(newView, "v0");
        views.add(trackView, "v1");
        JPanel body = transparent(new BorderLayout(0, 14));
        body.add(seg, BorderLayout.NORTH);
        body.add(views, BorderLayout.CENTER);
        setBody(body);
    }

    private void loadReferences() {
        List<Item> items = new ArrayList<>();
        items.add(NONE);
        items.addAll("Product".equals(type.getSelectedItem())
                ? OrderDao.itemsForUser(user.id()) : RepairDao.itemsForUser(user.id()));
        reference.removeAllItems();
        for (Item i : items) reference.addItem(i);
    }

    @Override public void refresh() {
        safely(() -> {
            loadReferences();
            mine.load(ComplaintDao.forUser(user.id()));
        });
    }
}
