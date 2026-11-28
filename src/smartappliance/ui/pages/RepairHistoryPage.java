package smartappliance.ui.pages;

import smartappliance.db.*;
import smartappliance.ui.*;

import javax.swing.*;
import java.awt.*;

public class RepairHistoryPage extends Page {
    private final DataTable table = new DataTable();

    public RepairHistoryPage(User user, Navigator nav) {
        super(user, nav, "Repair history", "All your previous and current repair requests, in one record.");
        JButton cancel = Ui.danger("Cancel selected booking");
        cancel.addActionListener(e -> safely(() -> {
            int id = table.selectedId();
            if (id < 0) throw new IllegalArgumentException("Select a repair request first.");
            if (!Ui.confirm(this, "Cancel repair request #" + id + "?")) return;
            RepairDao.cancelByOwner(id, user.id());
            refresh();
        }));
        JPanel body = transparent(new BorderLayout(0, 12));
        body.add(section("Repair requests", table), BorderLayout.CENTER);
        body.add(Ui.row(cancel), BorderLayout.SOUTH);
        setBody(body);
    }

    @Override public void refresh() { safely(() -> table.load(RepairDao.history(user.id()))); }
}
