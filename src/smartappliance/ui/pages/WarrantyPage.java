package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

public class WarrantyPage extends Page {
    private final DataTable table = new DataTable();

    public WarrantyPage(User user, Navigator nav) {
        super(user, nav, "Warranty information",
                "Warranty starts on the day your order is delivered. Keep this page handy for claims.");
        setBody(section("Warranty status of your purchases", table));
    }

    @Override public void refresh() { safely(() -> table.load(OrderDao.warranty(user.id()))); }
}
