package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;

public class FeedbackPage extends Page {
    private final JComboBox<String> type = Ui.combo(FeedbackDao.TYPES);
    private final JComboBox<Item> subject = Ui.combo(new Item[0]);
    private final JComboBox<Item> rating = Ui.combo(new Item[]{
            new Item(5, "5 - Excellent"), new Item(4, "4 - Good"), new Item(3, "3 - Average"),
            new Item(2, "2 - Poor"), new Item(1, "1 - Very poor")});
    private final JTextArea comments = Ui.textArea(3);
    private final DataTable mine = new DataTable();

    public FeedbackPage(User user, Navigator nav) {
        super(user, nav, "Feedback and reviews", "Rate delivered products and completed repairs to help us improve.");
        Ui.Form form = new Ui.Form(3);
        form.add("Feedback about", type).add("Item", subject).add("Rating", rating)
            .addWide("Comments (optional)", Ui.areaScroll(comments));
        JButton submit = Ui.primary("Submit feedback");
        submit.addActionListener(e -> safely(() -> {
            Item s = (Item) subject.getSelectedItem();
            if (s == null) throw new IllegalArgumentException("There is nothing to review yet. Items appear here once an order is delivered or a repair is completed.");
            FeedbackDao.add(user.id(), (String) type.getSelectedItem(), s.label(),
                    ((Item) rating.getSelectedItem()).id(), comments.getText());
            Ui.info(this, "Thank you for your feedback!");
            comments.setText("");
            refresh();
        }));
        type.addActionListener(e -> safely(this::loadSubjects));
        JPanel inner = transparent(new BorderLayout(0, 14));
        inner.add(form, BorderLayout.NORTH);
        inner.add(Ui.row(submit), BorderLayout.CENTER);

        mine.setPreferredSize(new Dimension(400, 170));
        JPanel body = transparent(new BorderLayout(0, 14));
        body.add(section("Share your experience", inner), BorderLayout.NORTH);
        body.add(section("Your previous feedback", mine), BorderLayout.CENTER);
        setBody(body);
    }

    private void loadSubjects() {
        subject.removeAllItems();
        for (Item i : "Product".equals(type.getSelectedItem())
                ? OrderDao.deliveredItems(user.id()) : RepairDao.completedItems(user.id())) subject.addItem(i);
    }

    @Override public void refresh() {
        safely(() -> {
            loadSubjects();
            mine.load(FeedbackDao.forUser(user.id()));
        });
    }
}
