package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;

public class CentresPage extends Page {
    private final JTextField search = Ui.field(24);
    private final DataTable table = new DataTable();

    public CentresPage(User user, Navigator nav) {
        super(user, nav, "Shops and service centres", "Find electrical shops and repair centres near you.");
        JButton go = Ui.primary("Search");
        go.addActionListener(e -> refresh());
        search.addActionListener(e -> refresh());
        JPanel bar = Ui.row(Ui.label("City, name or service", Font.BOLD, 12f, Ui.MUTED), search, go);
        JPanel body = transparent(new BorderLayout(0, 12));
        body.add(bar, BorderLayout.NORTH);
        body.add(section("Service centres", table), BorderLayout.CENTER);
        setBody(body);
    }

    @Override public void refresh() { safely(() -> table.load(CentreDao.search(search.getText()))); }
}
