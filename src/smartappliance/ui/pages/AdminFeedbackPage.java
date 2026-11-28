package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

public class AdminFeedbackPage extends AdminPage {
    private final DataTable table = new DataTable();

    public AdminFeedbackPage(User user, Navigator nav) {
        super(user, nav, "Customer feedback", "Ratings and comments about products and repair services.");
        setBody(section("All feedback", table));
    }

    @Override public void refresh() { safely(() -> table.load(FeedbackDao.all())); }
}
